package io.github.nix18.wardrobe.ui.components.atelier

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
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
import kotlinx.coroutines.delay

internal val WashiPalette = listOf(
    Color(0xCCE8A4B2), // 豆沙粉碎花和纸胶带
    Color(0xCCA5C4B1), // 尤加利绿和纸胶带
    Color(0xCCE7C38A), // 香槟暖杏和纸胶带
    Color(0xCCC5B0D0), // 雾紫鸢尾和纸胶带
)

private val ScrapbookAngles = listOf(-1.3f, 1.15f, -0.85f, 1.35f)
private val TapeAngles = listOf(-7f, 5f, -4f, 6f)

/**
 * 画册模式四款循环交错的个性化衣帽间手作卡贴：
 * 每款拥有专属纸张剪裁、固定小物件与真实物理旋转支点（胶带、回形针、穿绳铜孔、珍珠大头针）。
 */
internal enum class ScrapbookCardStyle(val pivot: TransformOrigin) {
    /** ① 邮票微齿相纸卡 + 左上斜贴格纹和纸胶带 + 右下复古消印邮戳 */
    POSTAGE_STAMP(TransformOrigin(0.32f, 0.04f)),
    /** ② 相角贴亚麻签卡 + 对角香槟金三角相角贴 + 右上玫瑰铜金属回形针 */
    LINEN_PHOTO_CORNER(TransformOrigin(0.68f, 0.03f)),
    /** ③ 布料样卡缝线吊牌 + 顶部 45° 斜切吊牌角 + 内圈虚线针脚 + 穿绳黄铜孔燕尾丝带 */
    COUTURE_SWATCH_TAG(TransformOrigin(0.50f, 0.05f)),
    /** ④ 干花压花拍立得 + 宽白底签名边 + 顶部珍珠大头针 + 迷你火漆小圆章 */
    BOTANICAL_POLAROID(TransformOrigin(0.50f, 0.03f)),
}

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
                    chapterIdx = chapterIdx,
                    rowIdx = rowIdx,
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
    chapterIdx: Int,
    rowIdx: Int,
    onOpenGarment: (String) -> Unit,
    onToggleFavorite: (GarmentSummary) -> Unit,
) {
    val styles = ScrapbookCardStyle.entries
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 14.dp, top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        for (col in 0 until 2) {
            val garment = items.getOrNull(col)
            if (garment != null) {
                val idx = chapterIdx * 5 + rowIdx * 2 + col
                val styleIdx = (chapterIdx * 3 + rowIdx * 2 + col) % styles.size
                val cardStyle = styles[styleIdx]
                val cardTilt = ScrapbookAngles[idx % ScrapbookAngles.size]
                val tapeColor = WashiPalette[idx % WashiPalette.size]
                val tapeTilt = TapeAngles[idx % TapeAngles.size]
                val staggerTop = if (col == 1) 7.dp else 0.dp
                val direct = remember(garment, taxonomy) { taxonomy.directCategoryIds(garment) }
                val showCategoryCaption = direct.size > 1 || (selectedCategoryId != null && selectedCategoryId !in direct)
                val categoryCaption = if (showCategoryCaption) {
                    taxonomy.localizedCategorySummary(garment, selectedCategoryId)
                } else {
                    null
                }

                AtelierScrapbookCard(
                    garment = garment,
                    style = cardStyle,
                    categoryCaption = categoryCaption,
                    accentColor = tapeColor,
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
private fun AtelierScrapbookCard(
    garment: GarmentSummary,
    style: ScrapbookCardStyle,
    categoryCaption: String?,
    accentColor: Color,
    tapeAngle: Float,
    cardAngle: Float,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.35f
    val activeParts = remember(garment.parts) { garment.parts.filter { it.enabled }.ifEmpty { garment.parts } }
    val cardInteraction = remember { MutableInteractionSource() }

    val cardShape: Shape = remember(style) {
        when (style) {
            ScrapbookCardStyle.POSTAGE_STAMP -> PostageStampCardShape()
            ScrapbookCardStyle.LINEN_PHOTO_CORNER -> RoundedCornerShape(7.dp)
            ScrapbookCardStyle.COUTURE_SWATCH_TAG -> TailorHangtagShape(topChamfer = 13.dp, bottomCorner = 13.dp)
            ScrapbookCardStyle.BOTANICAL_POLAROID -> RoundedCornerShape(11.dp)
        }
    }
    val topInnerPad = if (style == ScrapbookCardStyle.COUTURE_SWATCH_TAG) 15.dp else 9.dp
    val bottomInnerPad = if (style == ScrapbookCardStyle.BOTANICAL_POLAROID) 13.dp else 9.dp

    Box(
        modifier = modifier.breezeCard(
            phaseKey = "lookbook_${garment.id}",
            interactionSource = cardInteraction,
            preset = BreezePreset.ScrapbookCraft,
            pivotOverride = style.pivot,
            restingTiltDeg = cardAngle,
        ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .padding(top = 9.dp)
                .shadow(3.dp, cardShape, ambientColor = extra.paperShadow, spotColor = extra.paperShadow)
                .clip(cardShape)
                .background(extra.card)
                .border(0.8.dp, scheme.outlineVariant, cardShape)
                .clickable(
                    interactionSource = cardInteraction,
                    indication = LocalIndication.current,
                    onClick = onClick,
                )
                .drawWithCache {
                    val stitchDash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))
                    val stitchColor = extra.brand.copy(alpha = 0.36f)
                    val stampColor = extra.starAmber.copy(alpha = 0.32f)
                    onDrawWithContent {
                        drawContent()
                        when (style) {
                            ScrapbookCardStyle.COUTURE_SWATCH_TAG -> {
                                // 内圈缝纫虚线针脚
                                val inset = 4.5.dp.toPx()
                                val ch = 10.dp.toPx()
                                val stitchPath = Path().apply {
                                    moveTo(inset + ch, inset)
                                    lineTo(size.width - inset - ch, inset)
                                    lineTo(size.width - inset, inset + ch)
                                    lineTo(size.width - inset, size.height - inset - 8.dp.toPx())
                                    quadraticTo(size.width - inset, size.height - inset, size.width - inset - 8.dp.toPx(), size.height - inset)
                                    lineTo(inset + 8.dp.toPx(), size.height - inset)
                                    quadraticTo(inset, size.height - inset, inset, size.height - inset - 8.dp.toPx())
                                    lineTo(inset, inset + ch)
                                    close()
                                }
                                drawPath(stitchPath, stitchColor, style = Stroke(width = 0.85.dp.toPx(), pathEffect = stitchDash))
                            }
                            ScrapbookCardStyle.POSTAGE_STAMP -> {
                                // 右下复古双环邮戳波浪纹
                                val cx = size.width - 18.dp.toPx()
                                val cy = size.height - 26.dp.toPx()
                                drawCircle(stampColor, radius = 9.5.dp.toPx(), center = Offset(cx, cy), style = Stroke(0.75.dp.toPx()))
                                drawCircle(stampColor, radius = 7.dp.toPx(), center = Offset(cx, cy), style = Stroke(0.6.dp.toPx()))
                                for (w in -1..1) {
                                    val wy = cy + w * 2.8.dp.toPx()
                                    val wave = Path().apply {
                                        moveTo(cx - 14.dp.toPx(), wy)
                                        quadraticTo(cx - 9.dp.toPx(), wy - 1.8.dp.toPx(), cx - 4.dp.toPx(), wy)
                                        quadraticTo(cx + 1.dp.toPx(), wy + 1.8.dp.toPx(), cx + 6.dp.toPx(), wy)
                                    }
                                    drawPath(wave, stampColor, style = Stroke(0.65.dp.toPx(), cap = StrokeCap.Round))
                                }
                            }
                            ScrapbookCardStyle.LINEN_PHOTO_CORNER -> {
                                // 细微亚麻经纬纹理线
                                val linen = scheme.outlineVariant.copy(alpha = 0.25f)
                                drawLine(linen, Offset(8.dp.toPx(), size.height - 4.dp.toPx()), Offset(size.width - 8.dp.toPx(), size.height - 4.dp.toPx()), 0.5.dp.toPx())
                            }
                            ScrapbookCardStyle.BOTANICAL_POLAROID -> Unit
                        }
                    }
                }
                .padding(start = 7.dp, end = 7.dp, top = topInnerPad, bottom = bottomInnerPad),
        ) {
            Box {
                val imgShape = if (style == ScrapbookCardStyle.LINEN_PHOTO_CORNER) RoundedCornerShape(4.dp) else RoundedCornerShape(9.dp)
                LocalImage(
                    relativePath = garment.thumbName,
                    contentDescription = garment.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.84f)
                        .clip(imgShape),
                )

                // 款式 ② 专属：对角香槟金复古三角相角贴
                if (style == ScrapbookCardStyle.LINEN_PHOTO_CORNER) {
                    val cornerGold = extra.starAmber.copy(alpha = 0.85f)
                    val cornerLine = extra.starAmberSoft
                    Canvas(Modifier.matchParentSize()) {
                        val s = 13.dp.toPx()
                        val topLeftTri = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(s, 0f)
                            lineTo(0f, s)
                            close()
                        }
                        val bottomRightTri = Path().apply {
                            moveTo(size.width, size.height)
                            lineTo(size.width - s, size.height)
                            lineTo(size.width, size.height - s)
                            close()
                        }
                        drawPath(topLeftTri, cornerGold)
                        drawPath(bottomRightTri, cornerGold)
                        drawLine(cornerLine, Offset(1.5.dp.toPx(), s * 0.62f), Offset(s * 0.62f, 1.5.dp.toPx()), 0.7.dp.toPx())
                        drawLine(cornerLine, Offset(size.width - 1.5.dp.toPx(), size.height - s * 0.62f), Offset(size.width - s * 0.62f, size.height - 1.5.dp.toPx()), 0.7.dp.toPx())
                    }
                }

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
                            .size(24.dp)
                            .tactileClickable(
                                preset = TactilePreset.RoundButton,
                                clipShape = CircleShape,
                                onClick = onToggleFavorite,
                            )
                            .background(extra.card.copy(alpha = 0.90f)),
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
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (style == ScrapbookCardStyle.BOTANICAL_POLAROID) {
                    // 款式 ④ 专属：迷你火漆印章 + 压花小叶
                    WaxSealMiniBadge(sealColor = extra.brand, leafColor = scheme.tertiary)
                } else {
                    Box(
                        Modifier
                            .size(6.5.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.95f)),
                    )
                }
            }
            if (!categoryCaption.isNullOrBlank()) {
                Text(
                    text = categoryCaption,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 2.dp, end = 2.dp, top = 2.dp),
                )
            }
        }

        // 顶部四款专属手作固定件（与支点 pivot 一一对齐）
        when (style) {
            ScrapbookCardStyle.POSTAGE_STAMP -> GinghamWashiTape(
                color = accentColor,
                angleDeg = tapeAngle,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 18.dp),
            )
            ScrapbookCardStyle.LINEN_PHOTO_CORNER -> WirePaperclipFastener(
                metalColor = if (isDark) Color(0xFFF3B8A8) else Color(0xFFC98A7B),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 22.dp),
            )
            ScrapbookCardStyle.COUTURE_SWATCH_TAG -> BrassGrommetRibbon(
                brassColor = extra.starAmber,
                holeBg = scheme.background,
                ribbonColor = accentColor,
            )
            ScrapbookCardStyle.BOTANICAL_POLAROID -> PearlPinFastener(
                blush = extra.brand,
                gold = extra.starAmber,
            )
        }
    }
}

