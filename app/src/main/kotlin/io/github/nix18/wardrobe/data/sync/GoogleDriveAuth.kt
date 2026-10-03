package io.github.nix18.wardrobe.data.sync

import android.accounts.Account
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.ClearTokenRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.identity.RevokeAccessRequest
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.nix18.wardrobe.core.sync.AccessTokenProvider
import io.github.nix18.wardrobe.core.sync.GoogleDriveStorage
import io.github.nix18.wardrobe.core.sync.SyncException
import io.github.nix18.wardrobe.data.settings.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** 发起 Google 授权的结果 */
sealed interface GoogleAuthOutcome {
    data class Authorized(val token: String) : GoogleAuthOutcome

    /** 需要用户在系统界面中选择账号并同意授权（首次登录或授权被撤销后） */
    data class NeedsConsent(val intent: PendingIntent) : GoogleAuthOutcome
}

/**
 * Google 授权（Google Identity Services 的 Authorization API），只申请 drive.appdata 权限。
 *
 * 首次登录需要用户在系统界面中选择账号并同意；之后按已登录的账号静默获取访问令牌（有效期约 1 小时），
 * 后台同步也能直接使用，令牌失效时清除缓存重新获取。需要设备安装 Google Play 服务，
 * 并在 Google Cloud 项目中为本应用的包名与签名证书 SHA-1 创建 Android OAuth 客户端。
 */
@Singleton
class GoogleDriveAuth @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val settings: SettingsRepository,
) : AccessTokenProvider {

    private val client by lazy { Identity.getAuthorizationClient(context) }
    private val mutex = Mutex()

    @Volatile
    private var cached: CachedToken? = null

    private class CachedToken(val email: String, val token: String, val obtainedAt: Long)

    val packageName: String get() = context.packageName

    fun isPlayServicesAvailable(): Boolean =
        GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS

    /** 发起授权；[email] 为空时由用户选择账号 */
    suspend fun authorize(email: String?): GoogleAuthOutcome {
        if (!isPlayServicesAvailable()) throw SyncException("此设备没有可用的 Google Play 服务，无法登录 Google 账号")
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(GoogleDriveStorage.SCOPE)))
            .apply { if (!email.isNullOrBlank()) setAccount(Account(email, ACCOUNT_TYPE)) }
            .build()
        val result = try {
            client.authorize(request).await()
        } catch (e: ApiException) {
            throw toSyncException(e)
        }
        val intent = result.pendingIntent
        if (result.hasResolution() && intent != null) return GoogleAuthOutcome.NeedsConsent(intent)
        return GoogleAuthOutcome.Authorized(result.tokenOrThrow())
    }

    /** 读取授权界面返回的结果，得到访问令牌 */
    suspend fun tokenFromConsent(data: Intent?): String {
        val result = try {
            client.getAuthorizationResultFromIntent(data)
        } catch (e: ApiException) {
            throw toSyncException(e)
        }
        return result.tokenOrThrow()
    }

    /** 登录完成、确认账号后记住令牌，避免马上同步时再请求一次 */
    fun remember(email: String, token: String) {
        cached = CachedToken(email, token, System.currentTimeMillis())
    }

    /** 同步时获取令牌：按已登录的账号静默授权；授权已被撤销时提示用户重新登录 */
    override suspend fun token(refresh: Boolean): String = mutex.withLock {
        val email = settings.current().sync.googleAccount
        if (email.isBlank()) throw SyncException("尚未登录 Google 账号")
        val current = cached
        if (refresh && current != null) {
            clear(current.token)
            cached = null
        }
        if (!refresh && current != null && current.email == email &&
            System.currentTimeMillis() - current.obtainedAt < TOKEN_REUSE_MS
        ) {
            return current.token
        }
        when (val outcome = authorize(email)) {
            is GoogleAuthOutcome.Authorized -> {
                remember(email, outcome.token)
                outcome.token
            }
            is GoogleAuthOutcome.NeedsConsent -> throw SyncException("Google 授权已失效，请在同步设置中重新登录")
        }
    }

    /** 退出登录：撤销本应用的授权并清除缓存的令牌（网络不可用时只清除本地状态） */
    suspend fun signOut(email: String) {
        mutex.withLock {
            cached?.let { clear(it.token) }
            cached = null
        }
        if (email.isBlank() || !isPlayServicesAvailable()) return
        runCatching {
            val request = RevokeAccessRequest.builder()
                .setAccount(Account(email, ACCOUNT_TYPE))
                .setScopes(listOf(Scope(GoogleDriveStorage.SCOPE)))
                .build()
            client.revokeAccess(request).await()
        }
    }

    private suspend fun clear(token: String) {
        runCatching { client.clearToken(ClearTokenRequest.builder().setToken(token).build()).await() }
    }

    private fun AuthorizationResult.tokenOrThrow(): String =
        accessToken?.takeIf { it.isNotBlank() } ?: throw SyncException("Google 没有返回访问令牌，请重试")

    private suspend fun toSyncException(e: ApiException): SyncException {
        val message = when (e.statusCode) {
            CommonStatusCodes.DEVELOPER_ERROR -> {
                val sha1 = withContext(Dispatchers.IO) { signingSha1() } ?: "未知"
                "Google 登录尚未配置：请在 Google Cloud 控制台为包名 $packageName、SHA-1 $sha1 创建 Android OAuth 客户端，并启用 Google Drive API"
            }
            CommonStatusCodes.NETWORK_ERROR, CommonStatusCodes.TIMEOUT -> "无法连接 Google 服务，请检查网络"
            CommonStatusCodes.CANCELED -> "已取消登录"
            else -> "Google 授权失败（${CommonStatusCodes.getStatusCodeString(e.statusCode)}）：${e.message.orEmpty()}"
        }
        return SyncException(message, e)
    }

    /** 当前安装包的签名证书 SHA-1，用于提示如何创建 OAuth 客户端 */
    @Suppress("DEPRECATION")
    fun signingSha1(): String? = runCatching {
        val pm = context.packageManager
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo?.apkContentsSigners
        } else {
            pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES).signatures
        }
        val cert = signatures?.firstOrNull() ?: return@runCatching null
        MessageDigest.getInstance("SHA-1").digest(cert.toByteArray()).joinToString(":") { "%02X".format(it) }
    }.getOrNull()

    private companion object {
        const val ACCOUNT_TYPE = "com.google"

        /** 访问令牌有效期约 1 小时，提前更换 */
        const val TOKEN_REUSE_MS = 45 * 60 * 1000L
    }
}

/** 等待 Play 服务的 Task 完成（监听器在主线程回调，只用于恢复协程） */
private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { task ->
        val error = task.exception
        when {
            task.isCanceled -> cont.cancel()
            error != null -> cont.resumeWithException(error)
            else -> cont.resume(task.result)
        }
    }
}
