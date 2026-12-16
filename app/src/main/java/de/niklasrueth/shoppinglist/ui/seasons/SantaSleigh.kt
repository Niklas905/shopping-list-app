package de.niklasrueth.shoppinglist.ui.seasons

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.sin

private const val FLIGHT_SECONDS = 14f
private const val PAUSE_SECONDS = 8f
private const val REINDEER_COUNT = 4
private const val REINDEER_DISTANCE = 27f

/** Länge des Gespanns vor und hinter dem Nullpunkt, der in der Mitte des Schlittens liegt. */
private const val TEAM_LENGTH = 150f
private const val SLEIGH_LENGTH = 25f

private val SleighPath = Path().apply {
    moveTo(-17f, -11f)
    cubicTo(-14f, -5f, -16f, 5f, -8f, 5f)
    lineTo(8f, 5f)
    cubicTo(14f, 5f, 17f, 0f, 15f, -7f)
    cubicTo(12f, -2f, 8f, -2f, 4f, -2f)
    lineTo(-6f, -2f)
    cubicTo(-10f, -2f, -10f, -7f, -12f, -11f)
    close()
}

private val RunnerPath = Path().apply {
    moveTo(-16f, 10f)
    lineTo(12f, 10f)
    cubicTo(18f, 10f, 20f, 5f, 17f, 2f)
    moveTo(-8f, 5f)
    lineTo(-8f, 10f)
    moveTo(7f, 5f)
    lineTo(7f, 10f)
}

private val HatPath = Path().apply {
    moveTo(-0.5f, -15f)
    lineTo(6.5f, -15f)
    quadraticTo(4f, -22f, -4f, -20f)
    close()
}

/** Der Weihnachtsmann fliegt von links nach rechts oben über die Seite und kommt nach einer Pause wieder. */
internal fun DrawScope.drawSantaSleigh(palette: SeasonPalette, seconds: Float) {
    val progress = (seconds % (FLIGHT_SECONDS + PAUSE_SECONDS)) / FLIGHT_SECONDS
    if (progress > 1f) return

    val start = -TEAM_LENGTH
    val end = widthInDp + SLEIGH_LENGTH
    val height = size.height / density
    drawAt(
        x = start + (end - start) * progress,
        y = height * (0.22f - 0.15f * progress) + 4f * sin(seconds * 1.6f),
        degrees = -9f,
    ) {
        val reins = palette.muted(0xFFB9975B)
        drawLine(reins, Offset(6f, -7f), Offset(REINDEER_COUNT * REINDEER_DISTANCE + 8f, -2f), strokeWidth = 0.9f)
        drawSleigh(palette)
        for (index in 1..REINDEER_COUNT) {
            val step = seconds * 7f + index * 1.3f
            drawReindeer(
                palette = palette,
                origin = Offset(6f + index * REINDEER_DISTANCE, 1.4f * sin(step)),
                stride = sin(step),
                hasRedNose = index == REINDEER_COUNT,
            )
        }
    }
}

private fun DrawScope.drawSleigh(palette: SeasonPalette) {
    val red = palette.muted(0xFFD2362F)
    val white = palette.muted(if (palette.isLight) 0xFFFFFFFF else 0xFFF4F0EA)
    // Sack mit Geschenken
    drawCircle(palette.muted(0xFF8E6B45), radius = 7.5f, center = Offset(-7f, -8f))
    drawCircle(palette.muted(0xFF8E6B45), radius = 2.4f, center = Offset(-9f, -16f))
    // Weihnachtsmann
    drawCircle(red, radius = 6f, center = Offset(3f, -5f))
    drawLine(red, Offset(4f, -7f), Offset(9f, -6f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawCircle(palette.muted(0xFFE8B898), radius = 3.4f, center = Offset(3.5f, -13f))
    drawCircle(white, radius = 3f, center = Offset(4.4f, -10.4f))
    drawPath(HatPath, red)
    drawLine(white, Offset(-0.2f, -15f), Offset(6.4f, -15f), strokeWidth = 1.8f, cap = StrokeCap.Round)
    drawCircle(white, radius = 1.6f, center = Offset(-4f, -19.6f))
    // Schlitten
    drawPath(RunnerPath, palette.muted(0xFFD9B45A), style = Stroke(width = 1.6f, cap = StrokeCap.Round))
    drawPath(SleighPath, palette.muted(0xFFA82A2A))
}

/** @param stride Stellung der Beine, von -1 (angezogen) bis 1 (gestreckt) */
private fun DrawScope.drawReindeer(palette: SeasonPalette, origin: Offset, stride: Float, hasRedNose: Boolean) {
    val fur = palette.muted(0xFFA47B55)
    val antlers = palette.muted(0xFFC9AE86)
    fun line(color: Color, x1: Float, y1: Float, x2: Float, y2: Float, width: Float) =
        drawLine(color, origin + Offset(x1, y1), origin + Offset(x2, y2), width, StrokeCap.Round)

    fun leg(hip: Float, reach: Float) {
        val kneeX = hip + reach * 0.6f
        line(fur, hip, 1f, kneeX, 6f, 2f)
        line(fur, kneeX, 6f, kneeX + reach * 0.7f - 1f, 10.5f, 1.5f)
    }
    leg(hip = 5.5f, reach = 3f + 3f * stride)
    leg(hip = 4f, reach = 2f - 2f * stride)
    leg(hip = -5f, reach = -2f - 3f * stride)
    leg(hip = -6.5f, reach = -2f + 2f * stride)

    line(antlers, 10.5f, -9f, 8.5f, -15.5f, 1f)
    line(antlers, 9.6f, -12f, 12f, -15f, 1f)
    line(antlers, 12f, -9f, 14f, -14.5f, 1f)
    drawOval(fur, origin + Offset(-9f, -4.5f), Size(18f, 8.5f))
    line(fur, 6.5f, -1.5f, 11f, -8f, 4f)
    line(fur, 11f, -8f, 15f, -6.5f, 3.4f)
    line(fur, -8.5f, -2f, -10.5f, -4f, 2f)
    if (hasRedNose) drawCircle(Color(0xFFFF4B3E), radius = 1.6f, center = origin + Offset(16.8f, -6.4f))
}
