package io.github.nix18.wardrobe.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/*
 * 品牌配色：由种子色 #8B6F5A 通过 Material Color Utilities（Tonal Spot 方案）生成，
 * 暖调中性色 + 干邑棕主色，适合衣物照片作为视觉主体。
 * Android 12+ 默认使用系统动态取色，可在设置中关闭。
 */

internal val LightColors = lightColorScheme(
    primary = Color(0xFF88511E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDCC3),
    onPrimaryContainer = Color(0xFF6C3A07),
    inversePrimary = Color(0xFFFFB77D),
    secondary = Color(0xFF745944),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDCC3),
    onSecondaryContainer = Color(0xFF5A422E),
    tertiary = Color(0xFF5C6236),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE1E7B0),
    onTertiaryContainer = Color(0xFF454A21),
    background = Color(0xFFFFF8F5),
    onBackground = Color(0xFF221A14),
    surface = Color(0xFFFFF8F5),
    onSurface = Color(0xFF221A14),
    surfaceVariant = Color(0xFFF3DFD2),
    onSurfaceVariant = Color(0xFF51443B),
    surfaceTint = Color(0xFF88511E),
    inverseSurface = Color(0xFF382F28),
    inverseOnSurface = Color(0xFFFEEEE4),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    outline = Color(0xFF847469),
    outlineVariant = Color(0xFFD6C3B6),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFF8F5),
    surfaceContainer = Color(0xFFFBEBE1),
    surfaceContainerHigh = Color(0xFFF5E5DB),
    surfaceContainerHighest = Color(0xFFEFE0D6),
    surfaceContainerLow = Color(0xFFFFF1E9),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE7D7CE),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB77D),
    onPrimary = Color(0xFF4D2600),
    primaryContainer = Color(0xFF6C3A07),
    onPrimaryContainer = Color(0xFFFFDCC3),
    inversePrimary = Color(0xFF88511E),
    secondary = Color(0xFFE3C0A6),
    onSecondary = Color(0xFF422C1A),
    secondaryContainer = Color(0xFF5A422E),
    onSecondaryContainer = Color(0xFFFFDCC3),
    tertiary = Color(0xFFC5CB96),
    onTertiary = Color(0xFF2E330D),
    tertiaryContainer = Color(0xFF454A21),
    onTertiaryContainer = Color(0xFFE1E7B0),
    background = Color(0xFF19120C),
    onBackground = Color(0xFFEFE0D6),
    surface = Color(0xFF19120C),
    onSurface = Color(0xFFEFE0D6),
    surfaceVariant = Color(0xFF51443B),
    onSurfaceVariant = Color(0xFFD6C3B6),
    surfaceTint = Color(0xFFFFB77D),
    inverseSurface = Color(0xFFEFE0D6),
    inverseOnSurface = Color(0xFF382F28),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF9E8E82),
    outlineVariant = Color(0xFF51443B),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF413731),
    surfaceContainer = Color(0xFF261E18),
    surfaceContainerHigh = Color(0xFF312822),
    surfaceContainerHighest = Color(0xFF3C332C),
    surfaceContainerLow = Color(0xFF221A14),
    surfaceContainerLowest = Color(0xFF140D08),
    surfaceDim = Color(0xFF19120C),
)

