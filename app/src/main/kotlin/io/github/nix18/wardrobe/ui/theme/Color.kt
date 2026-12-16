package io.github.nix18.wardrobe.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/*
 * 小衣柜 v2.0 法式山茶花水彩手帐（Camellia Watercolor & Fashion Lookbook Atelier）配色：
 * - 日间模式：温润棉浆水彩画纸 (#FBF8F4) + 纯净手帐相纸白卡 (#FFFEFC)，
 *   既告别冷硬工业灰，又不干扰浅色衣物的真实色彩还原。
 *   主色为温柔干枯山茶玫瑰豆沙粉 (#B85D6F)，搭配尤加利叶水彩绿 (#5B7D6A / #E3EEE7)、
 *   山茶花瓣淡彩晕染 (#F9E4E8) 与香槟黄铜金 (#D49B4B)。
 * - 夜间模式：丝绒暮色衣帽间 (#181418) + 暖紫檀卡片 (#241E24) + 山茶丝缎粉 (#F3A6B6) 与暖台灯琥珀微光 (#F7CE86)。
 */

/** Material 配色之外的水彩手帐与工坊语义扩展色 */
@Immutable
data class ExtraColors(
    /** 品牌色：选中状态、已收藏、底栏火漆印章加号 */
    val brand: Color,
    /** 叠在图片上的半透明墨色标签底色 */
    val imageLabel: Color,
    /** 手帐画册信息流卡片 */
    val card: Color,
    /** 标签页未选中的文字 */
    val tabInactive: Color,
    /** 悬浮胶囊底栏背景、未选中的图标与文字、描边分隔线 */
    val navBar: Color,
    val navInactive: Color,
    val navDivider: Color,
    /** 轨道上凸起的一块（分段选择的选中项） */
    val raised: Color,
    /** 关闭状态的开关轨道 */
    val trackOff: Color,
    /** 二级页面顶栏 */
    val subPageBar: Color,
    /** 表单行左侧的标签文字、输入框占位文字 */
    val formLabel: Color,
    val hint: Color,
    /** 水彩山茶花瓣晕染色（日间淡山茶粉，夜间丝绒玫瑰暗影） */
    val watercolorBlush: Color,
    /** 水彩尤加利叶晕染色 / 安心徽章底色 */
    val watercolorSage: Color,
    /** 阳光百叶窗高光束 / 镜框细高光 */
    val sunbeamHighlight: Color,
    /** 柔和手帐纸张投影 */
    val paperShadow: Color,
    /** 香槟黄铜金 / 星芒印章金 */
    val starAmber: Color,
    /** 香槟黄铜浅底托 */
    val starAmberSoft: Color,
    /** 工坊猫咪「绒绒」的樱花粉腮红 */
    val spriteBlush: Color,
)

internal val LightExtraColors = ExtraColors(
    brand = Color(0xFFB85D6F),
    imageLabel = Color(0x78251D22),
    card = Color(0xFFFFFEFC),
    tabInactive = Color(0xFF7A6D73),
    navBar = Color(0xFFFFFEFC),
    navInactive = Color(0xFF988A90),
    navDivider = Color(0xFFEBE1E4),
    raised = Color(0xFFFFFFFF),
    trackOff = Color(0xFFE5DCE0),
    subPageBar = Color(0xFFFBF8F4),
    formLabel = Color(0xFF83757B),
    hint = Color(0xFFBEB1B7),
    watercolorBlush = Color(0xFFF9E4E8),
    watercolorSage = Color(0xFFE3EEE7),
    sunbeamHighlight = Color(0xB3FFFFFF),
    paperShadow = Color(0x18523640),
    starAmber = Color(0xFFD49B4B),
    starAmberSoft = Color(0xFFFCF2DF),
    spriteBlush = Color(0xFFF49DAC),
)

