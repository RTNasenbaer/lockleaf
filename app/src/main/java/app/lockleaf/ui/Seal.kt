package app.lockleaf.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The Lockleaf wax seal (same geometry as the launcher icon).
 * [crack] 0 = whole seal, 1 = the two halves have split apart and faded.
 */
@Composable
fun Seal(wax: Color, deep: Color, hole: Color, modifier: Modifier = Modifier, crack: Float = 0f) {
    Canvas(modifier) {
        if (crack <= 0f) {
            drawSeal(wax, deep, hole)
        } else {
            val alpha = (1f - crack).coerceIn(0f, 1f)
            val gap = size.width * 0.18f * crack
            clipRect(right = size.width / 2) {
                translate(left = -gap, top = gap * 0.6f) { rotate(-18f * crack) { drawSeal(wax, deep, hole, alpha) } }
            }
            clipRect(left = size.width / 2) {
                translate(left = gap, top = gap) { rotate(14f * crack) { drawSeal(wax, deep, hole, alpha) } }
            }
        }
    }
}

private fun DrawScope.drawSeal(wax: Color, deep: Color, hole: Color, alpha: Float = 1f) {
    val s = size.minDimension / 54f // geometry is defined on a 54-unit disc, centered
    val c = Offset(size.width / 2, size.height / 2)
    val rim = Path().apply {
        val n = 180
        for (i in 0 until n) {
            val t = 2 * PI * i / n
            val r = (25 + 1.4 * sin(13 * t) + 0.6 * sin(5 * t + 1.3)) * s
            val p = Offset(c.x + (r * cos(t)).toFloat(), c.y + (r * sin(t)).toFloat())
            if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
        }
        close()
    }
    drawPath(rim, wax, alpha)
    // pressed groove
    drawCircle(deep, radius = 19.5f * s, center = c, alpha = alpha * 0.55f, style = Stroke(width = 1.6f * s))
    // keyhole: head and slot drawn separately so their windings can't cancel out
    drawCircle(hole, radius = 6f * s, center = Offset(c.x, c.y - 5.5f * s), alpha = alpha)
    val k = Path().apply {
        moveTo(c.x - 2.8f * s, c.y - 3f * s)
        lineTo(c.x + 2.8f * s, c.y - 3f * s)
        lineTo(c.x + 4.6f * s, c.y + 11.5f * s)
        lineTo(c.x - 4.6f * s, c.y + 11.5f * s)
        close()
    }
    drawPath(k, hole, alpha)
}
