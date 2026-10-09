package io.github.nix18.wardrobe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import io.github.nix18.wardrobe.R

/**
 * AI 生成图片的显式标识：叠在图片右下角的“AI生成”。字号为图片短边的 7%（最小 8dp，不随系统字号缩放），
 * 文字高度不低于短边的 5%，与导出文件里画上的标识一致（见 ImageStore.labelledCopy）。
 * 放在图片所在的 Box 里，与图片同样大小。
 */
@Composable
fun BoxScope.AiGeneratedMark() {
    BoxWithConstraints(Modifier.matchParentSize()) {
        val short = min(maxWidth, maxHeight)
        val text = max(short * 0.07f, 8.dp)
        val fontSize = with(LocalDensity.current) { text.toSp() }
        Text(
            stringResource(R.string.ai_generated_mark),
            color = Color.White,
            fontSize = fontSize,
            lineHeight = fontSize * 1.2f,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(short * 0.03f)
                .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(text * 0.3f))
                .padding(horizontal = text * 0.45f, vertical = text * 0.1f),
        )
    }
}
