package io.github.nix18.wardrobe.ui.settings

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.nix18.wardrobe.BuildConfig
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.data.settings.UpdateCheckInterval
import io.github.nix18.wardrobe.data.update.AppUpdateManager
import io.github.nix18.wardrobe.data.update.AppVersionComparator
import io.github.nix18.wardrobe.data.update.ReleaseUpdateInfo
import io.github.nix18.wardrobe.data.update.UpdateErrorReason
import io.github.nix18.wardrobe.data.update.UpdateState
import io.github.nix18.wardrobe.ui.components.AppBottomSheet
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.atelier.RongrongCatAvatar
import io.github.nix18.wardrobe.ui.components.atelier.RongrongMood
import io.github.nix18.wardrobe.ui.components.atelier.TactilePreset
import io.github.nix18.wardrobe.ui.components.atelier.atelierFrame
import io.github.nix18.wardrobe.ui.components.atelier.tactileClickable
import io.github.nix18.wardrobe.ui.components.atelier.tactileSelectable
import io.github.nix18.wardrobe.ui.theme.extraColors
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun UpdateErrorReason.localizedMessage(): String = when (this) {
    UpdateErrorReason.NETWORK -> stringResource(R.string.v2_update_error_network)
    UpdateErrorReason.DOWNLOAD -> stringResource(R.string.v2_update_error_download)
    UpdateErrorReason.CHECKSUM -> stringResource(R.string.v2_update_error_checksum)
    UpdateErrorReason.UNTRUSTED_URL -> stringResource(R.string.v2_update_error_untrusted_url)
}

@Composable
fun UpdateCheckInterval.shortLabel(): String = when (this) {
    UpdateCheckInterval.OFF -> stringResource(R.string.v2_update_interval_off_short)
    UpdateCheckInterval.HOURS_12 -> stringResource(R.string.v2_update_interval_12h_short)
    UpdateCheckInterval.HOURS_24 -> stringResource(R.string.v2_update_interval_24h_short)
    UpdateCheckInterval.DAYS_3 -> stringResource(R.string.v2_update_interval_3d_short)
    UpdateCheckInterval.DAYS_7 -> stringResource(R.string.v2_update_interval_7d_short)
}

@Composable
fun UpdateCheckInterval.descriptiveLabel(): String = when (this) {
    UpdateCheckInterval.OFF -> stringResource(R.string.v2_update_interval_off_desc)
    UpdateCheckInterval.HOURS_12 -> stringResource(R.string.v2_update_interval_12h_desc)
    UpdateCheckInterval.HOURS_24 -> stringResource(R.string.v2_update_interval_24h_desc)
    UpdateCheckInterval.DAYS_3 -> stringResource(R.string.v2_update_interval_3d_desc)
    UpdateCheckInterval.DAYS_7 -> stringResource(R.string.v2_update_interval_7d_desc)
}

/**
 * 山茶花画册风自动更新设置卡片：
 * - 展示当前版本、检查状态与可选新版本提醒；
 * - 内置 5 档柔和圆角胶囊频率切换（关闭 / 12h / 24h / 3d / 7d），带山茶玫瑰渐变选中反馈与触感微弹；
 * - 支持一键手动检查更新或直达新版本下载安装弹层。
 */
