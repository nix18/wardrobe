package io.github.nix18.wardrobe.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.RectangleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.theme.extraColors

/** 抽屉里的入口 */
enum class DrawerEntry(@DrawableRes val icon: Int, @StringRes val label: Int) {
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

/**
 * 左侧抽屉（参考同类应用）：浅灰 / 近黑底上的圆角分组卡片，每行线性图标 + 文字，有任务时显示红点；
 * 底部三个圆形按钮：以图查重、关于、设置。
 */
@Composable
internal fun AppDrawer(taskCount: Int, onEntry: (DrawerEntry) -> Unit, modifier: Modifier = Modifier) {
    ModalDrawerSheet(
        modifier = modifier.width(300.dp),
        drawerShape = RectangleShape,
        drawerContainerColor = MaterialTheme.colorScheme.background,
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        DrawerContent(taskCount, onEntry)
    }
}

@Composable
internal fun DrawerContent(taskCount: Int, onEntry: (DrawerEntry) -> Unit) {
    Column(Modifier.fillMaxHeight().statusBarsPadding().navigationBarsPadding()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 14.dp, end = 14.dp, top = 20.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DrawerGroup { DrawerRow(DrawerEntry.IMPORT, onEntry) }
            DrawerGroup { DrawerRow(DrawerEntry.TASKS, onEntry, dot = taskCount > 0) }
            DrawerGroup {
                DrawerRow(DrawerEntry.CATEGORIES, onEntry)
                DrawerRow(DrawerEntry.STYLES, onEntry)
                DrawerRow(DrawerEntry.LOCATIONS, onEntry)
            }
            DrawerGroup {
                DrawerRow(DrawerEntry.MODELS, onEntry)
                DrawerRow(DrawerEntry.AI, onEntry)
                DrawerRow(DrawerEntry.SYNC, onEntry)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            listOf(DrawerEntry.DEDUPE, DrawerEntry.ABOUT, DrawerEntry.SETTINGS).forEach { entry ->
                CircleEntry(entry, onEntry)
            }
        }
    }
}

@Composable
private fun DrawerGroup(content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.extraColors.card, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = 4.dp), content = content)
    }
}

@Composable
private fun DrawerRow(entry: DrawerEntry, onEntry: (DrawerEntry) -> Unit, dot: Boolean = false) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = { onEntry(entry) })
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(entry.icon, null, tint = MaterialTheme.colorScheme.onSurface, size = 24.dp)
        Spacer(Modifier.width(16.dp))
        Text(stringResource(entry.label), fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        if (dot) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.extraColors.brand))
        }
    }
}

@Composable
private fun CircleEntry(entry: DrawerEntry, onEntry: (DrawerEntry) -> Unit) {
    Column(
        Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = { onEntry(entry) })
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(52.dp).clip(CircleShape).background(MaterialTheme.extraColors.card),
            contentAlignment = Alignment.Center,
        ) {
            AppIcon(entry.icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 22.dp)
        }
        Spacer(Modifier.height(8.dp))
        Text(stringResource(entry.label), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
