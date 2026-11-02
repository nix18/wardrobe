package io.github.nix18.wardrobe.data.tasks

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 会冻结后台应用的系统：ColorOS（OPPO、realme、一加）、MIUI / HyperOS、OriginOS、EMUI / HarmonyOS 等，
 * 熄屏或切到后台约半分钟后，即使有前台服务、持有唤醒锁也会把应用冻结，直到回到应用才解冻，生成因此停在半路。
 * 只有用户在系统设置里给应用「允许后台行为」（或电池设为「无限制」）才不冻结，应用自己无法开启，
 * 所以在这些系统上第一次生图时提示一次，后台任务页也常驻一条说明。
 */
@Singleton
class BackgroundLimits @Inject constructor(@param:ApplicationContext context: Context) {

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _tipShown = MutableStateFlow(prefs.getBoolean(KEY_TIP_SHOWN, false))

    /** 第一次生图时的提示是否已经显示过 */
    val tipShown: StateFlow<Boolean> = _tipShown.asStateFlow()

    fun markTipShown() {
        prefs.edit { putBoolean(KEY_TIP_SHOWN, true) }
        _tipShown.value = true
    }

    companion object {
        private const val PREFS = "ui"
        private const val KEY_TIP_SHOWN = "shown_background_tip"

        private val STRICT_MANUFACTURERS = setOf(
            "oppo", "realme", "oneplus", "xiaomi", "redmi", "poco", "vivo", "iqoo", "huawei", "honor", "meizu",
        )

        /** 当前手机的系统是否会冻结后台应用 */
        val strict: Boolean = Build.MANUFACTURER.lowercase() in STRICT_MANUFACTURERS

        /** 打开本应用的「应用信息」页：耗电管理（允许后台行为）、电池优化都在这里 */
        fun openAppSettings(context: Context) {
            val details = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            try {
                context.startActivity(details)
            } catch (_: ActivityNotFoundException) {
                context.startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        }
    }
}