/** 款式 ① 邮票微齿卡纸轮廓 */
private class PostageStampCardShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = with(density) {
        val base = Path().apply {
            addRoundRect(RoundRect(Rect(0f, 0f, size.width, size.height), CornerRadius(11.dp.toPx(), 11.dp.toPx())))
        }
        val notches = Path()
        val r = 2.5.dp.toPx()
        val step = 11.dp.toPx()
        var y = 16.dp.toPx()
        while (y < size.height - 14.dp.toPx()) {
            notches.addOval(Rect(-r, y - r, r, y + r))
            notches.addOval(Rect(size.width - r, y - r, size.width + r, y + r))
            y += step
        }
        val cut = Path().apply { op(base, notches, PathOperation.Difference) }
        Outline.Generic(cut)
    }
}

/** 款式 ③ 高定布料吊牌 45° 斜切顶角轮廓 */
private class TailorHangtagShape(
    private val topChamfer: Dp,
    private val bottomCorner: Dp,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = with(density) {
        val ch = topChamfer.toPx()
        val r = bottomCorner.toPx()
        val p = Path().apply {
            moveTo(ch, 0f)
            lineTo(size.width - ch, 0f)
            lineTo(size.width, ch)
            lineTo(size.width, size.height - r)
            quadraticTo(size.width, size.height, size.width - r, size.height)
            lineTo(r, size.height)
            quadraticTo(0f, size.height, 0f, size.height - r)
            lineTo(0f, ch)
            close()
        }
        Outline.Generic(p)
    }
}

