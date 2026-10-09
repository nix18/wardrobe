package io.github.nix18.wardrobe.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 使用 Android Keystore 中的 AES-GCM 密钥加密敏感字符串（API Key、同步密码）。
 * 密钥不可导出，因此卸载重装或换机后密文无法解密，此时返回 null，界面提示用户重新填写。
 *
 * （Jetpack Security 的 EncryptedSharedPreferences 已停止维护，这里直接使用 Keystore。）
 *
 * Keystore 的每次操作都要跨进程调用系统 keystore 服务，首次生成密钥可能要几百毫秒，
 * 因此对外只提供在 IO 线程执行的挂起函数，调用方无论在哪个线程都不会阻塞主线程。
 */
@Singleton
class SecretCipher @Inject constructor() {

    private val keyStore: KeyStore by lazy { KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) } }

    @Synchronized
    private fun key(): SecretKey {
        (keyStore.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }

    suspend fun encrypt(plain: String): String = withContext(Dispatchers.IO) { encryptBlocking(plain) }

    /** 解密失败（例如密钥已丢失）返回 null */
    suspend fun decrypt(encoded: String): String? = withContext(Dispatchers.IO) { decryptBlocking(encoded) }

    private fun encryptBlocking(plain: String): String {
        if (plain.isEmpty()) return ""
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val out = ByteArray(1 + cipher.iv.size + encrypted.size)
        out[0] = cipher.iv.size.toByte()
        System.arraycopy(cipher.iv, 0, out, 1, cipher.iv.size)
        System.arraycopy(encrypted, 0, out, 1 + cipher.iv.size, encrypted.size)
        return PREFIX + Base64.encodeToString(out, Base64.NO_WRAP)
    }

    private fun decryptBlocking(encoded: String): String? {
        if (encoded.isEmpty()) return ""
        if (!encoded.startsWith(PREFIX)) return null
        return try {
            val bytes = Base64.decode(encoded.removePrefix(PREFIX), Base64.NO_WRAP)
            val ivSize = bytes[0].toInt()
            val iv = bytes.copyOfRange(1, 1 + ivSize)
            val data = bytes.copyOfRange(1 + ivSize, bytes.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(data), Charsets.UTF_8)
        } catch (e: Exception) {
            Log.w(TAG, "decrypt failed: ${e.javaClass.simpleName}")
            null
        }
    }

    private companion object {
        const val TAG = "SecretCipher"
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val ALIAS = "wardrobe_secrets_v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val PREFIX = "v1:"
    }
}