internal val DarkExtraColors = ExtraColors(
    brand = Color(0xFFF3A6B6),
    imageLabel = Color(0x8C120E12),
    card = Color(0xFF241E24),
    tabInactive = Color(0xFFB8AAB2),
    navBar = Color(0xFF241E24),
    navInactive = Color(0xFF887A82),
    navDivider = Color(0x26FFE6EE),
    raised = Color(0xFF3D333D),
    trackOff = Color(0xFF3D333D),
    subPageBar = Color(0xFF241E24),
    formLabel = Color(0xFFADA0A8),
    hint = Color(0xFF6D6068),
    watercolorBlush = Color(0xFF34222A),
    watercolorSage = Color(0xFF1F2B25),
    sunbeamHighlight = Color(0x1FFFEAF0),
    paperShadow = Color(0x59000000),
    starAmber = Color(0xFFF7CE86),
    starAmberSoft = Color(0xFF382D1E),
    spriteBlush = Color(0xFFFF9EB0),
)

val LocalExtraColors = staticCompositionLocalOf { LightExtraColors }

internal val LightColors = lightColorScheme(
    primary = Color(0xFFB85D6F),
    onPrimary = Color(0xFFFFFAFB),
    primaryContainer = Color(0xFFF9E4E8),
    onPrimaryContainer = Color(0xFF7D2E3F),
    inversePrimary = Color(0xFFF3A6B6),
    secondary = Color(0xFF6E5760),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF3E8EC),
    onSecondaryContainer = Color(0xFF3B2830),
    tertiary = Color(0xFF5B7D6A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE3EEE7),
    onTertiaryContainer = Color(0xFF1E3B2B),
    background = Color(0xFFFBF8F4),
    onBackground = Color(0xFF251E22),
    surface = Color(0xFFFFFEFC),
    onSurface = Color(0xFF251E22),
    surfaceVariant = Color(0xFFF3ECEF),
    onSurfaceVariant = Color(0xFF605359),
    surfaceTint = Color(0x00000000),
    inverseSurface = Color(0xFF362D32),
    inverseOnSurface = Color(0xFFFAF1F4),
    error = Color(0xFFD4464A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDECEE),
    onErrorContainer = Color(0xFF991B21),
    outline = Color(0xFF988A90),
    outlineVariant = Color(0xFFEBE1E4),
    scrim = Color(0xFF191216),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFEDE3E6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFEFC),
    surfaceContainer = Color(0xFFFFFEFC),
    surfaceContainerHigh = Color(0xFFFFFEFC),
    surfaceContainerHighest = Color(0xFFF3ECEF),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFFF3A6B6),
    onPrimary = Color(0xFF4F1625),
    primaryContainer = Color(0xFF42252D),
    onPrimaryContainer = Color(0xFFFFD9E0),
    inversePrimary = Color(0xFFB85D6F),
    secondary = Color(0xFFDAC0C9),
    onSecondary = Color(0xFF3C2931),
    secondaryContainer = Color(0xFF3A2B32),
    onSecondaryContainer = Color(0xFFF7DCE5),
    tertiary = Color(0xFFA3CCB4),
    onTertiary = Color(0xFF133723),
    tertiaryContainer = Color(0xFF213228),
    onTertiaryContainer = Color(0xFFC0E9D0),
    background = Color(0xFF181418),
    onBackground = Color(0xFFF4ECF0),
    surface = Color(0xFF241E24),
    onSurface = Color(0xFFF4ECF0),
    surfaceVariant = Color(0xFF342B34),
    onSurfaceVariant = Color(0xFFC9BCC4),
    surfaceTint = Color(0x00000000),
    inverseSurface = Color(0xFFF4ECF0),
    inverseOnSurface = Color(0xFF362D32),
    error = Color(0xFFFF757A),
    onError = Color(0xFF3F090D),
    errorContainer = Color(0xFF3F161A),
    onErrorContainer = Color(0xFFFFB3B6),
    outline = Color(0xFF887A82),
    outlineVariant = Color(0xFF3A303A),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF352C35),
    surfaceDim = Color(0xFF181418),
    surfaceContainerLowest = Color(0xFF130F13),
    surfaceContainerLow = Color(0xFF241E24),
    surfaceContainer = Color(0xFF241E24),
    surfaceContainerHigh = Color(0xFF2E262E),
    surfaceContainerHighest = Color(0xFF382E38),
)
