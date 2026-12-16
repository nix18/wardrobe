package io.github.nix18.wardrobe.ui.components.atelier

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.nix18.wardrobe.R
import io.github.nix18.wardrobe.core.model.GarmentSummary
import io.github.nix18.wardrobe.data.repo.TaxonomySnapshot
import io.github.nix18.wardrobe.ui.components.AppIcon
import io.github.nix18.wardrobe.ui.components.ImageLabel
import io.github.nix18.wardrobe.ui.components.LocalImage
import io.github.nix18.wardrobe.ui.components.localizedCategorySummary
import io.github.nix18.wardrobe.ui.components.localizedName
import io.github.nix18.wardrobe.ui.settings.RecentGarment
import io.github.nix18.wardrobe.ui.theme.extraColors

internal val WashiPalette = listOf(
    Color(0xCCE8A4B2), // 山茶粉碎花和纸胶带
    Color(0xCCA5C4B1), // 尤加利绿和纸胶带
    Color(0xCCE7C38A), // 香槟暖杏和纸胶带
    Color(0xFFC5B0D0).copy(alpha = 0.80f), // 雾紫鸢尾和纸胶带
)

private val ScrapbookAngles = listOf(-1.4f, 1.2f, -0.9f, 1.5f)
private val TapeAngles = listOf(-6f, 5f, -4f, 7f)

/**
 * 衣柜首页原创「穿搭手帐画册视图（Lookbook Scrapbook View）」：
 * 按品类将衣物编排在亚麻水彩手帐书页上，每张相纸卡片顶端斜贴着半透明莫兰迪色碎花和纸胶带（Washi Tape），
 * 搭配香槟金章节分割细线与火漆计数印章，营造翻阅私人时尚杂志拼贴本的沉浸感。
 */
@Composable
fun LookbookWardrobeView(
    garments: List<GarmentSummary>,
    taxonomy: TaxonomySnapshot,
    onOpenGarment: (String) -> Unit,
    onToggleFavorite: (GarmentSummary) -> Unit,
    modifier: Modifier = Modifier,
    selectedCategoryId: String? = null,
    headerItem: (@Composable () -> Unit)? = null,
) {
    val unassignedLabel = stringResource(R.string.v2_lookbook_unassigned)
    val chapters = remember(garments, selectedCategoryId, taxonomy) {
        if (selectedCategoryId != null) {
            if (garments.isEmpty()) emptyList()
            else listOf(selectedCategoryId to garments.chunked(2))
        } else {
            val orderMap = taxonomy.categories.mapIndexed { idx, item -> item.id to idx }.toMap()
            val byCat = linkedMapOf<String, MutableList<GarmentSummary>>()
            for (g in garments) {
                val key = taxonomy.directCategoryIds(g).firstOrNull() ?: "_unassigned"
                byCat.getOrPut(key) { mutableListOf() }.add(g)
            }
            byCat.entries
                .sortedBy { (catId, _) -> orderMap[catId] ?: Int.MAX_VALUE }
                .map { (catId, items) -> catId to items.chunked(2) }
        }
    }

    val extra = MaterialTheme.extraColors

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (headerItem != null) {
            item(key = "lookbook_header") {
                headerItem()
            }
        }
        chapters.forEachIndexed { chapterIdx, (catId, rows) ->
            item(key = "chapter_title_$catId") {
                val title = if (catId == "_unassigned") unassignedLabel else taxonomy.item(catId)?.localizedName() ?: unassignedLabel
                val totalInChapter = rows.sumOf { it.size }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = if (chapterIdx == 0) 6.dp else 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "🌸 $title · $totalInChapter",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        thickness = 0.8.dp,
                        color = extra.starAmber.copy(alpha = 0.35f),
                    )
                }
            }
            itemsIndexed(rows, key = { rowIdx, _ -> "page_${catId}_$rowIdx" }) { rowIdx, pair ->
                LookbookCollageRow(
                    items = pair,
                    taxonomy = taxonomy,
                    selectedCategoryId = selectedCategoryId,
                    seed = chapterIdx * 5 + rowIdx,
                    onOpenGarment = onOpenGarment,
                    onToggleFavorite = onToggleFavorite,
                )
            }
        }
    }
}

