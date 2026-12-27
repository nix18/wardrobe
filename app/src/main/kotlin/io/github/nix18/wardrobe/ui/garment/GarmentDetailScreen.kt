package io.github.nix18.wardrobe.ui.garment

import io.github.nix18.wardrobe.ui.components.localizedNames
import io.github.nix18.wardrobe.ui.components.localizedName
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import io.github.nix18.wardrobe.ui.components.atelier.atelierFrame
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.data.db.aspectOf
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.ui.components.ActionSheet
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.ConfirmDialog
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.ImageLabel
import io.github.nix18.wardrobe.ui.components.InfoRow
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.SheetAction
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.components.TagPill
import io.github.nix18.wardrobe.ui.components.feedAspectRatio
import io.github.nix18.wardrobe.ui.theme.extraColors
import java.text.DateFormat
import java.util.Date

/**
 * 衣物详情：顶部图片轮播，下方名称、描述与标签，再往下是品牌、尺码等信息；
 * 底部操作栏放收藏、编辑与“试穿这件”。
 */
@Composable
fun GarmentDetailScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onTryOn: (String) -> Unit,
    onOpenBackup: () -> Unit = {},
    viewModel: GarmentDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val lifecycle = runCatching { lifecycleOwner.lifecycle }.getOrNull()
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.markNeedsImageAudit()
                Lifecycle.Event.ON_RESUME -> viewModel.refreshImageAuditIfNeeded()
                else -> Unit
            }
        }
        lifecycle?.addObserver(observer)
        onDispose {
            viewModel.markNeedsImageAudit()
            lifecycle?.removeObserver(observer)
        }
    }
    var confirmDelete by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    val garment = state.garment

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            SubPageTopBar(
                title = "",
                onBack = onBack,
                containerColor = MaterialTheme.colorScheme.surface,
                actions = {
                    if (garment != null) {
                        IconButton(onClick = { menu = true }) {
                            AppIcon(R.drawable.ic_more_horiz, stringResource(R.string.detail_more))
                        }
                        if (menu) {
                            ActionSheet(
                                onDismissRequest = { menu = false },
                                actions = listOf(
                                    SheetAction(stringResource(R.string.action_edit), { onEdit(garment.id) }),
                                    SheetAction(stringResource(R.string.action_delete), { confirmDelete = true }, destructive = true),
                                ),
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (garment != null) {
                DetailBottomBar(
                    favorite = garment.favorite,
                    tryOnLabel = if (viewModel.focusedPartId != null) stringResource(R.string.detail_try_on_this) else if (garment.tryOn.detected.size > 1) stringResource(R.string.detail_try_on_outfit) else null,
                    onEdit = { onEdit(garment.id) },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onTryOn = { onTryOn(garment.id) },
                )
            }
        },
    ) { padding ->
        when {
            state.loading -> LoadingBox(Modifier.padding(padding))
            garment == null -> EmptyState(
                icon = R.drawable.ic_hanger,
                title = stringResource(R.string.detail_not_found),
                message = "",
                modifier = Modifier.padding(padding),
            )
            else -> GarmentDetailContent(
                garment = garment,
                taxonomy = state.taxonomy,
                onEditParts = { onEdit(garment.id) },
                onOpenBackup = onOpenBackup,
                missingImageCount = state.missingImageCount,
                focusedPartId = viewModel.focusedPartId,
                modifier = Modifier.padding(padding),
            )
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.detail_delete_title),
            message = stringResource(R.string.detail_delete_message),
            confirmText = stringResource(R.string.action_delete),
            destructive = true,
            onConfirm = { viewModel.delete(onBack) },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
internal fun GarmentDetailContent(
    garment: Garment,
    taxonomy: TaxonomySnapshot,
    modifier: Modifier = Modifier,
    onEditParts: (() -> Unit)? = null,
    onOpenBackup: (() -> Unit)? = null,
    missingImageCount: Int = 0,
    focusedPartId: String? = null,
) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        val focus = garment.tryOn.identifiedParts.firstOrNull { it.id == focusedPartId }
        if (focus != null) GarmentPartsOverview(garment.copy(tryOn = garment.tryOn.copy(detected = listOf(focus))), onEditParts, taxonomy.catalog)
        val images = garment.images.sortedBy { it.sortOrder }
        if (images.isNotEmpty()) {
            val pager = rememberPagerState { images.size }
            // 轮播高度按第一张图的比例，限制在 3:4 到 4:3 之间
            val ratio = feedAspectRatio(images.first().let { aspectOf(it.width, it.height) })
            Box {
                HorizontalPager(
                    state = pager,
                    modifier = Modifier.fillMaxWidth().aspectRatio(ratio).background(MaterialTheme.colorScheme.surfaceVariant),
                ) { page ->
                    LocalImage(
                        relativePath = images[page].fileName,
                        contentDescription = garment.displayName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                if (images.size > 1) {
                    ImageLabel(
                        stringResource(R.string.detail_image_index, pager.currentPage + 1, images.size),
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                    )
                }
            }
            if (images.size > 1) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                ) {
                    repeat(images.size) { i ->
                        Box(
                            Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (i == pager.currentPage) MaterialTheme.extraColors.brand
                                    else MaterialTheme.colorScheme.outlineVariant,
                                ),
                        )
                    }
                }
            }
        }

        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp)) {
            if (missingImageCount > 0) {
                MissingOriginalImageBanner(
                    missingCount = missingImageCount,
                    onEdit = onEditParts,
                    onOpenBackup = onOpenBackup,
                )
                Spacer(Modifier.height(12.dp))
            }
            Text(garment.displayName, style = MaterialTheme.typography.titleLarge)

            Spacer(Modifier.height(16.dp))
            if (focus == null) GarmentPartsOverview(garment, onEditParts, taxonomy.catalog)

            if (garment.tags.description.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Text(if (garment.tryOn.detected.size > 1) stringResource(R.string.detail_outfit_summary) else stringResource(R.string.detail_garment_description), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Text(garment.tags.description, fontSize = 15.sp, lineHeight = 24.sp)
            }

            // 标签：类别、风格与 AI 识别的各维度标签
            val tags = (
                taxonomy.localizedNames(taxonomy.directCategoryIds(garment)) + taxonomy.localizedNames(garment.styleIds) +
                    TagDimension.entries.flatMap { garment.tags[it] }
                ).map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            if (tags.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    tags.forEach { TagPill(it, selected = false, onClick = null) }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                listOfNotNull(
                    taxonomy.localizedName(garment.locationId),
                    stringResource(R.string.detail_added, DateFormat.getDateInstance().format(Date(garment.createdAt))),
                    stringResource(R.string.detail_ai_tagged).takeIf { garment.analyzedBy != null },
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (garment.aiStatus == AnalysisStatus.FAILED && !garment.aiError.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                NoticeCard(text = stringResource(R.string.detail_ai_failed, garment.aiError!!), isError = true, icon = R.drawable.ic_error)
            }

            if (garment.notes.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Text(stringResource(R.string.detail_notes), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text(garment.notes, fontSize = 15.sp, lineHeight = 24.sp)
            }

            val hasHangtagInfo = garment.brand.isNotBlank() || garment.size.isNotBlank() ||
                garment.price != null || taxonomy.localizedName(garment.locationId) != null || garment.analyzedBy != null
            if (hasHangtagInfo) {
                Spacer(Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .atelierFrame(
                            color = MaterialTheme.extraColors.starAmber.copy(alpha = 0.36f),
                            inset = 4.5.dp,
                            cornerRadius = 14.dp,
                        ),
                ) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // 复古服装吊牌穿绳小铜孔
                            Box(
                                Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.8.dp, MaterialTheme.extraColors.starAmber, CircleShape),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                stringResource(R.string.v2_hangtag_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.extraColors.brand,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        if (garment.brand.isNotBlank()) InfoRow(stringResource(R.string.edit_brand), garment.brand)
                        if (garment.size.isNotBlank()) InfoRow(stringResource(R.string.edit_size), garment.size)
                        garment.price?.let { InfoRow(stringResource(R.string.edit_price), "¥" + it.toBigDecimal().stripTrailingZeros().toPlainString()) }
                        taxonomy.localizedName(garment.locationId)?.let { InfoRow(stringResource(R.string.detail_location), it) }
                        garment.analyzedBy?.let { model ->
                            InfoRow(
                                stringResource(R.string.detail_analyzed_by),
                                model + (garment.analyzedAt?.let { " · " + DateFormat.getDateInstance().format(Date(it)) } ?: ""),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 检测到本衣物原图文件在本地缺失时的温馨修复提示与快捷入口 */
@Composable
private fun MissingOriginalImageBanner(
    missingCount: Int,
    onEdit: (() -> Unit)?,
    onOpenBackup: (() -> Unit)?,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppIcon(
                    id = R.drawable.ic_warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    size = 18.dp,
                )
                Text(
                    text = stringResource(R.string.v2_detail_missing_image_banner, missingCount),
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.weight(1f),
                )
            }
            if (onEdit != null || onOpenBackup != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (onEdit != null) {
                        OutlinedButton(
                            onClick = onEdit,
                            shape = CircleShape,
                            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 38.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.v2_detail_missing_readd),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (onOpenBackup != null) {
                        OutlinedButton(
                            onClick = onOpenBackup,
                            shape = CircleShape,
                            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 38.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.v2_detail_missing_restore),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 底部操作栏：收藏（图标开关）、编辑（描边按钮）与“试穿这件”（主按钮） */
@Composable
internal fun DetailBottomBar(
    favorite: Boolean,
    onEdit: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTryOn: () -> Unit,
    tryOnLabel: String? = null,
) {
    val extra = MaterialTheme.extraColors
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(start = 10.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconToggleButton(checked = favorite, onCheckedChange = { onToggleFavorite() }) {
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                if (favorite) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        AppIcon(
                            if (favorite) R.drawable.ic_favorite_fill else R.drawable.ic_favorite,
                            stringResource(R.string.detail_favorite),
                            tint = if (favorite) extra.brand else MaterialTheme.colorScheme.onSurfaceVariant,
                            size = 20.dp,
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                OutlinedButton(
                    onClick = onEdit,
                    shape = CircleShape,
                    border = BorderStroke(0.95.dp, extra.brand.copy(alpha = 0.42f)),
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                ) {
                    AppIcon(R.drawable.ic_edit, null, size = 17.dp, tint = extra.brand)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.detail_edit_info), color = extra.brand, maxLines = 1)
                }
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = onTryOn,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = extra.brand),
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                ) {
                    AppIcon(R.drawable.ic_camellia_blossom, null, size = 17.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(tryOnLabel ?: stringResource(R.string.detail_try_on_this), fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }
    }
}
