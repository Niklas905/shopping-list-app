package de.niklasrueth.shoppinglist.ui.seasons

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** @param x Stelle auf der Breite, von 0 bis 1 */
private class Pumpkin(val x: Float, val size: Float, val tilt: Float)

private val Pumpkins = listOf(
    Pumpkin(0.30f, 0.65f, 5f),
    Pumpkin(0.18f, 1.15f, -3f),
    Pumpkin(0.69f, 0.55f, -6f),
    Pumpkin(0.81f, 0.95f, 4f),
)

private val StemPath = Path().apply {
    moveTo(0f, -42f)
    quadraticTo(0f, -50f, 6f, -53f)
}

/** Augen, Nase und Grinsen. */
private val FacePath = Path().apply {
    for (side in listOf(-1f, 1f)) {
        moveTo(side * 16f, -25f)
        lineTo(side * 6f, -25f)
        lineTo(side * 10f, -34f)
        close()
    }
    moveTo(-3f, -20f)
    lineTo(3f, -20f)
    lineTo(0f, -25f)
    close()
    moveTo(-19f, -18f)
    lineTo(-11f, -14f)
    lineTo(-8f, -17f)
    lineTo(-4f, -12.5f)
    lineTo(4f, -12.5f)
    lineTo(8f, -17f)
    lineTo(11f, -14f)
    lineTo(19f, -18f)
    quadraticTo(13f, -6f, 4f, -5f)
    lineTo(1.5f, -8.5f)
    lineTo(-4f, -5f)
    quadraticTo(-13f, -6f, -19f, -18f)
    close()
}

/** Spinnweben in den oberen Ecken. */
internal fun DrawScope.drawSpiderWebs(palette: SeasonPalette) {
    val thread = if (palette.isLight) Color.Black.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.2f)
    drawWeb(cornerX = 0f, towards = 1f, radius = 105f, color = thread)
    drawWeb(cornerX = widthInDp, towards = -1f, radius = 150f, color = thread)
}

/** Kürbisse mit flackerndem Licht. */
internal fun DrawScope.drawPumpkins(palette: SeasonPalette, ground: Float, seconds: Float) {
    Pumpkins.forEachIndexed { index, pumpkin ->
        val flicker = 0.5f + 0.3f * sin(seconds * 3.1f + index * 2f) + 0.2f * sin(seconds * 7.3f + index)
        drawAt(x = pumpkin.x * widthInDp, y = ground + 3f, scale = pumpkin.size, degrees = pumpkin.tilt) {
            drawPumpkin(palette, light = flicker)
        }
    }
}

private fun DrawScope.drawPumpkin(palette: SeasonPalette, light: Float) {
    fun rib(x: Float, width: Float, height: Float, color: Long) = drawOval(
        color = palette.muted(color),
        topLeft = Offset(x - width / 2, -22f - height / 2),
        size = Size(width, height),
    )
    drawPath(StemPath, palette.muted(0xFF6E7F45), style = Stroke(width = 5f, cap = StrokeCap.Round))
    for (side in listOf(-1f, 1f)) rib(side * 19f, 26f, 38f, 0xFFB85A1C)
    for (side in listOf(-1f, 1f)) rib(side * 10f, 28f, 43f, 0xFFD06C22)
    rib(0f, 24f, 45f, 0xFFE27F2E)
    drawPath(FacePath, lerp(palette.muted(0xFFE8A030), Color(0xFFFFDF80), light.coerceIn(0f, 1f)))
}

/** Netz in einer oberen Ecke: Speichen und dazwischen durchhängende Fäden. */
private fun DrawScope.drawWeb(cornerX: Float, towards: Float, radius: Float, color: Color) {
    val spokes = 5
    val rings = 5
    fun point(spoke: Float, distance: Float): Offset {
        val angle = spoke / spokes * PI.toFloat() / 2
        return Offset(towards * distance * cos(angle), distance * sin(angle))
    }
    val web = Path().apply {
        for (spoke in 0..spokes) {
            val end = point(spoke.toFloat(), radius * if (spoke % 2 == 0) 1f else 0.9f)
            moveTo(0f, 0f)
            lineTo(end.x, end.y)
        }
        for (ring in 1..rings) {
            val distance = radius * 0.85f * ring / rings
            val start = point(0f, distance)
            moveTo(start.x, start.y)
            for (spoke in 1..spokes) {
                val sag = point(spoke - 0.5f, distance * 0.84f)
                val end = point(spoke.toFloat(), distance)
                quadraticTo(sag.x, sag.y, end.x, end.y)
            }
        }
    }
    drawAt(x = cornerX, y = 0f) { drawPath(web, color, style = Stroke(width = 1f)) }
}