/** 款式 ① 格纹锯齿和纸胶带 */
@Composable
private fun GinghamWashiTape(
    color: Color,
    angleDeg: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(48.dp, 14.dp)
            .offset(y = 2.dp)
            .graphicsLayer { rotationZ = angleDeg },
    ) {
        val w = size.width
        val h = size.height
        val jag = 2.dp.toPx()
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
        clipPath(tape) {
            val stripe = Color.White.copy(alpha = 0.34f)
            val step = 4.5.dp.toPx()
            var x = step * 0.5f
            while (x < w) {
                drawLine(stripe, Offset(x, 0f), Offset(x, h), strokeWidth = 1.2.dp.toPx())
                x += step
            }
            drawLine(stripe, Offset(0f, h * 0.36f), Offset(w, h * 0.36f), strokeWidth = 1.1.dp.toPx())
            drawLine(stripe, Offset(0f, h * 0.72f), Offset(w, h * 0.72f), strokeWidth = 1.1.dp.toPx())
        }
    }
}

/** 款式 ② 玫瑰铜金属回形针 */
@Composable
private fun WirePaperclipFastener(
    metalColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(14.dp, 23.dp)
            .graphicsLayer { rotationZ = 5f },
    ) {
        val stroke = 1.55.dp.toPx()
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = metalColor,
            topLeft = Offset(stroke, stroke),
            size = Size(w - stroke * 2, h - stroke * 2),
            cornerRadius = CornerRadius(w / 2f, w / 2f),
            style = Stroke(width = stroke),
        )
        drawLine(
            color = Color.White.copy(alpha = 0.45f),
            start = Offset(w * 0.35f, 3.dp.toPx()),
            end = Offset(w * 0.35f, h * 0.65f),
            strokeWidth = 0.6.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/** 款式 ③ 黄铜气眼穿绳铜孔 + 双尾燕尾丝带 */
@Composable
private fun BrassGrommetRibbon(
    brassColor: Color,
    holeBg: Color,
    ribbonColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(28.dp, 22.dp)) {
        val cx = size.width / 2f
        val holeY = 15.dp.toPx()
        val leftTail = Path().apply {
            moveTo(cx, holeY - 2.dp.toPx())
            cubicTo(cx - 4.dp.toPx(), 6.dp.toPx(), cx - 10.dp.toPx(), 4.dp.toPx(), cx - 11.dp.toPx(), 1.dp.toPx())
            lineTo(cx - 5.dp.toPx(), 2.5.dp.toPx())
            close()
        }
        val rightTail = Path().apply {
            moveTo(cx, holeY - 2.dp.toPx())
            cubicTo(cx + 4.dp.toPx(), 5.dp.toPx(), cx + 10.dp.toPx(), 4.dp.toPx(), cx + 11.dp.toPx(), 1.5.dp.toPx())
            lineTo(cx + 5.dp.toPx(), 2.8.dp.toPx())
            close()
        }
        drawPath(leftTail, ribbonColor.copy(alpha = 0.92f))
        drawPath(rightTail, ribbonColor.copy(alpha = 0.92f))
        drawCircle(brassColor, radius = 4.5.dp.toPx(), center = Offset(cx, holeY))
        drawCircle(holeBg, radius = 2.2.dp.toPx(), center = Offset(cx, holeY))
    }
}

