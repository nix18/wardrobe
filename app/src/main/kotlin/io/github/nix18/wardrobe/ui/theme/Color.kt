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
    /** 顶部文字标签页未选中的文字 */
    val tabInactive: Color,
    /** 底栏背景、未选中文字与顶部分隔线（深色模式不画分隔线） */
    val navBar: Color,
    val navInactive: Color,
    val navDivider: Color,
    /** 灰色轨道上凸起的一块（分段选择的选中项） */
    val raised: Color,
    /** 关闭状态的开关轨道 */
    val trackOff: Color,
    /** 二级页面顶栏：浅色与浅灰画布同色，深色为卡片色（按同类应用“编辑资料 / 推广”页取色） */
    val subPageBar: Color,
    /** 表单行左侧的标签文字、输入框占位文字 */
    val formLabel: Color,
    val hint: Color,
    /** 彩色图标底块（添加弹层等）：浅色底 + 图标色 */
    val tileRed: Tile,
    val tileBlue: Tile,
    val tileGreen: Tile,
)

@Immutable
data class Tile(val container: Color, val content: Color)

/* 深色取自同类应用深色模式截图：底色 #0E0E10，卡片与顶栏 #1A191E，输入框与分隔 #2A292E，文字 #DCDCDC / #9B9B9D / #6D6C71 */

internal val LightExtraColors = ExtraColors(
    brand = Color(0xFFFF2442),
    link = Color(0xFF13386C),
    imageLabel = Color(0x73000000),
    card = Color(0xFFFFFFFF),
    tabInactive = Color(0xFF999999),
    navBar = Color(0xFFFFFFFF),
    navInactive = Color(0xFF999999),
    navDivider = Color(0xFFEEEEEE),
    raised = Color(0xFFFFFFFF),
    trackOff = Color(0xFFE3E3E3),
    subPageBar = Color(0xFFF5F5F5),
    formLabel = Color(0xFF8A8A8A),
    hint = Color(0xFFB9B9B9),
    tileRed = Tile(Color(0xFFFFEEF0), Color(0xFFFF2442)),
    tileBlue = Tile(Color(0xFFEBF2FF), Color(0xFF3B7CF5)),
    tileGreen = Tile(Color(0xFFE8F7EF), Color(0xFF1FA463)),
)

internal val DarkExtraColors = ExtraColors(
    brand = Color(0xFFEB3F4B),
    link = Color(0xFF8DB4E8),
    imageLabel = Color(0x8C000000),
    card = Color(0xFF1A191E),
    tabInactive = Color(0xFFA9A9AC),
    navBar = Color(0xFF000000),
    navInactive = Color(0xFF6D6C71),
    navDivider = Color(0x00000000),
    raised = Color(0xFF3F3E45),
    trackOff = Color(0xFF3F3E45),
    subPageBar = Color(0xFF1A191E),
    formLabel = Color(0xFF8E8E93),
    hint = Color(0xFF5E5D63),
    tileRed = Tile(Color(0xFF302529), Color(0xFFF07077)),
    tileBlue = Tile(Color(0xFF212936), Color(0xFF5B95F5)),
    tileGreen = Tile(Color(0xFF252F30), Color(0xFF5CCB94)),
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
    primaryContainer = Color(0xFF3A1A20),
    onPrimaryContainer = Color(0xFFFF9AA6),
    inversePrimary = Color(0xFFE6203A),
    secondary = Color(0xFFDCDCDE),
    onSecondary = Color(0xFF1A191E),
    secondaryContainer = Color(0xFF2A292E),
    onSecondaryContainer = Color(0xFFDCDCDE),
    tertiary = Color(0xFF8DB4E8),
    onTertiary = Color(0xFF0B1F3A),
    tertiaryContainer = Color(0xFF1B2A40),
    onTertiaryContainer = Color(0xFFC6DBF5),
    background = Color(0xFF0E0E10),
    onBackground = Color(0xFFDCDCDE),
    surface = Color(0xFF1A191E),
    onSurface = Color(0xFFDCDCDE),
    surfaceVariant = Color(0xFF2A292E),
    onSurfaceVariant = Color(0xFF9B9B9D),
    surfaceTint = Color(0x00000000),
    inverseSurface = Color(0xFFDCDCDE),
    inverseOnSurface = Color(0xFF1A191E),
    error = Color(0xFFFF6B5E),
    onError = Color(0xFF3B0907),
    errorContainer = Color(0xFF3D1514),
    onErrorContainer = Color(0xFFFFB4AB),
    outline = Color(0xFF6D6C71),
    outlineVariant = Color(0xFF2A292E),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF2A292E),
    surfaceDim = Color(0xFF0E0E10),
    surfaceContainerLowest = Color(0xFF0E0E10),
    surfaceContainerLow = Color(0xFF1A191E),
    surfaceContainer = Color(0xFF1A191E),
    surfaceContainerHigh = Color(0xFF232228),
    surfaceContainerHighest = Color(0xFF2A292E),
)
