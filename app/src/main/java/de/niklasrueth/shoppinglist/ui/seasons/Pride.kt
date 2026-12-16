package de.niklasrueth.shoppinglist.ui.seasons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Die sechs Streifen der Regenbogenfahne, von oben nach unten. */
private val RainbowColors = listOf(0xFFE5383B, 0xFFF58A2C, 0xFFF7D038, 0xFF3FA55B, 0xFF3B6FD4, 0xFF8A45B5)

/** Streifen der Flaggen auf den Herzen, von oben nach unten. Doppelte Farben ergeben breitere Streifen. */
private val HeartFlags = listOf(
    RainbowColors,
    // Lesbisch
    listOf(0xFFD52D00, 0xFFFF9A56, 0xFFFFFFFF, 0xFFD362A4, 0xFFA30262),
    // Bisexuell
    listOf(0xFFD60270, 0xFFD60270, 0xFF9B4F96, 0xFF0038A8, 0xFF0038A8),
    // Trans
    listOf(0xFF5BCEFA, 0xFFF5A9B8, 0xFFFFFFFF, 0xFFF5A9B8, 0xFF5BCEFA),
    // Schwul
    listOf(0xFF078D70, 0xFF98E8C1, 0xFFFFFFFF, 0xFF7BADE2, 0xFF3D1A78),
    // Pansexuell
    listOf(0xFFFF218C, 0xFFFFD800, 0xFF21B1FF),
    // Nichtbinär
    listOf(0xFFFCF434, 0xFFFFFFFF, 0xFF9C59D1, 0xFF2C2C2C),
    // Asexuell
    listOf(0xFF000000, 0xFFA3A3A3, 0xFFFFFFFF, 0xFF800080),
    // Genderfluid
    listOf(0xFFFF75A2, 0xFFFFFFFF, 0xFFBE18D6, 0xFF000000, 0xFF333EBD),
    // Aromantisch
    listOf(0xFF3DA542, 0xFFA7D379, 0xFFFFFFFF, 0xFFA9A9A9, 0xFF000000),
    // Genderqueer
    listOf(0xFFB57EDC, 0xFFFFFFFF, 0xFF4A8123),
    // Agender
    listOf(0xFF000000, 0xFFBCC4C7, 0xFFFFFFFF, 0xFFB7F684, 0xFFFFFFFF, 0xFFBCC4C7, 0xFF000000),
)

private const val HEART_TOP = -8.2f
private const val HEART_BOTTOM = 7f

/** So weit außerhalb der Seite tauchen die Herzen auf und verschwinden wieder. */
private const val HEART_MARGIN = 20f

/** Maße des Menü-Symbols in dp. */
private const val ICON_SIZE = 24
private const val ICON_LINE_WIDTH = 18f
private const val ICON_LINE_DISTANCE = 2.7f
private const val ICON_WAVE_STEPS = 10

/** Maße in dp, jedes Herz behält seine Flagge und Bahn. */
private class Heart(index: Int, val flag: List<Long>, random: Random) {
    val x = (index + 0.2f + 0.6f * random.nextFloat()) / HeartFlags.size
    val start = random.nextFloat()
    val size = 1.4f + 0.6f * random.nextFloat()
    val speed = 12f + 12f * random.nextFloat()
    val phase = 2 * PI.toFloat() * random.nextFloat()
}

private val Hearts = Random(6).let { random -> HeartFlags.mapIndexed { index, flag -> Heart(index, flag, random) } }

/** Herz mit 16 dp Breite um den Nullpunkt, oben und unten begrenzt durch [HEART_TOP] und [HEART_BOTTOM]. */
private val HeartPath = Path().apply {
    moveTo(0f, 7f)
    cubicTo(-12f, -1f, -8f, -9f, -3.5f, -8f)
    cubicTo(-1.5f, -7.6f, -0.5f, -6f, 0f, -4.5f)
    cubicTo(0.5f, -6f, 1.5f, -7.6f, 3.5f, -8f)
    cubicTo(8f, -9f, 12f, -1f, 0f, 7f)
    close()
}

/** Herzen mit den Flaggen der Community, die langsam aufsteigen und nach oben hin verblassen. */
internal fun DrawScope.drawHearts(palette: SeasonPalette, seconds: Float) {
    val riseHeight = size.height / density + 2 * HEART_MARGIN
    Hearts.forEach { heart ->
        val risen = (heart.start * riseHeight + heart.speed * seconds) % riseHeight
        val swing = sin(seconds * 0.7f + heart.phase)
        drawAt(
            x = heart.x * widthInDp + 8f * swing,
            y = riseHeight - HEART_MARGIN - risen,
            scale = heart.size,
            degrees = 10f * swing,
        ) {
            drawHeart(palette, heart.flag, fade = 0.3f + 0.6f * risen / riseHeight)
        }
    }
}

private fun DrawScope.drawHeart(palette: SeasonPalette, flag: List<Long>, fade: Float) {
    val stripeHeight = (HEART_BOTTOM - HEART_TOP) / flag.size
    clipPath(HeartPath) {
        flag.forEachIndexed { stripe, color ->
            // Jeder Streifen reicht bis unten, der nächste deckt ihn ab: So scheint keine Fuge durch
            val top = HEART_TOP + stripe * stripeHeight
            drawRect(palette.muted(color, fade), Offset(-10f, top), Size(20f, HEART_BOTTOM - top))
        }
    }
    // Der Rand hält weiße und schwarze Streifen auf hellem und dunklem Hintergrund zusammen
    drawPath(HeartPath, palette.muted(0xFF8C8C8C, fade), style = Stroke(width = 0.6f))
}

/** Das Menü-Symbol als wehende Regenbogenfahne: sechs farbige Linien statt der üblichen drei. */
@Composable
internal fun PrideMenuIcon(contentDescription: String, isMoving: Boolean) {
    val seconds by rememberSeconds(isMoving)
    Canvas(modifier = Modifier.size(ICON_SIZE.dp), contentDescription = contentDescription) {
        drawAt(x = ICON_SIZE / 2f, y = ICON_SIZE / 2f) {
            RainbowColors.forEachIndexed { index, color ->
                val y = (index - (RainbowColors.size - 1) / 2f) * ICON_LINE_DISTANCE
                drawPath(
                    path = wavePath(y, phase = seconds * 2.6f),
                    color = Color(color),
                    style = Stroke(width = 2.1f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}

/** Waagerechte Linie um den Nullpunkt, die sich nach rechts hin stärker wellt. */
private fun wavePath(y: Float, phase: Float) = Path().apply {
    for (step in 0..ICON_WAVE_STEPS) {
        val part = step.toFloat() / ICON_WAVE_STEPS
        val lineX = ICON_LINE_WIDTH * (part - 0.5f)
        val lineY = y + (0.4f + 1.1f * part) * sin(phase - part * 5f)
        if (step == 0) moveTo(lineX, lineY) else lineTo(lineX, lineY)
    }
}