/** 款式 ④ 珍珠大头针 + 半透硫酸纸贴 */
@Composable
private fun PearlPinFastener(
    blush: Color,
    gold: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(34.dp, 18.dp)) {
        val cx = size.width / 2f
        // 半透硫酸小衬纸
        drawRoundRect(
            color = Color.White.copy(alpha = 0.52f),
            topLeft = Offset(3.dp.toPx(), 5.dp.toPx()),
            size = Size(size.width - 6.dp.toPx(), 10.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
        )
        // 金色针脚微光
        drawLine(
            color = gold,
            start = Offset(cx, 7.dp.toPx()),
            end = Offset(cx + 3.dp.toPx(), 14.dp.toPx()),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round,
        )
        // 温润奶油珍珠球头
        val pearlCenter = Offset(cx, 6.2.dp.toPx())
        drawCircle(Color(0x33523640), radius = 4.6.dp.toPx(), center = pearlCenter + Offset(0.6.dp.toPx(), 1.dp.toPx()))
        drawCircle(Color(0xFFFFF8F0), radius = 4.3.dp.toPx(), center = pearlCenter)
        drawCircle(blush.copy(alpha = 0.30f), radius = 2.6.dp.toPx(), center = pearlCenter + Offset(0.7.dp.toPx(), 0.7.dp.toPx()))
        drawCircle(Color.White, radius = 1.3.dp.toPx(), center = pearlCenter - Offset(1.2.dp.toPx(), 1.2.dp.toPx()))
    }
}

