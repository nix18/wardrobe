package io.github.nix18.wardrobe.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.data.settings.ThemeMode

/**
 * 圆角：菜单与内框 10dp，输入框与缩略图 14dp，提示条与小卡 18dp，分组卡片与对话框 22dp，大面板与弹层 28dp；
 * 按钮与标签为胶囊形，拍立得瀑布流卡片见 [FeedCardShape]。
 */
private val WardrobeShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** 拍立得相纸瀑布流卡片圆角 */
val FeedCardShape = RoundedCornerShape(16.dp)

/** 字号：页面标题 20sp、卡片标题 16sp（半粗），正文 15 / 14sp，说明 12sp；保留舒展行高营造手帐呼吸感 */
private val WardrobeTypography = Typography().let { base ->
    fun TextStyle.size(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
        copy(fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = 0.sp)
    base.copy(
        headlineSmall = base.headlineSmall.size(24, 32, FontWeight.SemiBold),
        titleLarge = base.titleLarge.size(20, 28, FontWeight.SemiBold),
        titleMedium = base.titleMedium.size(16, 24, FontWeight.SemiBold),
        titleSmall = base.titleSmall.size(14, 20, FontWeight.SemiBold),
        bodyLarge = base.bodyLarge.size(15, 22),
        bodyMedium = base.bodyMedium.size(14, 20),
        bodySmall = base.bodySmall.size(12, 18),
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
    val dynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colors = when {
        dynamic -> (if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)).withCanvasRoles(dark)
        dark -> DarkColors
        else -> LightColors
    }
    val extra = when {
        dynamic -> dynamicExtraColors(colors, dark)
        dark -> DarkExtraColors
        else -> LightExtraColors
    }
    CompositionLocalProvider(LocalExtraColors provides extra) {
        MaterialTheme(
            colorScheme = colors,
            typography = WardrobeTypography,
            shapes = WardrobeShapes,
            content = content,
        )
    }
}

/** 品牌色、卡片色、纸雕层次色等 Material 配色之外的语义色 */
val MaterialTheme.extraColors: ExtraColors
    @Composable
    @ReadOnlyComposable
    get() = LocalExtraColors.current

private fun ColorScheme.withCanvasRoles(dark: Boolean): ColorScheme =
    if (dark) {
        copy(
            background = surfaceContainerLowest,
            surface = surfaceContainer,
            surfaceVariant = surfaceContainerHighest,
            surfaceTint = Color.Transparent,
        )
    } else {
        copy(
            background = surfaceContainer,
            surface = surfaceContainerLowest,
            surfaceVariant = surfaceContainerHigh,
            surfaceTint = Color.Transparent,
        )
    }

private fun dynamicExtraColors(scheme: ColorScheme, dark: Boolean) = ExtraColors(
    brand = scheme.primary,
    imageLabel = if (dark) Color(0x8C000000) else Color(0x73000000),
    card = scheme.surface,
    tabInactive = scheme.onSurfaceVariant,
    navBar = scheme.surface,
    navInactive = scheme.outline,
    navDivider = if (dark) scheme.outlineVariant.copy(alpha = 0.4f) else scheme.outlineVariant,
    raised = if (dark) scheme.surfaceBright else scheme.surfaceContainerLowest,
    trackOff = scheme.surfaceContainerHighest,
    subPageBar = if (dark) scheme.surface else scheme.background,
    formLabel = scheme.onSurfaceVariant,
    hint = scheme.outline,
    watercolorBlush = scheme.primaryContainer.copy(alpha = if (dark) 0.55f else 0.72f),
    watercolorSage = scheme.tertiaryContainer.copy(alpha = if (dark) 0.55f else 0.75f),
    sunbeamHighlight = if (dark) Color(0x1FFFFFFF) else Color(0xB3FFFFFF),
    paperShadow = if (dark) Color(0x59000000) else Color(0x18000000),
    starAmber = if (dark) Color(0xFFF7CE86) else Color(0xFFD49B4B),
    starAmberSoft = if (dark) Color(0xFF382D1E) else Color(0xFFFCF2DF),
    spriteBlush = if (dark) Color(0xFFFF9EB0) else Color(0xFFF49DAC),
)
