package io.github.nix18.wardrobe.ui.garment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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

data class PartImageSource(val id: String, val path: String, val aspect: Float, val label: String)

@Composable
internal fun GarmentPartsEditor(
    parts: List<TryOnPart>, sources: List<PartImageSource>,
    onSave: (TryOnPart) -> Unit, onRemove: (String) -> Unit, onMove: (String, Int) -> Unit,
    catalog: CategoryCatalog = CategoryCatalog(DefaultTaxonomy.all(0)),
) {
    var editing by remember { mutableStateOf<TryOnPart?>(null) }
    FormCard(title = "照片中的衣物") {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("逐件核对部位、取图范围和穿法。同一部位可保留多件，顺序由内到外；原照片保持完整。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (parts.isEmpty()) Text("还没有单品清单，可识别照片或手动添加。", style = MaterialTheme.typography.bodyMedium)
            val shown = parts.sortedBy { it.type.slot.ordinal }
            shown.forEachIndexed { index, part ->
                if (index == 0 || shown[index - 1].type.slot != part.type.slot) {
                    Text("${part.type.slot.label} · ${shown.count { it.type.slot == part.type.slot }} 件", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val source = sources.firstOrNull { it.id == part.imageId } ?: sources.firstOrNull().takeIf { part.imageId == null }
                val peers = parts.filter { it.type.slot == part.type.slot }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GarmentPartImage(source?.path, part.bbox, part.name,
                        Modifier.size(60.dp, 76.dp).clip(MaterialTheme.shapes.small).clickable { editing = part })
                    Column(Modifier.weight(1f).clickable { editing = part }.padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(part.name.ifBlank { "未命名单品" }, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(catalog.name(part.categoryId) + (if (!part.enabled) " · 不参与试穿" else if (peers.size > 1 && part.type.slot != TryOnSlot.ACCESSORY) " · 第 ${peers.indexOf(part) + 1} 件" else ""),
                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(if (source == null) "来源照片已移除，请重新选择" else "修改分类与取图范围", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (peers.size > 1 && part.type.slot != TryOnSlot.ACCESSORY) Column {
                        IconButton(onClick = { onMove(part.id, -1) }, enabled = peers.indexOf(part) > 0, modifier = Modifier.size(40.dp)) {
                            AppIcon(R.drawable.ic_arrow_upward, "${part.name}向内层移动", size = 18.dp)
                        }
                        IconButton(onClick = { onMove(part.id, 1) }, enabled = peers.indexOf(part) < peers.lastIndex, modifier = Modifier.size(40.dp)) {
                            AppIcon(R.drawable.ic_arrow_downward, "${part.name}向外层移动", size = 18.dp)
                        }
                    }
                    IconButton(onClick = { onRemove(part.id) }, modifier = Modifier.size(40.dp)) {
                        AppIcon(R.drawable.ic_close, "移除${part.name}", tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 18.dp)
                    }
                }
            }
            OutlinedButton(onClick = { editing = TryOnPart(GarmentType.TOP, id = Ids.newId(), imageId = sources.firstOrNull()?.id) }, modifier = Modifier.fillMaxWidth()) {
                AppIcon(R.drawable.ic_add, null, size = 18.dp)
                Spacer(Modifier.width(6.dp))
                Text("添加一件衣物")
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
    AppBottomSheet(onDismissRequest = onDismiss, title = "单品信息") {
        Column(Modifier.weight(1f, fill = false).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(part.name, { part = part.copy(name = it.take(80)) }, label = { Text("单品名称") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLow, onClick = { chooseType = true }) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("分类", Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(catalog.name(part.categoryId))
                    Spacer(Modifier.width(6.dp))
                    AppIcon(R.drawable.ic_chevron_right, null, size = 18.dp)
                }
            }
            OutlinedTextField(part.description, { part = part.copy(description = it.take(500)) }, label = { Text("款式与穿法") },
                placeholder = { Text("例如：两层棕色裙摆，底部露出奶油色花边；保持系带与长度") }, minLines = 2, maxLines = 5, modifier = Modifier.fillMaxWidth())
            if (part.type == GarmentType.ACCESSORY || part.type == GarmentType.HAT) {
                Text("佩戴方式", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BodySide.entries.forEach { side -> TagPill(side.label, part.wearing.side == side, onClick = { part = part.copy(wearing = part.wearing.copy(side = side)) }) }
                }
                OutlinedTextField(part.wearing.quantity?.toString().orEmpty(), { value -> part = part.copy(wearing = part.wearing.copy(quantity = value.toIntOrNull()?.takeIf { it in 1..20 })) },
                    label = { Text("数量（一双填 2）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(part.wearing.position, { part = part.copy(wearing = part.wearing.copy(position = it)) }, label = { Text("佩戴位置") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(part.wearing.coverage, { part = part.copy(wearing = part.wearing.copy(coverage = it)) }, label = { Text("覆盖范围 / 袜口高度") }, modifier = Modifier.fillMaxWidth())
            }
            TagEditor(part.tags, suggestions = { it.examples }, onAdd = { d, value -> part = part.copy(tags = part.tags.with(d, part.tags[d] + value)) },
                onRemove = { d, value -> part = part.copy(tags = part.tags.with(d, part.tags[d] - value)) }, dimensions = listOf(TagDimension.COLOR, TagDimension.MATERIAL, TagDimension.DETAILS))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("参与试穿", Modifier.weight(1f))
                Switch(part.enabled, { part = part.copy(enabled = it) })
            }
            if (sources.size > 1) {
                Text("来源照片", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    sources.forEach { image -> TagPill(image.label, selected = image.id == source?.id, onClick = { part = part.copy(imageId = image.id, bbox = null) }) }
                }
            }
            if (source != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("取图范围", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = { part = part.copy(bbox = null) }) { Text("使用整图") }
                }
                Text("拖动边角调整范围，拖动框内移动。叠穿区域可以重叠，以名称和款式说明区分；这里不做 AI 拆图。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                PartCropEditor(source, part.bbox ?: NormalizedRect.FULL) { part = part.copy(bbox = it) }
            } else Text("来源照片已移除，请选择或添加照片。", color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
        }
        Button(onClick = { onSave(part.copy(name = part.name.trim(), description = part.description.trim(), imageId = source?.id)) },
            enabled = part.name.isNotBlank() && source != null, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) { Text("保存单品") }
    }
    if (chooseType) ActionSheet(onDismissRequest = { chooseType = false }, title = "单品分类", actions = catalog.categories.map { category ->
        SheetAction(category.name, onClick = { part = part.copy(categoryId = category.id, type = catalog.type(category.id)) }, selected = category.id == part.categoryId)
    })
}

/** 详情中的逐件清单与编辑共用同一份部位/来源，不混用主衣物标签。 */
@Composable
internal fun GarmentPartsOverview(garment: Garment, onEdit: (() -> Unit)? = null, catalog: CategoryCatalog = CategoryCatalog(DefaultTaxonomy.all(0))) {
    val parts = garment.tryOn.identifiedParts
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.large).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("照片中的衣物" + if (parts.isNotEmpty()) " · ${parts.size} 件" else "", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            if (onEdit != null) TextButton(onClick = onEdit, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("核对 / 编辑") }
        }
        if (parts.isEmpty()) Text("尚无逐件识别结果，可在编辑页重新识别或手动添加。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val shown = parts.sortedBy { it.type.slot.ordinal }
        shown.forEachIndexed { index, part ->
            if (index == 0 || shown[index - 1].type.slot != part.type.slot) {
                Text("${part.type.slot.label} · ${shown.count { it.type.slot == part.type.slot }} 件", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.Top) {
                GarmentPartImage(garment.imageFor(part)?.fileName, part.bbox, part.name, Modifier.size(64.dp, 80.dp).clip(MaterialTheme.shapes.small))
                Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(part.name.ifBlank { part.type.label }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(catalog.name(part.categoryId) + if (part.enabled) "" else " · 不参与试穿", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    if (part.description.isNotBlank()) Text(part.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (parts.size > 1) Text("试穿时可逐件选，也可从这里带入整套。局部被遮挡的衣物不会凭空生成独立商品图。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
