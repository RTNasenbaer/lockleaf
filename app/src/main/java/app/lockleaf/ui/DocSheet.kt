package app.lockleaf.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.lockleaf.ui.theme.LocalPalette

private val Fold = 28.dp

/** A sheet of paper with a folded top-right corner. */
fun sheetShape(fold: Float) = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width - fold, 0f)
    lineTo(size.width, fold)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

@Composable
fun DocSheet(
    modifier: Modifier = Modifier,
    height: Dp = 220.dp,
    showLines: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val p = LocalPalette.current
    val foldPx = with(LocalDensity.current) { Fold.toPx() }
    val shape = sheetShape(foldPx)
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(p.sheet)
            .border(1.dp, p.rule, shape)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            // the folded corner
            val fold = Path().apply {
                moveTo(size.width - foldPx, 0f); lineTo(size.width - foldPx, foldPx); lineTo(size.width, foldPx); close()
            }
            drawPath(fold, p.rule)
            if (showLines) {
                // faint "text" lines so the card reads as a page
                val left = 24.dp.toPx()
                val top = size.height * 0.52f
                val gap = 12.dp.toPx()
                val widths = listOf(0.62f, 0.48f, 0.55f)
                widths.forEachIndexed { i, w ->
                    val y = top + i * gap
                    drawLine(p.rule, Offset(left, y), Offset(left + (size.width - 2 * left) * w, y), strokeWidth = 3.dp.toPx())
                }
            }
        }
        content()
    }
}
