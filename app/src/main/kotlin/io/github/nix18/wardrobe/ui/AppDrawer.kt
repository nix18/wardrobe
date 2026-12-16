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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.atelier.AtelierBackdrop
import io.github.nix18.wardrobe.ui.components.atelier.RongrongCatAvatar
import io.github.nix18.wardrobe.ui.components.atelier.RongrongMood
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

@Composable
internal fun AppDrawer(
    taskCount: Int,
    onEntry: (DrawerEntry) -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
) {
    ModalDrawerSheet(
        modifier = modifier.width(304.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        if (visible) {
            DrawerContent(taskCount, onEntry)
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
internal fun DrawerContent(taskCount: Int, onEntry: (DrawerEntry) -> Unit) {
    Column(
        Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding(),
    ) {
        // 水彩衣帽间目录头图 + 工坊猫咪「绒绒」迎接
        AtelierBackdrop(Modifier.fillMaxWidth()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 22.dp),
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
                    size = 44.dp,
                )
            }
        }

        Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            DrawerGroups.forEachIndexed { index, group ->
                if (index > 0) {
                    HorizontalDivider(
                        Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
                group.forEach { entry ->
                    DrawerRow(entry, onEntry, count = if (entry == DrawerEntry.TASKS) taskCount else 0)
                }
            }

            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(R.string.v2_drawer_footer),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                )
            }
        }
    }
}

@Composable
private fun DrawerRow(entry: DrawerEntry, onEntry: (DrawerEntry) -> Unit, count: Int = 0) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = { onEntry(entry) })
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(entry.icon, null, tint = MaterialTheme.extraColors.brand.copy(alpha = 0.85f), size = 21.dp)
        Spacer(Modifier.width(15.dp))
        Text(
            stringResource(entry.label),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (count > 0) CountBadge(count)
    }
}
