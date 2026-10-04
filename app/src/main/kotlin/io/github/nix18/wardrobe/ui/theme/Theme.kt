package io.github.nix18.wardrobe.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.data.settings.ThemeMode

/** 圆角（按同类应用截图量取）：信息流卡片 4dp（[FeedCardShape]），菜单与输入框 10dp，小块 8dp，分组卡片与对话框 14dp，抽屉与弹层 16dp；按钮与标签为胶囊形 */
private val WardrobeShapes = Shapes(
    // 菜单、提示条等小浮层也用较大的圆角
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/** 瀑布流卡片的圆角：同类应用笔记卡片约 4dp */
val FeedCardShape = RoundedCornerShape(4.dp)

/** 字号参考同类应用：标题 17～18sp 加粗，正文 14～15sp，说明 12sp；使用系统字体 */
private val WardrobeTypography = Typography().let { base ->
    fun TextStyle.size(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
        copy(fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = 0.sp)
    base.copy(
        headlineSmall = base.headlineSmall.size(22, 30, FontWeight.SemiBold),
        titleLarge = base.titleLarge.size(18, 26, FontWeight.SemiBold),
        titleMedium = base.titleMedium.size(16, 24, FontWeight.SemiBold),
        titleSmall = base.titleSmall.size(14, 20, FontWeight.SemiBold),
        bodyLarge = base.bodyLarge.size(16, 24),
        bodyMedium = base.bodyMedium.size(14, 20),
        bodySmall = base.bodySmall.size(12, 17),
        labelLarge = base.labelLarge.size(14, 20, FontWeight.Medium),
        labelMedium = base.labelMedium.size(12, 16, FontWeight.Medium),
        labelSmall = base.labelSmall.size(11, 15, FontWeight.Medium),
    )
}

@Composable
fun WardrobeTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> DarkColors
        else -> LightColors
    }
    CompositionLocalProvider(LocalExtraColors provides if (dark) DarkExtraColors else LightExtraColors) {
        MaterialTheme(
            colorScheme = colors,
            typography = WardrobeTypography,
            shapes = WardrobeShapes,
            content = content,
        )
    }
}

/** 品牌红、链接色等 Material 配色之外的颜色 */
val MaterialTheme.extraColors: ExtraColors
    @Composable
    @ReadOnlyComposable
    get() = LocalExtraColors.current
