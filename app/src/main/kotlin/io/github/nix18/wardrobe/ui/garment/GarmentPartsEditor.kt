package io.github.nix18.wardrobe.ui.garment

import io.github.nix18.wardrobe.ui.components.localizedName
import io.github.nix18.wardrobe.ui.components.localizedLabel
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.*
import io.github.nix18.wardrobe.ui.components.*
import io.github.nix18.wardrobe.ui.theme.extraColors

data class PartImageSource(val id: String, val path: String, val aspect: Float, val label: String)

@Composable
internal fun GarmentPartsEditor(
    parts: List<TryOnPart>, sources: List<PartImageSource>,
    onSave: (TryOnPart) -> Unit, onRemove: (String) -> Unit, onMove: (String, Int) -> Unit,
    catalog: CategoryCatalog = CategoryCatalog(DefaultTaxonomy.all(0)),
) {
    var editing by remember { mutableStateOf<TryOnPart?>(null) }
    FormCard(title = stringResource(R.string.parts_in_photo)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.parts_review_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (parts.isEmpty()) Text(stringResource(R.string.parts_empty), style = MaterialTheme.typography.bodyMedium)
            val shown = parts.sortedBy { it.type.slot.ordinal }
            shown.forEachIndexed { index, part ->
                if (index == 0 || shown[index - 1].type.slot != part.type.slot) {
                    Text(stringResource(R.string.parts_count_in_slot, part.type.slot.localizedLabel(), shown.count { it.type.slot == part.type.slot }), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val source = sources.firstOrNull { it.id == part.imageId } ?: sources.firstOrNull().takeIf { part.imageId == null }
                val peers = parts.filter { it.type.slot == part.type.slot }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GarmentPartImage(source?.path, part.bbox, part.name,
                        Modifier.size(60.dp, 76.dp).clip(MaterialTheme.shapes.small).clickable { editing = part })
                    Column(Modifier.weight(1f).clickable { editing = part }.padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(part.name.ifBlank { stringResource(R.string.parts_untitled) }, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(catalog.localizedName(part.categoryId) + (if (!part.enabled) stringResource(R.string.parts_excluded_label) else if (peers.size > 1 && part.type.slot != TryOnSlot.ACCESSORY) stringResource(R.string.parts_layer_label, peers.indexOf(part) + 1) else ""),
                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(if (source == null) stringResource(R.string.parts_source_missing) else stringResource(R.string.parts_edit_crop), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (peers.size > 1 && part.type.slot != TryOnSlot.ACCESSORY) Column {
                        IconButton(onClick = { onMove(part.id, -1) }, enabled = peers.indexOf(part) > 0, modifier = Modifier.size(40.dp)) {
                            AppIcon(R.drawable.ic_arrow_upward, stringResource(R.string.parts_move_in, part.name), size = 18.dp)
                        }
                        IconButton(onClick = { onMove(part.id, 1) }, enabled = peers.indexOf(part) < peers.lastIndex, modifier = Modifier.size(40.dp)) {
                            AppIcon(R.drawable.ic_arrow_downward, stringResource(R.string.parts_move_out, part.name), size = 18.dp)
                        }
                    }
                    IconButton(onClick = { onRemove(part.id) }, modifier = Modifier.size(40.dp)) {
                        AppIcon(R.drawable.ic_close, stringResource(R.string.parts_remove_item, part.name), tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 18.dp)
                    }
                }
            }
            OutlinedButton(onClick = { editing = TryOnPart(GarmentType.TOP, id = Ids.newId(), imageId = sources.firstOrNull()?.id) }, modifier = Modifier.fillMaxWidth()) {
                AppIcon(R.drawable.ic_add, null, size = 18.dp)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.parts_add_item))
            }
        }
    }
    editing?.let { original ->
        PartEditSheet(original, sources, catalog = catalog, onDismiss = { editing = null }, onSave = { onSave(it); editing = null })
    }
}

@Composable
internal fun PartEditSheet(original: TryOnPart, sources: List<PartImageSource>, onDismiss: () -> Unit, onSave: (TryOnPart) -> Unit, catalog: CategoryCatalog = CategoryCatalog(DefaultTaxonomy.all(0))) {
    var part by remember(original.id) { mutableStateOf(original) }
    var chooseType by remember { mutableStateOf(false) }
    val source = sources.firstOrNull { it.id == part.imageId } ?: sources.firstOrNull().takeIf { part.imageId == null }
    AppBottomSheet(onDismissRequest = onDismiss, title = stringResource(R.string.parts_details)) {
        Column(Modifier.weight(1f, fill = false).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTextField(part.name, { part = part.copy(name = it.take(80)) }, label = { Text(stringResource(R.string.parts_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                onClick = { chooseType = true },
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.parts_category), Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(catalog.localizedName(part.categoryId), fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(6.dp))
                    AppIcon(R.drawable.ic_chevron_right, null, size = 18.dp, tint = MaterialTheme.colorScheme.outline)
                }
            }
            AppTextField(part.description, { part = part.copy(description = it.take(500)) }, label = { Text(stringResource(R.string.parts_style_and_fit)) },
                placeholder = { Text(stringResource(R.string.parts_style_example)) }, minLines = 2, maxLines = 5, modifier = Modifier.fillMaxWidth())
            if (part.type == GarmentType.ACCESSORY || part.type == GarmentType.HAT) {
                Text(stringResource(R.string.parts_wearing), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BodySide.entries.forEach { side -> TagPill(side.localizedLabel(), part.wearing.side == side, onClick = { part = part.copy(wearing = part.wearing.copy(side = side)) }) }
                }
                AppTextField(part.wearing.quantity?.toString().orEmpty(), { value -> part = part.copy(wearing = part.wearing.copy(quantity = value.toIntOrNull()?.takeIf { it in 1..20 })) },
                    label = { Text(stringResource(R.string.parts_quantity)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                AppTextField(part.wearing.position, { part = part.copy(wearing = part.wearing.copy(position = it)) }, label = { Text(stringResource(R.string.parts_wear_position)) }, modifier = Modifier.fillMaxWidth())
                AppTextField(part.wearing.coverage, { part = part.copy(wearing = part.wearing.copy(coverage = it)) }, label = { Text(stringResource(R.string.parts_coverage)) }, modifier = Modifier.fillMaxWidth())
            }
            TagEditor(part.tags, suggestions = { it.examples }, onAdd = { d, value -> part = part.copy(tags = part.tags.with(d, part.tags[d] + value)) },
                onRemove = { d, value -> part = part.copy(tags = part.tags.with(d, part.tags[d] - value)) }, dimensions = listOf(TagDimension.COLOR, TagDimension.MATERIAL, TagDimension.DETAILS))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.parts_include_tryon), Modifier.weight(1f))
                AppSwitch(part.enabled, { part = part.copy(enabled = it) })
            }
            if (sources.size > 1) {
                Text(stringResource(R.string.parts_source), style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sources.forEach { image -> TagPill(image.label, selected = image.id == source?.id, onClick = { part = part.copy(imageId = image.id, bbox = null) }) }
                }
            }
            if (source != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.parts_crop), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = { part = part.copy(bbox = null) }) { Text(stringResource(R.string.parts_full_image)) }
                }
                Text(stringResource(R.string.parts_crop_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                PartCropEditor(source, part.bbox ?: NormalizedRect.FULL) { part = part.copy(bbox = it) }
            } else Text(stringResource(R.string.parts_add_source), color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
        }
        Button(
            onClick = { onSave(part.copy(name = part.name.trim(), description = part.description.trim(), imageId = source?.id)) },
            enabled = part.name.isNotBlank() && source != null,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.extraColors.brand),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).heightIn(min = 46.dp),
        ) { Text(stringResource(R.string.parts_save), fontWeight = FontWeight.SemiBold) }
    }
    if (chooseType) ActionSheet(onDismissRequest = { chooseType = false }, title = stringResource(R.string.parts_select_category), actions = catalog.categories.map { category ->
        SheetAction(category.localizedName(), onClick = { part = part.copy(categoryId = category.id, type = catalog.type(category.id)) }, selected = category.id == part.categoryId)
    })
}

/** 详情中的逐件清单与编辑共用同一份部位/来源，不混用主衣物标签。 */
@Composable
internal fun GarmentPartsOverview(garment: Garment, onEdit: (() -> Unit)? = null, catalog: CategoryCatalog = CategoryCatalog(DefaultTaxonomy.all(0))) {
    val parts = garment.tryOn.identifiedParts
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), MaterialTheme.shapes.large)
            .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(R.drawable.ic_camellia_blossom, null, tint = MaterialTheme.extraColors.brand, size = 14.dp)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.parts_in_photo) + if (parts.isNotEmpty()) stringResource(R.string.parts_count, parts.size) else "", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            if (onEdit != null) TextButton(onClick = onEdit, contentPadding = PaddingValues(horizontal = 8.dp)) { Text(stringResource(R.string.parts_review_edit)) }
        }
        if (parts.isEmpty()) Text(stringResource(R.string.parts_no_recognition), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val shown = parts.sortedBy { it.type.slot.ordinal }
        shown.forEachIndexed { index, part ->
            if (index == 0 || shown[index - 1].type.slot != part.type.slot) {
                Text(stringResource(R.string.parts_count_in_slot, part.type.slot.localizedLabel(), shown.count { it.type.slot == part.type.slot }), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.Top) {
                GarmentPartImage(garment.imageFor(part)?.fileName, part.bbox, part.name, Modifier.size(64.dp, 80.dp).clip(MaterialTheme.shapes.small))
                Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(part.name.ifBlank { part.type.label }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(catalog.localizedName(part.categoryId) + if (part.enabled) "" else stringResource(R.string.parts_excluded_label), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    if (part.description.isNotBlank()) Text(part.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (parts.size > 1) Text(stringResource(R.string.parts_tryon_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
