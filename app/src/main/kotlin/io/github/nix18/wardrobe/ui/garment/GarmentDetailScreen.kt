package io.github.nix18.wardrobe.ui.garment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.data.db.aspectOf
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.ConfirmDialog
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.ImageLabel
import io.github.nix18.wardrobe.ui.components.InfoRow
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import io.github.nix18.wardrobe.ui.components.feedAspectRatio
import io.github.nix18.wardrobe.ui.theme.extraColors
import java.text.DateFormat
import java.util.Date

/**
 * 衣物详情（参考同类应用笔记详情）：顶部图片轮播，下方标题、描述与 #标签，底部操作栏放编辑、收藏与“试穿这件”。
 */
@Composable
fun GarmentDetailScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onTryOn: (String) -> Unit,
    viewModel: GarmentDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    val garment = state.garment

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            SubPageTopBar(
                title = "",
                onBack = onBack,
                actions = {
                    if (garment != null) {
                        Box {
                            IconButton(onClick = { menu = true }) {
                                AppIcon(R.drawable.ic_more_horiz, stringResource(R.string.detail_more))
                            }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.action_edit)) },
                                    leadingIcon = { AppIcon(R.drawable.ic_edit, null) },
                                    onClick = { menu = false; onEdit(garment.id) },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = { AppIcon(R.drawable.ic_delete, null, tint = MaterialTheme.colorScheme.error) },
                                    onClick = { menu = false; confirmDelete = true },
                                )
                            }
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (garment != null) {
                DetailBottomBar(
                    favorite = garment.favorite,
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
                icon = R.drawable.ic_checkroom,
                title = stringResource(R.string.detail_not_found),
                message = "",
                modifier = Modifier.padding(padding),
            )
            else -> GarmentDetailContent(
                garment = garment,
                taxonomy = state.taxonomy,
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
) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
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
            Text(garment.displayName, style = MaterialTheme.typography.titleLarge)

            if (garment.tags.description.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(garment.tags.description, fontSize = 15.sp, lineHeight = 24.sp)
            }

            // #话题：类别、风格与 AI 识别的各维度标签
            val topics = (
                taxonomy.names(garment.categoryIds) + taxonomy.names(garment.styleIds) +
                    TagDimension.entries.flatMap { garment.tags[it] }
                ).map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            if (topics.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    topics.joinToString(" ") { "#$it" },
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = MaterialTheme.extraColors.link,
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                listOfNotNull(
                    taxonomy.name(garment.locationId),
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

            HorizontalDivider(Modifier.padding(vertical = 14.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

            if (garment.brand.isNotBlank()) InfoRow(stringResource(R.string.edit_brand), garment.brand)
            if (garment.size.isNotBlank()) InfoRow(stringResource(R.string.edit_size), garment.size)
            garment.price?.let { InfoRow(stringResource(R.string.edit_price), "¥" + it.toBigDecimal().stripTrailingZeros().toPlainString()) }
            taxonomy.names(garment.categoryIds).takeIf { it.isNotEmpty() }?.let {
                InfoRow(stringResource(R.string.detail_category), it.joinToString("、"))
            }
            taxonomy.name(garment.locationId)?.let { InfoRow(stringResource(R.string.detail_location), it) }
            garment.analyzedBy?.let { model ->
                InfoRow(
                    stringResource(R.string.detail_analyzed_by),
                    model + (garment.analyzedAt?.let { " · " + DateFormat.getDateInstance().format(Date(it)) } ?: ""),
                )
            }
        }
    }
}

/** 底部操作栏：编辑信息（灰色胶囊）、收藏、试穿这件（品牌红按钮） */
@Composable
internal fun DetailBottomBar(
    favorite: Boolean,
    onEdit: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTryOn: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(role = Role.Button, onClick = onEdit)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIcon(R.drawable.ic_edit, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 18.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.detail_edit_info), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))
                Row(
                    Modifier
                        .heightIn(min = 44.dp)
                        .clip(CircleShape)
                        // 文字显示当前状态（已收藏），读屏的点击说明给出操作（取消收藏）
                        .clickable(
                            role = Role.Button,
                            onClickLabel = stringResource(if (favorite) R.string.card_unfavorite else R.string.card_favorite),
                            onClick = onToggleFavorite,
                        )
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIcon(
                        if (favorite) R.drawable.ic_favorite_fill else R.drawable.ic_favorite,
                        null,
                        tint = if (favorite) MaterialTheme.extraColors.brand else MaterialTheme.colorScheme.onSurface,
                        size = 22.dp,
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        stringResource(if (favorite) R.string.detail_favorited else R.string.detail_favorite),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Button(onClick = onTryOn) {
                    Text(stringResource(R.string.detail_try_on_this), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
