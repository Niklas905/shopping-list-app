package de.niklasrueth.shoppinglist.ui.seasons

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin

private enum class Blossom { DAISY, TULIP }

/** @param x Stelle auf der Breite, von 0 bis 1 */
private class Flower(val x: Float, val height: Float, val color: Long, val blossom: Blossom, val size: Float = 1f)

private val Flowers = listOf(
    Flower(0.13f, 62f, 0xFFE8799A, Blossom.TULIP),
    Flower(0.20f, 96f, 0xFFF4F1E6, Blossom.DAISY, 1.1f),
    Flower(0.27f, 48f, 0xFFF0B84A, Blossom.TULIP, 0.9f),
    Flower(0.36f, 74f, 0xFFB08BE0, Blossom.DAISY, 0.9f),
    Flower(0.48f, 40f, 0xFFF4F1E6, Blossom.DAISY, 0.75f),
    Flower(0.58f, 66f, 0xFFE0606A, Blossom.TULIP),
    Flower(0.67f, 104f, 0xFFF0A6C0, Blossom.DAISY, 1.15f),
    Flower(0.75f, 54f, 0xFFB08BE0, Blossom.TULIP, 0.9f),
    Flower(0.84f, 80f, 0xFFF0C85A, Blossom.DAISY),
)

private const val BLOOM_SECONDS = 1.6f

private val TulipPath = Path().apply {
    moveTo(0f, 3f)
    cubicTo(-12f, 3f, -11f, -10f, -9f, -18f)
    lineTo(-4f, -12f)
    lineTo(0f, -20f)
    lineTo(4f, -12f)
    lineTo(9f, -18f)
    cubicTo(11f, -10f, 12f, 3f, 0f, 3f)
    close()
}

/** Blumen, die nacheinander aufblühen und sich danach leicht wiegen. */
internal fun DrawScope.drawFlowers(palette: SeasonPalette, ground: Float, seconds: Float) {
    val green = palette.muted(0xFF6FA45C)
    val yellow = palette.muted(0xFFE9B23C)
    Flowers.forEachIndexed { index, flower ->
        val progress = ((seconds - index * 0.12f) / BLOOM_SECONDS).coerceIn(0f, 1f)
        val bloom = 1f - (1f - progress) * (1f - progress)
        val height = flower.height * (0.5f + 0.5f * bloom)
        val lean = sin(seconds * 0.9f + index * 1.7f) * flower.height * 0.06f
        val color = if (palette.isLight && flower.color == 0xFFF4F1E6) 0xFFFFFFFF else flower.color

        drawAt(x = flower.x * widthInDp, y = ground) {
            val stem = Path().apply {
                moveTo(0f, 4f)
                quadraticTo(0f, -height * 0.6f, lean, -height)
            }
            drawPath(stem, green, style = Stroke(width = 2.2f, cap = StrokeCap.Round))
            rotate(degrees = -38f, pivot = Offset.Zero) { drawOval(green, Offset(-3f, -24f), Size(6f, 24f)) }
            rotate(degrees = 34f, pivot = Offset.Zero) { drawOval(green, Offset(-3f, -20f), Size(6f, 20f)) }
        }
        drawAt(
            x = flower.x * widthInDp + lean,
            y = ground - height,
            scale = flower.size * bloom,
            degrees = lean * 2f,
        ) {
            when (flower.blossom) {
                Blossom.TULIP -> drawPath(TulipPath, palette.muted(color))
                Blossom.DAISY -> {
                    repeat(8) { petal ->
                        rotate(degrees = petal * 45f, pivot = Offset.Zero) {
                            drawOval(palette.muted(color), Offset(-3.4f, -15f), Size(6.8f, 13f))
                        }
                    }
                    drawCircle(yellow, radius = 4.6f, center = Offset.Zero)
                }
            }
        }
    }
}