@Composable
private fun LookbookCollageRow(
    items: List<GarmentSummary>,
    taxonomy: TaxonomySnapshot,
    selectedCategoryId: String?,
    seed: Int,
    onOpenGarment: (String) -> Unit,
    onToggleFavorite: (GarmentSummary) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 14.dp, top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        for (col in 0 until 2) {
            val garment = items.getOrNull(col)
            if (garment != null) {
                val idx = seed + col
                val cardTilt = ScrapbookAngles[idx % ScrapbookAngles.size]
                val tapeColor = WashiPalette[idx % WashiPalette.size]
                val tapeTilt = TapeAngles[idx % TapeAngles.size]
                // 错落拼贴感：右列卡片轻微下移 6dp 模拟杂志手帐自然排版
                val staggerTop = if (col == 1) 6.dp else 0.dp
                val direct = remember(garment, taxonomy) { taxonomy.directCategoryIds(garment) }
                val showCategoryCaption = direct.size > 1 || (selectedCategoryId != null && selectedCategoryId !in direct)
                val categoryCaption = if (showCategoryCaption) {
                    taxonomy.localizedCategorySummary(garment, selectedCategoryId)
                } else {
                    null
                }

                WashiTapedLookbookCard(
                    garment = garment,
                    categoryCaption = categoryCaption,
                    tapeColor = tapeColor,
                    tapeAngle = tapeTilt,
                    cardAngle = cardTilt,
                    onClick = { onOpenGarment(garment.id) },
                    onToggleFavorite = { onToggleFavorite(garment) },
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = staggerTop),
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun WashiTapedLookbookCard(
    garment: GarmentSummary,
    categoryCaption: String?,
    tapeColor: Color,
    tapeAngle: Float,
    cardAngle: Float,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val activeParts = remember(garment.parts) { garment.parts.filter { it.enabled }.ifEmpty { garment.parts } }
    Box(
        modifier = modifier.graphicsLayer { rotationZ = cardAngle },
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .padding(top = 7.dp)
                .shadow(3.dp, RoundedCornerShape(14.dp), ambientColor = extra.paperShadow, spotColor = extra.paperShadow)
                .clip(RoundedCornerShape(14.dp))
                .background(extra.card)
                .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
                .padding(start = 7.dp, end = 7.dp, top = 9.dp, bottom = 9.dp),
        ) {
            Box {
                LocalImage(
                    relativePath = garment.thumbName,
                    contentDescription = garment.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.84f)
                        .clip(RoundedCornerShape(9.dp)),
                )
                if (activeParts.size > 1) {
                    ImageLabel(
                        text = stringResource(R.string.garment_outfit_badge, activeParts.size),
                        modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
                    )
                }
                if (garment.favorite) {
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(5.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(extra.card.copy(alpha = 0.90f))
                            .clickable(onClick = onToggleFavorite),
                        contentAlignment = Alignment.Center,
                    ) {
                        AppIcon(R.drawable.ic_favorite_fill, null, tint = extra.brand, size = 13.dp)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = garment.name,
                    fontSize = 12.5.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                // 手帐水彩小色点装饰
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(tapeColor.copy(alpha = 0.95f)),
                )
            }
            if (!categoryCaption.isNullOrBlank()) {
                Text(
                    text = categoryCaption,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 2.dp, end = 2.dp, top = 2.dp),
                )
            }
        }

        // 顶端斜贴的半透明碎花和纸胶带（Washi Tape）
        WashiTapeStrip(
            color = tapeColor,
            angleDeg = tapeAngle,
            width = 48.dp,
            height = 14.dp,
        )
    }
}

/**
 * 「我的」页手帐名片专用的「和纸胶带拼贴画报条（Mini Lookbook Collage Strip）」：
 * 将最近收入的 4 件美衣用彩色半透明和纸胶带斜贴在手帐页上。
 */
@Composable
fun MiniLookbookStrip(
    recent: List<RecentGarment>,
    fallbackLabel: (Int) -> String,
    onOpenGarment: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        repeat(4) { i ->
            val item = recent.getOrNull(i)
            if (item != null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer { rotationZ = ScrapbookAngles[i % ScrapbookAngles.size] },
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        Modifier
                            .padding(top = 5.dp)
                            .shadow(2.dp, RoundedCornerShape(10.dp), ambientColor = extra.paperShadow)
                            .clip(RoundedCornerShape(10.dp))
                            .background(extra.card)
                            .border(0.7.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button) { onOpenGarment(item.id) }
                            .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 7.dp),
                    ) {
                        LocalImage(
                            relativePath = item.thumbName,
                            contentDescription = item.name.ifBlank { fallbackLabel(i + 1) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(7.dp)),
                        )
                    }
                    WashiTapeStrip(
                        color = WashiPalette[i % WashiPalette.size],
                        angleDeg = TapeAngles[i % TapeAngles.size],
                        width = 32.dp,
                        height = 10.dp,
                    )
                }
            } else {
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

/**
 * 半透明锯齿边碎花和纸胶带绘制组件。
 */
@Composable
internal fun WashiTapeStrip(
    color: Color,
    angleDeg: Float = -4f,
    width: Dp = 44.dp,
    height: Dp = 13.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(width, height)
            .offset(y = 1.dp)
            .graphicsLayer { rotationZ = angleDeg },
    ) {
        val w = size.width
        val h = size.height
        val jag = 2.dp.toPx()

        // 左右手撕锯齿边和纸轮廓
        val tape = Path().apply {
            moveTo(jag, 0f)
            lineTo(w - jag, 0f)
            lineTo(w, h * 0.25f)
            lineTo(w - jag, h * 0.50f)
            lineTo(w, h * 0.75f)
            lineTo(w - jag, h)
            lineTo(jag, h)
            lineTo(0f, h * 0.75f)
            lineTo(jag, h * 0.50f)
            lineTo(0f, h * 0.25f)
            close()
        }
        drawPath(tape, color)

        // 和纸上的小碎花波点细节
        val dotColor = Color.White.copy(alpha = 0.55f)
        val r = 1.2.dp.toPx()
        listOf(0.24f to 0.38f, 0.50f to 0.62f, 0.76f to 0.36f).forEach { (nx, ny) ->
            drawCircle(dotColor, radius = r, center = Offset(w * nx, h * ny))
        }
    }
}
