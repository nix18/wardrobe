package io.github.nix18.wardrobe.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/*
 * 配色参考同类应用：近白的浅灰画布 + 白色卡片，界面尽量“透明”，让衣物照片成为主角；
 * 品牌红是唯一的饱和色，只用于选中指示、已收藏、主要按钮与底栏中间的添加按钮。
 *
 * - 品牌红 #FF2442 用于图形元素（指示条、心形、加号底色），与白色的对比度 3.8:1，满足非文字元素 3:1；
 * - 文字与按钮使用稍深的 #E6203A（同类应用的按下态），与白色对比度 4.5:1；
 * - 中性色按同类应用的透明度层级换算为实色：主文字 80%、次要 62%、说明 45% 黑。
 */

/** Material 配色之外的品牌色 */
@Immutable
data class ExtraColors(
    /** 品牌红：选中指示条、已收藏、底栏加号 */
    val brand: Color,
    /** #话题 链接色 */
    val link: Color,
    /** 叠在图片上的半透明标签底色 */
    val imageLabel: Color,
    /** 信息流卡片（浅色为白色，叠在浅灰画布上） */
    val card: Color,
)

internal val LightExtraColors = ExtraColors(
    brand = Color(0xFFFF2442),
    link = Color(0xFF13386C),
    imageLabel = Color(0x73000000),
    card = Color(0xFFFFFFFF),
)

internal val DarkExtraColors = ExtraColors(
    brand = Color(0xFFFF2442),
    link = Color(0xFF8DB4E8),
    imageLabel = Color(0x8C000000),
    card = Color(0xFF1C1C1E),
)

val LocalExtraColors = staticCompositionLocalOf { LightExtraColors }

internal val LightColors = lightColorScheme(
    primary = Color(0xFFE6203A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFECEE),
    onPrimaryContainer = Color(0xFFB3001F),
    inversePrimary = Color(0xFFFF8A9A),
    // 次要色为中性灰：浅灰按钮、选中的筛选标签
    secondary = Color(0xFF333333),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF5F5F5),
    onSecondaryContainer = Color(0xFF333333),
    tertiary = Color(0xFF13386C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE8EEF7),
    onTertiaryContainer = Color(0xFF13386C),
    background = Color(0xFFF5F5F5),
    onBackground = Color(0xFF333333),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF333333),
    // 白色表面上的浅灰填充：输入框、标签、图片占位
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF666666),
    surfaceTint = Color(0x00000000),
    inverseSurface = Color(0xFF333333),
    inverseOnSurface = Color(0xFFFFFFFF),
    error = Color(0xFFD93025),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDEDEC),
    onErrorContainer = Color(0xFFA50E0E),
    outline = Color(0xFF999999),
    outlineVariant = Color(0xFFEEEEEE),
    scrim = Color(0xFF000000),
    // 卡片、弹层、菜单、对话框都是白色；最高一级是浅灰填充
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFEBEBEB),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFF5F5F5),
)

internal val DarkColors = darkColorScheme(
    // 深色下文字链接对比度 4.8:1，按钮白字 3.9:1（粗体按钮文字）
    primary = Color(0xFFF2384F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF3D1218),
    onPrimaryContainer = Color(0xFFFFB3BC),
    inversePrimary = Color(0xFFE6203A),
    secondary = Color(0xFFE6E6E6),
    onSecondary = Color(0xFF1C1C1E),
    secondaryContainer = Color(0xFF2A2A2C),
    onSecondaryContainer = Color(0xFFE6E6E6),
    tertiary = Color(0xFF8DB4E8),
    onTertiary = Color(0xFF0B1F3A),
    tertiaryContainer = Color(0xFF1B2A40),
    onTertiaryContainer = Color(0xFFC6DBF5),
    background = Color(0xFF0F0F0F),
    onBackground = Color(0xFFE6E6E6),
    surface = Color(0xFF1C1C1E),
    onSurface = Color(0xFFE6E6E6),
    surfaceVariant = Color(0xFF2A2A2C),
    onSurfaceVariant = Color(0xFFABABAB),
    surfaceTint = Color(0x00000000),
    inverseSurface = Color(0xFFE6E6E6),
    inverseOnSurface = Color(0xFF1C1C1E),
    error = Color(0xFFFF6B5E),
    onError = Color(0xFF3B0907),
    errorContainer = Color(0xFF3D1514),
    onErrorContainer = Color(0xFFFFB4AB),
    outline = Color(0xFF8A8A8A),
    outlineVariant = Color(0xFF2C2C2E),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF2A2A2C),
    surfaceDim = Color(0xFF0F0F0F),
    surfaceContainerLowest = Color(0xFF141414),
    surfaceContainerLow = Color(0xFF1C1C1E),
    surfaceContainer = Color(0xFF1C1C1E),
    surfaceContainerHigh = Color(0xFF242426),
    surfaceContainerHighest = Color(0xFF2A2A2C),
)
