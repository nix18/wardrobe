package io.github.nix18.wardrobe.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/*
 * 小衣柜配色：浅灰画布 + 白色卡片，界面尽量克制，让衣物照片成为主角。
 * 品牌主色陶土棕 #B85A35 只用于选中状态、已收藏、主要按钮与底栏中间的添加按钮，与白色的对比度约 4.6:1；
 * 中性色带一点主色的色相。深色模式为近黑画布 + 深灰卡片，主色换成同色相的浅色（按钮上为深色文字）。
 * 删除等危险操作与数字角标用错误色（红色），不与品牌色混用。
 */

/** Material 配色之外的颜色 */
@Immutable
data class ExtraColors(
    /** 品牌色：选中状态、已收藏、底栏加号（浅色为主色，深色为同色相的浅色） */
    val brand: Color,
    /** 叠在图片上的半透明标签底色 */
    val imageLabel: Color,
    /** 信息流卡片（浅色为白色，叠在浅灰画布上） */
    val card: Color,
    /** 标签页未选中的文字 */
    val tabInactive: Color,
    /** 底栏背景、未选中的图标与文字、顶部分隔线（深色模式不画分隔线） */
    val navBar: Color,
    val navInactive: Color,
    val navDivider: Color,
    /** 灰色轨道上凸起的一块（分段选择的选中项） */
    val raised: Color,
    /** 关闭状态的开关轨道 */
    val trackOff: Color,
    /** 二级页面顶栏：浅色与浅灰画布同色，深色为卡片色 */
    val subPageBar: Color,
    /** 表单行左侧的标签文字、输入框占位文字 */
    val formLabel: Color,
    val hint: Color,
)

internal val LightExtraColors = ExtraColors(
    brand = Color(0xFFB85A35),
    imageLabel = Color(0x73000000),
    card = Color(0xFFFFFFFF),
    tabInactive = Color(0xFF7A726D),
    navBar = Color(0xFFFFFFFF),
    navInactive = Color(0xFF968D88),
    navDivider = Color(0xFFEAE4E0),
    raised = Color(0xFFFFFFFF),
    trackOff = Color(0xFFE0DAD6),
    subPageBar = Color(0xFFF7F4F2),
    formLabel = Color(0xFF877F7A),
    hint = Color(0xFFBDB5B0),
)

internal val DarkExtraColors = ExtraColors(
    brand = Color(0xFFFFB59A),
    imageLabel = Color(0x8C000000),
    card = Color(0xFF211B18),
    tabInactive = Color(0xFFB3A9A4),
    navBar = Color(0xFF211B18),
    navInactive = Color(0xFF82776F),
    navDivider = Color(0x00000000),
    raised = Color(0xFF423934),
    trackOff = Color(0xFF423934),
    subPageBar = Color(0xFF211B18),
    formLabel = Color(0xFFA79D98),
    hint = Color(0xFF675E59),
)

val LocalExtraColors = staticCompositionLocalOf { LightExtraColors }

internal val LightColors = lightColorScheme(
    primary = Color(0xFFB85A35),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF6E4DB),
    onPrimaryContainer = Color(0xFF99421F),
    inversePrimary = Color(0xFFFFB59A),
    secondary = Color(0xFF4A4340),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF2EEEB),
    onSecondaryContainer = Color(0xFF322C29),
    tertiary = Color(0xFF00676F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCFF2F5),
    onTertiaryContainer = Color(0xFF003A3F),
    background = Color(0xFFF7F4F2),
    onBackground = Color(0xFF1D1B1A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1D1B1A),
    surfaceVariant = Color(0xFFF3EFEC),
    onSurfaceVariant = Color(0xFF665F5A),
    surfaceTint = Color(0x00000000),
    inverseSurface = Color(0xFF33302E),
    inverseOnSurface = Color(0xFFF7F1EE),
    error = Color(0xFFD93025),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDEDEC),
    onErrorContainer = Color(0xFFA50E0E),
    outline = Color(0xFF968D88),
    outlineVariant = Color(0xFFEAE4E0),
    scrim = Color(0xFF000000),
    // 卡片、弹层、菜单、对话框都是白色；最高一级是浅灰填充
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFEAE6E3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFF3EFEC),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB59A),
    onPrimary = Color(0xFF5B1B00),
    primaryContainer = Color(0xFF3A2620),
    onPrimaryContainer = Color(0xFFFFDBCF),
    inversePrimary = Color(0xFFB85A35),
    secondary = Color(0xFFD3C8C3),
    onSecondary = Color(0xFF362F2C),
    secondaryContainer = Color(0xFF332B27),
    onSecondaryContainer = Color(0xFFEDE2DD),
    tertiary = Color(0xFF75D5E0),
    onTertiary = Color(0xFF00363B),
    tertiaryContainer = Color(0xFF11363A),
    onTertiaryContainer = Color(0xFFA5EEF6),
    background = Color(0xFF120E0C),
    onBackground = Color(0xFFEFE4DF),
    surface = Color(0xFF211B18),
    onSurface = Color(0xFFEFE4DF),
    surfaceVariant = Color(0xFF322A26),
    onSurfaceVariant = Color(0xFFB3A9A4),
    surfaceTint = Color(0x00000000),
    inverseSurface = Color(0xFFEFE4DF),
    inverseOnSurface = Color(0xFF33302E),
    error = Color(0xFFFF6B5E),
    onError = Color(0xFF3B0907),
    errorContainer = Color(0xFF3D1514),
    onErrorContainer = Color(0xFFFFB4AB),
    outline = Color(0xFF82776F),
    outlineVariant = Color(0xFF322A26),
    scrim = Color(0xFF000000),
    // 层次：画布 < 卡片 < 稍亮的浮层 < 输入框与分隔
    surfaceBright = Color(0xFF322A26),
    surfaceDim = Color(0xFF120E0C),
    surfaceContainerLowest = Color(0xFF120E0C),
    surfaceContainerLow = Color(0xFF211B18),
    surfaceContainer = Color(0xFF211B18),
    surfaceContainerHigh = Color(0xFF2A2320),
    surfaceContainerHighest = Color(0xFF322A26),
)
