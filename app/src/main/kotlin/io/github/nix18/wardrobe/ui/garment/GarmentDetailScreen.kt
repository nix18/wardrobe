package io.github.nix18.wardrobe.ui.garment

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.AnalysisStatus
import io.github.nix18.wardrobe.core.model.Garment
import io.github.nix18.wardrobe.core.model.TagDimension
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.ConfirmDialog
import io.github.nix18.wardrobe.ui.components.EmptyState
import io.github.nix18.wardrobe.ui.components.InfoRow
import io.github.nix18.wardrobe.ui.components.LoadingBox
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.NoticeCard
import io.github.nix18.wardrobe.ui.components.SubPageTopBar
import java.text.DateFormat
import java.util.Date

@Composable
fun GarmentDetailScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onTryOn: (String) -> Unit,
    viewModel: GarmentDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    val garment = state.garment

    Scaffold(
        topBar = {
            SubPageTopBar(
                title = garment?.displayName ?: "",
                onBack = onBack,
                actions = {
                    if (garment != null) {
                        IconButton(onClick = viewModel::toggleFavorite) {
                            AppIcon(
                                if (garment.favorite) R.drawable.ic_favorite_fill else R.drawable.ic_favorite,
                                stringResource(R.string.detail_favorite),
                                tint = if (garment.favorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onEdit(garment.id) }) {
                            AppIcon(R.drawable.ic_edit, stringResource(R.string.action_edit))
                        }
                        IconButton(onClick = { confirmDelete = true }) {
                            AppIcon(R.drawable.ic_delete, stringResource(R.string.action_delete))
                        }
                    }
                },
            )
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
                onTryOn = { onTryOn(garment.id) },
                onEdit = { onEdit(garment.id) },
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GarmentDetailContent(
    garment: Garment,
    taxonomy: TaxonomySnapshot,
    onTryOn: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // 图片轮播
        if (garment.images.isNotEmpty()) {
            val pager = rememberPagerState { garment.images.size }
            Box {
                HorizontalPager(state = pager, modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f)) { page ->
                    LocalImage(
                        relativePath = garment.images[page].fileName,
                        contentDescription = garment.displayName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                if (garment.images.size > 1) {
                    Row(
                        Modifier.align(Alignment.BottomCenter).padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        repeat(garment.images.size) { i ->
                            Box(
                                Modifier
                                    .size(if (i == pager.currentPage) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (i == pager.currentPage) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                            )
                        }
                    }
                }
            }
        }

        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(garment.displayName, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                taxonomy.names(garment.categoryIds).forEach { AssistChip(onClick = {}, label = { Text(it) }, leadingIcon = { AppIcon(R.drawable.ic_category, null, size = 16.dp) }) }
                taxonomy.names(garment.styleIds).forEach { AssistChip(onClick = {}, label = { Text(it) }, leadingIcon = { AppIcon(R.drawable.ic_palette, null, size = 16.dp) }) }
                taxonomy.name(garment.locationId)?.let { AssistChip(onClick = {}, label = { Text(it) }, leadingIcon = { AppIcon(R.drawable.ic_location_on, null, size = 16.dp) }) }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onTryOn) {
                    AppIcon(R.drawable.ic_accessibility_new, null, size = 18.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.detail_try_on))
                }
                FilledTonalButton(onClick = onEdit) {
                    AppIcon(R.drawable.ic_edit, null, size = 18.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_edit))
                }
            }

            if (garment.aiStatus == AnalysisStatus.FAILED && !garment.aiError.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                NoticeCard(text = stringResource(R.string.detail_ai_failed, garment.aiError!!), isError = true, icon = R.drawable.ic_error)
            }

            if (garment.tags.description.isNotBlank()) {
                DetailSection(stringResource(R.string.detail_description)) {
                    Text(garment.tags.description, style = MaterialTheme.typography.bodyMedium)
                }
            }

            val dimensions = TagDimension.entries.filter { garment.tags[it].isNotEmpty() }
            if (dimensions.isNotEmpty()) {
                DetailSection(stringResource(R.string.detail_tags)) {
                    dimensions.forEach { dimension ->
                        Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                dimension.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(56.dp),
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                garment.tags[dimension].forEach { SuggestionChip(onClick = {}, label = { Text(it) }) }
                            }
                        }
                    }
                }
            }

            if (garment.notes.isNotBlank()) {
                DetailSection(stringResource(R.string.detail_notes)) {
                    Text(garment.notes, style = MaterialTheme.typography.bodyMedium)
                }
            }

            DetailSection(stringResource(R.string.detail_info)) {
                if (garment.brand.isNotBlank()) InfoRow(stringResource(R.string.edit_brand), garment.brand)
                if (garment.size.isNotBlank()) InfoRow(stringResource(R.string.edit_size), garment.size)
                garment.price?.let { InfoRow(stringResource(R.string.edit_price), "¥" + it.toBigDecimal().stripTrailingZeros().toPlainString()) }
                InfoRow(stringResource(R.string.detail_created), DateFormat.getDateInstance().format(Date(garment.createdAt)))
                garment.analyzedBy?.let { model ->
                    InfoRow(
                        stringResource(R.string.detail_analyzed_by),
                        model + (garment.analyzedAt?.let { " · " + DateFormat.getDateInstance().format(Date(it)) } ?: ""),
                    )
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun DetailSection(title: String, content: @Composable () -> Unit) {
    Spacer(Modifier.height(20.dp))
    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(8.dp))
    content()
}