@Composable
fun AutoUpdateCard(
    interval: UpdateCheckInterval,
    lastCheckAt: Long,
    updateState: UpdateState,
    availableUpdate: ReleaseUpdateInfo?,
    onSelectInterval: (UpdateCheckInterval) -> Unit,
    onCheckNow: () -> Unit,
    onOpenUpdateSheet: () -> Unit,
    modifier: Modifier = Modifier,
    currentVersion: String = BuildConfig.RELEASE_VERSION,
    horizontalPadding: Boolean = true,
) {
    val extra = MaterialTheme.extraColors
    val activeLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val hasNew = availableUpdate != null || updateState is UpdateState.ReadyToInstall
    val checking = updateState is UpdateState.Checking

    val statusText = when (updateState) {
        is UpdateState.Checking -> stringResource(R.string.v2_update_status_checking)
        is UpdateState.ReadyToInstall -> stringResource(R.string.v2_update_status_ready, updateState.info.version)
        is UpdateState.Downloading -> stringResource(R.string.v2_update_status_downloading, updateState.info.version)
        is UpdateState.Verifying -> stringResource(R.string.v2_update_status_verifying)
        is UpdateState.Available -> stringResource(R.string.v2_update_status_available, updateState.info.version)
        is UpdateState.UpToDate -> stringResource(R.string.v2_update_status_up_to_date)
        is UpdateState.Error -> updateState.reason.localizedMessage()
        UpdateState.Idle -> when {
            availableUpdate != null -> stringResource(R.string.v2_update_status_available, availableUpdate.version)
            lastCheckAt > 0L -> stringResource(
                R.string.v2_update_last_checked,
                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, activeLocale).format(Date(lastCheckAt)),
            )
            interval == UpdateCheckInterval.OFF -> stringResource(R.string.v2_update_status_off_hint)
            else -> stringResource(R.string.v2_update_status_auto_hint)
        }
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = extra.card,
        border = BorderStroke(
            width = if (hasNew) 1.dp else 0.8.dp,
            color = if (hasNew) extra.brand.copy(alpha = 0.42f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (horizontalPadding) Modifier.padding(horizontal = 12.dp) else Modifier)
            .atelierFrame(
                color = if (hasNew) extra.brand.copy(alpha = 0.30f) else extra.starAmber.copy(alpha = 0.28f),
                inset = 4.5.dp,
                cornerRadius = 17.dp,
            ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 顶部：图标 + 标题/状态 + 当前版本小签
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasNew) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(
                        id = if (hasNew) R.drawable.ic_sparkle else R.drawable.ic_refresh,
                        contentDescription = null,
                        tint = if (hasNew) extra.brand else MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 20.dp,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.v2_update_card_title),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (hasNew) {
                            Surface(
                                shape = CircleShape,
                                color = extra.brand,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ) {
                                Text(
                                    text = stringResource(R.string.v2_update_new_badge),
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (updateState is UpdateState.Error) MaterialTheme.colorScheme.error
                        else if (hasNew) extra.brand
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                ) {
                    Text(
                        text = "v${AppVersionComparator.normalize(currentVersion)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            // 中段：自动检查频率 5 档胶囊选择器（关闭 / 12h / 24h / 3d / 7d）
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIcon(
                        R.drawable.ic_camellia_blossom,
                        null,
                        tint = extra.brand.copy(alpha = 0.72f),
                        size = 13.dp,
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.v2_update_frequency_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = interval.descriptiveLabel(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (interval == UpdateCheckInterval.OFF) MaterialTheme.colorScheme.onSurfaceVariant else extra.brand,
                        maxLines = 1,
                    )
                }
                UpdateFrequencySelector(
                    selected = interval,
                    onSelect = onSelectInterval,
                )
            }

            // 底部：主操作按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (hasNew || updateState is UpdateState.Downloading || updateState is UpdateState.Verifying) {
                    val primaryText = when (updateState) {
                        is UpdateState.ReadyToInstall -> stringResource(R.string.v2_update_action_install_now)
                        is UpdateState.Downloading, is UpdateState.Verifying -> stringResource(R.string.v2_update_action_view_progress)
                        else -> stringResource(R.string.v2_update_action_view_new, availableUpdate?.version.orEmpty())
                    }
                    Button(
                        onClick = onOpenUpdateSheet,
                        enabled = !checking,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = extra.brand),
                        modifier = Modifier.weight(1f).heightIn(min = 42.dp),
                    ) {
                        AppIcon(R.drawable.ic_download, null, size = 16.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(primaryText, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    if (updateState !is UpdateState.Downloading && updateState !is UpdateState.Verifying) {
                        OutlinedButton(
                            onClick = onCheckNow,
                            enabled = !checking,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.heightIn(min = 42.dp),
                        ) {
                            if (checking) {
                                CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                            } else {
                                AppIcon(R.drawable.ic_refresh, stringResource(R.string.v2_update_action_check_now), size = 16.dp)
                            }
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onCheckNow,
                        enabled = !checking,
                        shape = CircleShape,
                        border = BorderStroke(0.95.dp, extra.brand.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp),
                    ) {
                        if (checking) {
                            CircularProgressIndicator(Modifier.size(15.dp), strokeWidth = 2.dp, color = extra.brand)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.v2_update_status_checking), color = extra.brand)
                        } else {
                            AppIcon(R.drawable.ic_refresh, null, tint = extra.brand, size = 16.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.v2_update_action_check_now), color = extra.brand, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

/** 5 档平滑胶囊频率切换条（关闭 / 12h / 24h / 3d / 7d）。 */
@Composable
fun UpdateFrequencySelector(
    selected: UpdateCheckInterval,
    onSelect: (UpdateCheckInterval) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f),
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UpdateCheckInterval.entries.forEach { option ->
                val isSelected = option == selected
                val bg by animateColorAsState(
                    targetValue = if (isSelected) extra.brand else extra.card.copy(alpha = 0f),
                    animationSpec = tween(200),
                    label = "update-freq-bg",
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(200),
                    label = "update-freq-fg",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 36.dp)
                        .tactileSelectable(
                            selected = isSelected,
                            preset = TactilePreset.PetalPill,
                            role = Role.RadioButton,
                            clipShape = RoundedCornerShape(12.dp),
                            onClick = { onSelect(option) },
                        )
                        .background(bg, RoundedCornerShape(12.dp))
                        .padding(horizontal = 4.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option.shortLabel(),
                        fontSize = 12.5.sp,
                        lineHeight = 16.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** 在“我的”设置页点击“自动更新”时弹出的精致设置抽屉。 */
@Composable
fun AutoUpdateSettingsSheet(
    interval: UpdateCheckInterval,
    lastCheckAt: Long,
    updateState: UpdateState,
    availableUpdate: ReleaseUpdateInfo?,
    onSelectInterval: (UpdateCheckInterval) -> Unit,
    onCheckNow: () -> Unit,
    onOpenUpdateSheet: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.v2_update_card_title),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AutoUpdateCard(
                interval = interval,
                lastCheckAt = lastCheckAt,
                updateState = updateState,
                availableUpdate = availableUpdate,
                onSelectInterval = onSelectInterval,
                onCheckNow = onCheckNow,
                onOpenUpdateSheet = {
                    onDismiss()
                    onOpenUpdateSheet()
                },
                horizontalPadding = false,
            )
            Text(
                text = stringResource(R.string.v2_update_privacy_footnote),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

/** 发现新版本 / 下载 / 校验 / 安装引导底部弹层。 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppUpdateBottomSheet(
    state: UpdateState,
    availableUpdate: ReleaseUpdateInfo?,
    onStartDownload: (ReleaseUpdateInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onSkipVersion: (String) -> Unit,
    onDismiss: () -> Unit,
    onVerifyReadyApk: suspend (ReleaseUpdateInfo, java.io.File) -> Boolean = { _, file -> file.isFile },
    currentVersion: String = BuildConfig.RELEASE_VERSION,
) {
    val info = when (state) {
        is UpdateState.Available -> state.info
        is UpdateState.Downloading -> state.info
        is UpdateState.Verifying -> state.info
        is UpdateState.ReadyToInstall -> state.info
        is UpdateState.Error -> state.info ?: availableUpdate
        else -> availableUpdate
    } ?: return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    var canInstall by remember(context) { mutableStateOf(AppUpdateManager.canInstallPackages(context)) }
    var launchingInstall by remember(info.version) { mutableStateOf(false) }
    DisposableEffect(lifecycleOwner, context) {
        val lifecycle = runCatching { lifecycleOwner.lifecycle }.getOrNull()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canInstall = AppUpdateManager.canInstallPackages(context)
            }
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }

    val openBrowserFailedText = stringResource(R.string.v2_update_open_browser_failed)
    val downloadErrorText = stringResource(R.string.v2_update_error_download)
    val installLaunchFailedText = stringResource(R.string.v2_update_install_launch_failed)

    val openBrowserFallback: () -> Unit = {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.releasePageUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, openBrowserFailedText, Toast.LENGTH_SHORT).show()
        }
    }

    val title = when (state) {
        is UpdateState.ReadyToInstall -> stringResource(R.string.v2_update_sheet_title_ready)
        is UpdateState.Downloading, is UpdateState.Verifying -> stringResource(R.string.v2_update_sheet_title_downloading)
        else -> stringResource(R.string.v2_update_sheet_title_new)
    }

    AppBottomSheet(onDismissRequest = onDismiss, title = title) {
        AppUpdateSheetBody(
            info = info,
            state = state,
            currentVersion = currentVersion,
            canInstallPackages = canInstall,
            installBusy = launchingInstall,
            onStartDownload = { onStartDownload(info) },
            onCancelDownload = onCancelDownload,
            onRequestInstallPermission = {
                runCatching {
                    context.startActivity(AppUpdateManager.buildUnknownSourcesIntent(context))
                }.onFailure {
                    openBrowserFallback()
                }
            },
            onLaunchInstall = { apkFile ->
                if (launchingInstall) return@AppUpdateSheetBody
                launchingInstall = true
                scope.launch {
                    try {
                        if (!onVerifyReadyApk(info, apkFile)) {
                            Toast.makeText(context, downloadErrorText, Toast.LENGTH_SHORT).show()
                            return@launch
                        }
                        runCatching {
                            context.startActivity(AppUpdateManager.buildInstallIntent(context, apkFile))
                        }.onFailure {
                            Toast.makeText(context, installLaunchFailedText, Toast.LENGTH_SHORT).show()
                            openBrowserFallback()
                        }
                    } finally {
                        launchingInstall = false
                    }
                }
            },
            onSkipVersion = { onSkipVersion(info.version) },
            onLater = onDismiss,
            onOpenBrowser = openBrowserFallback,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AppUpdateSheetBody(
    info: ReleaseUpdateInfo,
    state: UpdateState,
    currentVersion: String,
    canInstallPackages: Boolean,
    installBusy: Boolean = false,
    onStartDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onRequestInstallPermission: () -> Unit,
    onLaunchInstall: (java.io.File) -> Unit,
    onSkipVersion: () -> Unit,
    onLater: () -> Unit,
    onOpenBrowser: () -> Unit,
) {
    val extra = MaterialTheme.extraColors
    val activeLanguageTag = (LocalConfiguration.current.locales[0] ?: Locale.getDefault()).toLanguageTag()
    val highlights = remember(info, activeLanguageTag) {
        extractReadableReleaseHighlights(info, activeLanguageTag)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, bottom = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 庆祝小猫头像 + 版本丝带
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(extra.watercolorBlush.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center,
        ) {
            RongrongCatAvatar(
                mood = RongrongMood.HEART,
                waving = state is UpdateState.Available || state is UpdateState.ReadyToInstall,
                size = 56.dp,
            )
        }

        Surface(
            shape = CircleShape,
            color = extra.starAmberSoft.copy(alpha = 0.72f),
            border = BorderStroke(0.85.dp, extra.starAmber.copy(alpha = 0.45f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "v${AppVersionComparator.normalize(currentVersion)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "→",
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.brand,
                )
                Text(
                    text = "v${info.version}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = extra.brand,
                )
            }
        }

        // 元信息胶囊（包体大小 / 发布日期 / SHA-256 校验保护）
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (info.sizeBytes > 0L) {
                MetaPill(text = formatMegabytes(info.sizeBytes))
            }
            if (info.date.isNotBlank()) {
                MetaPill(text = info.date)
            }
            if (info.sha256 != null) {
                MetaPill(text = stringResource(R.string.v2_update_sha256_badge), accent = true)
            }
        }

        // 更新亮点卡片
        if (highlights.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .atelierFrame(
                        color = extra.starAmber.copy(alpha = 0.28f),
                        inset = 4.dp,
                        cornerRadius = 13.dp,
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    highlights.forEach { line ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "✦",
                                fontSize = 11.sp,
                                color = extra.brand,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // 状态区与操作按钮
        when (state) {
            is UpdateState.Downloading -> {
                val fraction = state.fraction ?: 0f
                val animatedFraction by animateFloatAsState(
                    targetValue = fraction.coerceIn(0.02f, 1f),
                    animationSpec = tween(160),
                    label = "update-progress",
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedFraction)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(extra.brand, extra.starAmber),
                                    ),
                                ),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (state.totalBytes > 0L) {
                                "${formatMegabytes(state.downloadedBytes)} / ${formatMegabytes(state.totalBytes)}"
                            } else {
                                formatMegabytes(state.downloadedBytes)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (state.fraction != null) {
                            Text(
                                text = "${(fraction * 100f).toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = extra.brand,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onCancelDownload,
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
                    ) {
                        Text(stringResource(R.string.v2_update_action_cancel_download))
                    }
                }
            }

            is UpdateState.Checking -> {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = extra.brand)
                    Text(
                        text = stringResource(R.string.v2_update_status_checking),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            is UpdateState.Verifying -> {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = extra.brand)
                    Text(
                        text = stringResource(R.string.v2_update_status_verifying),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            is UpdateState.ReadyToInstall -> {
                if (!canInstallPackages) {
                    NoticeCard(
                        text = stringResource(R.string.v2_update_install_permission_hint),
                        icon = R.drawable.ic_info,
                    )
                    Button(
                        onClick = onRequestInstallPermission,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = extra.brand),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp),
                    ) {
                        Text(stringResource(R.string.v2_update_action_grant_install), fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Button(
                        onClick = { onLaunchInstall(state.apkFile) },
                        enabled = !installBusy,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = extra.brand),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp),
                    ) {
                        AppIcon(R.drawable.ic_check, null, size = 18.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.v2_update_action_install_now), fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(onClick = onLater) {
                    Text(stringResource(R.string.v2_update_action_later), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            is UpdateState.Error -> if (state.isDownloadError) {
                NoticeCard(
                    text = state.reason.localizedMessage(),
                    isError = true,
                    icon = R.drawable.ic_warning,
                )
                Button(
                    onClick = onStartDownload,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = extra.brand),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
                ) {
                    Text(stringResource(R.string.action_retry), fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenBrowser,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp),
                ) {
                    AppIcon(R.drawable.ic_open_external, null, size = 16.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.v2_update_action_browser), maxLines = 2, textAlign = TextAlign.Center)
                }
            } else {
                NoticeCard(
                    text = state.reason.localizedMessage(),
                    isError = true,
                    icon = R.drawable.ic_warning,
                )
                UpdateAvailableActions(
                    onStartDownload = onStartDownload,
                    onSkipVersion = onSkipVersion,
                    onLater = onLater,
                    onOpenBrowser = onOpenBrowser,
                )
            }

            else -> {
                UpdateAvailableActions(
                    onStartDownload = onStartDownload,
                    onSkipVersion = onSkipVersion,
                    onLater = onLater,
                    onOpenBrowser = onOpenBrowser,
                )
            }
        }
    }
}

@Composable
private fun UpdateAvailableActions(
    onStartDownload: () -> Unit,
    onSkipVersion: () -> Unit,
    onLater: () -> Unit,
    onOpenBrowser: () -> Unit,
) {
    val extra = MaterialTheme.extraColors
    Button(
        onClick = onStartDownload,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = extra.brand),
        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp),
    ) {
        AppIcon(R.drawable.ic_download, null, size = 18.dp)
        Spacer(Modifier.width(6.dp))
        Text(stringResource(R.string.v2_update_action_download_now), fontWeight = FontWeight.SemiBold)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onSkipVersion,
            shape = CircleShape,
            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier.weight(1.35f).heightIn(min = 42.dp),
        ) {
            Text(
                stringResource(R.string.v2_update_action_skip_version),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        OutlinedButton(
            onClick = onLater,
            shape = CircleShape,
            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier.weight(1f).heightIn(min = 42.dp),
        ) {
            Text(
                stringResource(R.string.v2_update_action_later),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    Row(
        modifier = Modifier
            .tactileClickable(
                preset = TactilePreset.PetalPill,
                clipShape = CircleShape,
                onClick = onOpenBrowser,
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        AppIcon(R.drawable.ic_open_external, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 14.dp)
        Text(
            text = stringResource(R.string.v2_update_action_browser),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MetaPill(text: String, accent: Boolean = false) {
    Surface(
        shape = CircleShape,
        color = if (accent) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (accent) MaterialTheme.colorScheme.onTertiaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
    }
}

internal fun formatMegabytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    return if (mb >= 100.0) {
        String.format(Locale.US, "%.0f MB", mb)
    } else {
        String.format(Locale.US, "%.1f MB", mb)
    }
}

internal fun extractReadableReleaseHighlights(
    info: ReleaseUpdateInfo,
    languageTag: String = Locale.getDefault().toLanguageTag(),
): List<String> {
    val localizedNotes = info.notesFor(languageTag)
    val localizedSummary = info.summaryFor(languageTag)
    val raw = localizedNotes.ifBlank { localizedSummary }
    if (raw.isBlank()) return emptyList()
    val lines = raw.lineSequence()
        .map { it.trim() }
        .filter { line ->
            line.isNotEmpty() &&
                !line.startsWith("#") &&
                !line.startsWith("```") &&
                !line.startsWith("SHA", ignoreCase = true) &&
                !line.startsWith("http://", ignoreCase = true) &&
                !line.startsWith("https://", ignoreCase = true)
        }
        .map { line ->
            line.removePrefix("- ")
                .removePrefix("* ")
                .removePrefix("• ")
                .replace("**", "")
                .replace("__", "")
                .replace("`", "")
                .trim()
        }
        .filter { it.isNotEmpty() }
        .distinct()
        .take(8)
        .toList()
    return lines.ifEmpty { listOfNotNull(localizedSummary.takeIf { it.isNotBlank() }) }
}
