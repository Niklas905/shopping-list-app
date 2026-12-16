package de.niklasrueth.shoppinglist.ui.seasons

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlin.math.sin

private enum class EggPattern { STRIPES, DOTS, ZIGZAG }

/** @param x Stelle auf der Breite, von 0 bis 1 */
private class Egg(
    val x: Float,
    val size: Float,
    val tilt: Float,
    val color: Long,
    val accent: Long,
    val pattern: EggPattern,
)

private val Eggs = listOf(
    Egg(0.17f, 1.05f, -14f, 0xFF7FB7D6, 0xFFF6EFD9, EggPattern.ZIGZAG),
    Egg(0.27f, 0.85f, 12f, 0xFFF0C560, 0xFFE07A6A, EggPattern.DOTS),
    Egg(0.52f, 0.9f, -8f, 0xFFB79AE0, 0xFFF6EFD9, EggPattern.STRIPES),
    Egg(0.73f, 0.85f, -15f, 0xFF8CC59A, 0xFFF0D060, EggPattern.DOTS),
    Egg(0.83f, 1.1f, 13f, 0xFFEC8FA6, 0xFFF6EFD9, EggPattern.ZIGZAG),
)

/** Ei mit 32 dp Breite und 42 dp Höhe, das unten auf dem Nullpunkt steht. */
private val EggPath = Path().apply {
    moveTo(0f, 0f)
    cubicTo(-11f, 0f, -16f, -8f, -16f, -16f)
    cubicTo(-16f, -28f, -8f, -42f, 0f, -42f)
    cubicTo(8f, -42f, 16f, -28f, 16f, -16f)
    cubicTo(16f, -8f, 11f, 0f, 0f, 0f)
    close()
}

private val ZigzagPath = Path().apply {
    moveTo(-20f, -16f)
    for (step in 1..8) lineTo(-20f + step * 5f, if (step % 2 == 1) -23f else -16f)
}

/** Bemalte Eier, die im Gras liegen und ab und zu ein wenig wackeln. */
internal fun DrawScope.drawEasterEggs(palette: SeasonPalette, ground: Float, seconds: Float) {
    val grass = palette.muted(0xFF6FA45C)
    Eggs.forEachIndexed { index, egg ->
        val x = egg.x * widthInDp
        val wobble = 3f * sin(seconds * 1.3f + index * 2f)
        drawAt(x = x, y = ground + 2f, scale = egg.size, degrees = egg.tilt + wobble) {
            drawPath(EggPath, palette.muted(egg.color))
            clipPath(EggPath) { drawPattern(egg.pattern, palette.muted(egg.accent)) }
        }
        drawAt(x = x, y = ground + 4f) {
            for (blade in -5..5) {
                val height = 11f + 5f * ((blade * blade + index) % 3)
                val lean = blade * 1.1f + sin(seconds + blade + index)
                drawLine(
                    color = grass,
                    start = Offset(blade * 4.5f, 0f),
                    end = Offset(blade * 4.5f + lean, -height),
                    strokeWidth = 2f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

private fun DrawScope.drawPattern(pattern: EggPattern, color: Color) {
    when (pattern) {
        EggPattern.STRIPES -> for (y in listOf(-33f, -23f, -13f)) {
            drawRect(color, topLeft = Offset(-20f, y), size = Size(40f, 4.5f))
        }

        EggPattern.DOTS -> for (row in 0..3) {
            for (column in -2..2) {
                val shift = if (row % 2 == 0) 0f else 5f
                drawCircle(color, radius = 2.2f, center = Offset(column * 10f + shift, -8f - row * 9f))
            }
        }

        EggPattern.ZIGZAG -> {
            drawPath(ZigzagPath, color, style = Stroke(width = 3f, join = StrokeJoin.Round))
            drawRect(color, topLeft = Offset(-20f, -31f), size = Size(40f, 2.5f))
            drawRect(color, topLeft = Offset(-20f, -11f), size = Size(40f, 2.5f))
        }
    }
}