/** 款式 ④ 底部迷你火漆印章与尤加利压花小叶 */
@Composable
private fun WaxSealMiniBadge(
    sealColor: Color,
    leafColor: Color,
) {
    Canvas(Modifier.size(20.dp, 15.dp)) {
        // 两片鼠尾草压花小叶
        drawOval(
            color = leafColor.copy(alpha = 0.48f),
            topLeft = Offset(0.5.dp.toPx(), 5.dp.toPx()),
            size = Size(7.dp.toPx(), 3.8.dp.toPx()),
        )
        drawOval(
            color = leafColor.copy(alpha = 0.36f),
            topLeft = Offset(2.dp.toPx(), 8.8.dp.toPx()),
            size = Size(6.dp.toPx(), 3.2.dp.toPx()),
        )
        val c = Offset(13.dp.toPx(), 7.5.dp.toPx())
        drawCircle(sealColor.copy(alpha = 0.88f), radius = 5.4.dp.toPx(), center = c)
        drawCircle(Color.White.copy(alpha = 0.45f), radius = 3.4.dp.toPx(), center = c, style = Stroke(0.65.dp.toPx()))
        drawCircle(Color.White.copy(alpha = 0.75f), radius = 1.1.dp.toPx(), center = c)
    }
}

/**
 * 「我的」页最近收录专用的「亚麻晾衣绳 + 彩漆木夹/蝴蝶结夹迷你拍立得画报条」：
 * - 顶部横贯一条自然垂弧亚麻细绳与黄铜挂环；
 * - 4 张迷你拍立得由彩漆小木夹与蝴蝶结金夹夹在麻绳上，随微风与手机倾角轻盈摆动；
 * - 点击任意一张时还会沿晾衣绳向相邻拍立得传导轻柔波纹微晃！
 */
@Composable
fun MiniLookbookStrip(
    recent: List<RecentGarment>,
    fallbackLabel: (Int) -> String,
    onOpenGarment: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MaterialTheme.extraColors
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    var pluckedIdx by remember { mutableIntStateOf(-10) }

    LaunchedEffect(pluckedIdx) {
        if (pluckedIdx >= 0) {
            delay(420L)
            pluckedIdx = -10
        }
    }

    val dropOffsets = listOf(4.dp, 8.5.dp, 8.5.dp, 4.5.dp)
    val naturalAngles = listOf(2.1f, 0.7f, -0.8f, -2.2f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 14.dp),
    ) {
        // 贯穿左右的亚麻晾衣细绳
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(22.dp),
        ) {
            val w = size.width
            val ropeColor = if (isDark) Color(0xFF9A836B) else Color(0xFFC8AE90)
            val strandHighlight = extra.starAmberSoft.copy(alpha = 0.75f)
            val start = Offset(6.dp.toPx(), 4.dp.toPx())
            val ctrl = Offset(w * 0.50f, 16.5.dp.toPx())
            val end = Offset(w - 6.dp.toPx(), 5.dp.toPx())

            val shadowPath = Path().apply {
                moveTo(start.x, start.y + 1.8.dp.toPx())
                quadraticTo(ctrl.x, ctrl.y + 1.8.dp.toPx(), end.x, end.y + 1.8.dp.toPx())
            }
            drawPath(shadowPath, extra.paperShadow, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))

            val ropePath = Path().apply {
                moveTo(start.x, start.y)
                quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
            }
            drawPath(ropePath, ropeColor, style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round))
            drawPath(
                ropePath,
                strandHighlight,
                style = Stroke(
                    width = 0.85.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.6.dp.toPx())),
                ),
            )
            // 左右两端黄铜小挂环
            drawCircle(extra.starAmber, radius = 2.6.dp.toPx(), center = start)
            drawCircle(extra.starAmber, radius = 2.6.dp.toPx(), center = end)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            repeat(4) { i ->
                val item = recent.getOrNull(i)
                val neighborRipple = when {
                    pluckedIdx == i - 1 -> 2.1f
                    pluckedIdx == i + 1 -> -2.1f
                    else -> 0f
                }
                if (item != null) {
                    val interaction = remember(item.id) { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = dropOffsets[i])
                            .breezeCard(
                                phaseKey = "clothesline_${item.id}_$i",
                                interactionSource = interaction,
                                preset = BreezePreset.ClotheslineClip,
                                restingTiltDeg = naturalAngles[i],
                                externalRippleDeg = neighborRipple,
                            ),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(
                            Modifier
                                .padding(top = 8.dp)
                                .shadow(2.5.dp, RoundedCornerShape(10.dp), ambientColor = extra.paperShadow)
                                .clip(RoundedCornerShape(10.dp))
                                .background(extra.card)
                                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                                .clickable(
                                    interactionSource = interaction,
                                    indication = LocalIndication.current,
                                    role = Role.Button,
                                ) {
                                    pluckedIdx = i
                                    onOpenGarment(item.id)
                                }
                                .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 9.dp),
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
                        AtelierClothespin(
                            ribbonStyle = i % 2 == 1,
                            tint = WashiPalette[i % WashiPalette.size],
                            gold = extra.starAmber,
                        )
                    }
                } else {
                    // 空槽位仅在麻绳上留一枚安静的小空夹，充满衣帽间生活气息且对无障碍树完全透明
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = dropOffsets[i])
                            .clearAndSetSemantics {},
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        AtelierClothespin(
                            ribbonStyle = i % 2 == 1,
                            tint = WashiPalette[i % WashiPalette.size].copy(alpha = 0.55f),
                            gold = extra.starAmber.copy(alpha = 0.6f),
                        )
                    }
                }
            }
        }
    }
}

