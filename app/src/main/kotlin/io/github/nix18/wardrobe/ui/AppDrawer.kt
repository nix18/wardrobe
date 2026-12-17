package io.github.nix18.wardrobe.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.atelier.AtelierBackdrop
import io.github.nix18.wardrobe.ui.components.atelier.RongrongCatAvatar
import io.github.nix18.wardrobe.ui.components.atelier.RongrongMood
import io.github.nix18.wardrobe.ui.components.atelier.atelierFrame
import io.github.nix18.wardrobe.ui.components.atelier.rememberMotionAllowed
import io.github.nix18.wardrobe.ui.theme.extraColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 抽屉里的入口 */
enum class DrawerEntry(@param:DrawableRes val icon: Int, @param:StringRes val label: Int) {
    IMPORT(R.drawable.ic_photo_library, R.string.wardrobe_batch_import),
    TASKS(R.drawable.ic_checklist, R.string.tasks_title),
    CATEGORIES(R.drawable.ic_cat_top, R.string.settings_categories),
    STYLES(R.drawable.ic_palette, R.string.settings_styles),
    LOCATIONS(R.drawable.ic_wardrobe, R.string.settings_locations),
    MODELS(R.drawable.ic_mannequin, R.string.settings_bodies),
    AI(R.drawable.ic_ai, R.string.settings_ai_providers),
    SYNC(R.drawable.ic_cloud, R.string.drawer_sync),
    DEDUPE(R.drawable.ic_scan, R.string.search_tab_image),
    ABOUT(R.drawable.ic_info, R.string.drawer_about),
    SETTINGS(R.drawable.ic_settings, R.string.drawer_settings),
}

@Composable
internal fun AppDrawer(
    taskCount: Int,
    onEntry: (DrawerEntry) -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
) {
    ModalDrawerSheet(
        modifier = modifier.width(306.dp),
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        if (visible) {
            DrawerContent(taskCount = taskCount, onEntry = onEntry, animateEntrance = true)
        }
    }
}

private val DrawerGroups = listOf(
    listOf(DrawerEntry.IMPORT, DrawerEntry.TASKS),
    listOf(DrawerEntry.CATEGORIES, DrawerEntry.STYLES, DrawerEntry.LOCATIONS),
    listOf(DrawerEntry.MODELS, DrawerEntry.AI, DrawerEntry.SYNC),
    listOf(DrawerEntry.DEDUPE, DrawerEntry.SETTINGS, DrawerEntry.ABOUT),
)

@Composable
internal fun DrawerContent(
    taskCount: Int,
    onEntry: (DrawerEntry) -> Unit,
    animateEntrance: Boolean = false,
) {
    val extra = MaterialTheme.extraColors
    val motionAllowed = rememberMotionAllowed()
    val shouldAnimate = animateEntrance && motionAllowed
    val headerTilt = remember { Animatable(if (shouldAnimate) -5f else 0f) }

    LaunchedEffect(shouldAnimate) {
        if (shouldAnimate) {
            headerTilt.animateTo(0f, spring(dampingRatio = 0.44f, stiffness = 260f))
        } else {
            headerTilt.snapTo(0f)
        }
    }

    Column(
        Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding(),
    ) {
        AtelierBackdrop(Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = extra.card.copy(alpha = 0.82f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 16.dp)
                    .atelierFrame(
                        color = extra.starAmber.copy(alpha = 0.34f),
                        inset = 4.dp,
                        cornerRadius = 16.dp,
                    ),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_logo),
                        contentDescription = null,
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(13.dp)),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            stringResource(R.string.v2_wardrobe_subtitle_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    RongrongCatAvatar(
                        mood = if (taskCount > 0) RongrongMood.STYLING else RongrongMood.COZY,
                        purring = shouldAnimate,
                        waving = shouldAnimate,
                        size = 46.dp,
                        modifier = Modifier.graphicsLayer { rotationZ = headerTilt.value },
                    )
                }
            }
        }

        Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
            var flatIndex = 0
            DrawerGroups.forEachIndexed { groupIdx, group ->
                if (groupIdx > 0) {
                    HorizontalDivider(
                        Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
                group.forEach { entry ->
                    val currentIdx = flatIndex++
                    HangerSwingDrawerRow(
                        flatIndex = currentIdx,
                        animateEntrance = shouldAnimate,
                        entry = entry,
                        count = if (entry == DrawerEntry.TASKS) taskCount else 0,
                        onEntry = onEntry,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

/**
 * 侧边栏菜单行：抽屉拉开时如衣杆上的棉麻吊牌依次错落轻摆落定，按压时带风铃式图标微颤与花瓣底晕。
 */
@Composable
private fun HangerSwingDrawerRow(
    flatIndex: Int,
    animateEntrance: Boolean,
    entry: DrawerEntry,
    count: Int,
    onEntry: (DrawerEntry) -> Unit,
) {
    val extra = MaterialTheme.extraColors
    val motionAllowed = rememberMotionAllowed()
    val slideProgress = remember { Animatable(if (animateEntrance) 0f else 1f) }
    val swingDeg = remember { Animatable(if (animateEntrance) -5.4f else 0f) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val iconJingle = remember { Animatable(0f) }

    LaunchedEffect(animateEntrance) {
        if (!animateEntrance) {
            slideProgress.snapTo(1f)
            swingDeg.snapTo(0f)
            return@LaunchedEffect
        }
        delay((flatIndex * 22L).coerceAtMost(190L))
        launch {
            slideProgress.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = 380f))
        }
        launch {
            swingDeg.animateTo(0f, spring(dampingRatio = 0.42f, stiffness = 240f))
        }
    }

    LaunchedEffect(isPressed) {
        if (isPressed && motionAllowed) {
            iconJingle.snapTo(-9f)
            iconJingle.animateTo(0f, spring(dampingRatio = 0.35f, stiffness = 420f))
        }
    }

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && motionAllowed) 0.962f else 1f,
        animationSpec = spring(dampingRatio = 0.46f, stiffness = 500f),
        label = "drawer-row-scale",
    )
    val rowBg by animateColorAsState(
        targetValue = if (isPressed) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.50f)
        } else {
            Color.Transparent
        },
        label = "drawer-row-bg",
    )

    Row(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val p = slideProgress.value
                alpha = p.coerceIn(0f, 1f)
                translationX = (1f - p) * (-22.dp.toPx())
                transformOrigin = TransformOrigin(0.08f, 0.20f)
                rotationZ = swingDeg.value + (if (isPressed && motionAllowed) 1.1f else 0f)
                scaleX = pressScale
                scaleY = pressScale
            }
            .heightIn(min = 50.dp)
            .clip(CircleShape)
            .background(rowBg)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = { onEntry(entry) },
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(
                id = entry.icon,
                contentDescription = null,
                tint = extra.brand,
                size = 19.dp,
                modifier = Modifier.graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 0.12f)
                    rotationZ = iconJingle.value
                },
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            stringResource(entry.label),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (count > 0) CountBadge(count)
    }
}
