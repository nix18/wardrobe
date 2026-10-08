package io.github.nix18.wardrobe.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.components.AppIcon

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
 * 左侧抽屉：顶部是应用标志与名称，下面按用途分组的入口（线性图标 + 文字），组间细线分隔；
 * 有后台任务时“后台任务”一行显示数量角标。
 */
@Composable
internal fun AppDrawer(taskCount: Int, onEntry: (DrawerEntry) -> Unit, modifier: Modifier = Modifier) {
    ModalDrawerSheet(
        modifier = modifier.width(300.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        DrawerContent(taskCount, onEntry)
    }
}

/** 入口分组：导入与任务、分类管理、试穿与服务、工具 */
private val DrawerGroups = listOf(
    listOf(DrawerEntry.IMPORT, DrawerEntry.TASKS),
    listOf(DrawerEntry.CATEGORIES, DrawerEntry.STYLES, DrawerEntry.LOCATIONS),
    listOf(DrawerEntry.MODELS, DrawerEntry.AI, DrawerEntry.SYNC),
    listOf(DrawerEntry.DEDUPE, DrawerEntry.SETTINGS, DrawerEntry.ABOUT),
)

@Composable
internal fun DrawerContent(taskCount: Int, onEntry: (DrawerEntry) -> Unit) {
    Column(
        Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = null,
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        DrawerGroups.forEachIndexed { index, group ->
            if (index > 0) {
                HorizontalDivider(
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }
            group.forEach { entry ->
                DrawerRow(entry, onEntry, count = if (entry == DrawerEntry.TASKS) taskCount else 0)
            }
        }
    }
}

@Composable
private fun DrawerRow(entry: DrawerEntry, onEntry: (DrawerEntry) -> Unit, count: Int = 0) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = { onEntry(entry) })
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(entry.icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 22.dp)
        Spacer(Modifier.width(16.dp))
        Text(
            stringResource(entry.label),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (count > 0) CountBadge(count)
    }
}