/** 夹在晾衣绳与迷你拍立得交界处的彩漆小木夹 / 蝴蝶结金夹 */
@Composable
private fun AtelierClothespin(
    ribbonStyle: Boolean,
    tint: Color,
    gold: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(16.dp, 18.dp)) {
        val cx = size.width / 2f
        if (!ribbonStyle) {
            // 彩漆圆角桦木小夹子 + 金色弹簧横箍
            val bodyW = 6.dp.toPx()
            val bodyH = 15.5.dp.toPx()
            drawRoundRect(
                color = Color(0x28523640),
                topLeft = Offset(cx - bodyW / 2f + 0.8.dp.toPx(), 1.6.dp.toPx()),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
            drawRoundRect(
                color = tint.copy(alpha = 0.96f),
                topLeft = Offset(cx - bodyW / 2f, 0.8.dp.toPx()),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
            drawLine(
                color = gold,
                start = Offset(cx - bodyW / 2f - 0.8.dp.toPx(), 8.5.dp.toPx()),
                end = Offset(cx + bodyW / 2f + 0.8.dp.toPx(), 8.5.dp.toPx()),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
        } else {
            // 香槟金三角小夹 + 立体小丝带蝴蝶结
            val clip = Path().apply {
                moveTo(cx, 2.dp.toPx())
                lineTo(cx - 3.6.dp.toPx(), 14.5.dp.toPx())
                lineTo(cx + 3.6.dp.toPx(), 14.5.dp.toPx())
                close()
            }
            drawPath(clip, gold, style = Stroke(width = 1.35.dp.toPx()))
            val by = 7.2.dp.toPx()
            val leftLoop = Path().apply {
                moveTo(cx, by)
                cubicTo(cx - 6.dp.toPx(), by - 3.8.dp.toPx(), cx - 6.5.dp.toPx(), by + 3.4.dp.toPx(), cx, by + 1.dp.toPx())
                close()
            }
            val rightLoop = Path().apply {
                moveTo(cx, by)
                cubicTo(cx + 6.dp.toPx(), by - 3.8.dp.toPx(), cx + 6.5.dp.toPx(), by + 3.4.dp.toPx(), cx, by + 1.dp.toPx())
                close()
            }
            drawPath(leftLoop, tint.copy(alpha = 0.95f))
            drawPath(rightLoop, tint.copy(alpha = 0.95f))
            drawCircle(Color.White, radius = 1.3.dp.toPx(), center = Offset(cx, by + 0.4.dp.toPx()))
        }
    }
}

/**
 * 半透明锯齿边碎花和纸胶带绘制组件（供搜索心愿便签与以图查重拍立得复用）。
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

        val dotColor = Color.White.copy(alpha = 0.55f)
        val r = 1.2.dp.toPx()
        listOf(0.24f to 0.38f, 0.50f to 0.62f, 0.76f to 0.36f).forEach { (nx, ny) ->
            drawCircle(dotColor, radius = r, center = Offset(w * nx, h * ny))
        }
    }
}
