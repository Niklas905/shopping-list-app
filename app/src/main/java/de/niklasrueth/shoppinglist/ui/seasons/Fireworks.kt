package de.niklasrueth.shoppinglist.ui.seasons

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** So viele Raketen sind gleichzeitig unterwegs, jede startet nach [ROCKET_SECONDS] neu an anderer Stelle. */
private const val ROCKET_COUNT = 3
private const val ROCKET_SECONDS = 4.8f
private const val RISE_SECONDS = 1.3f
private const val BURST_SECONDS = 2.4f

private val FireworkColors = listOf(0xFFF2C14E, 0xFFE8606A, 0xFF5FA8E8, 0xFF6CC58A, 0xFFB58AF0, 0xFFF08A4B)

/** Raketen, die versetzt aufsteigen und oben auseinanderstieben. */
internal fun DrawScope.drawFireworks(palette: SeasonPalette, seconds: Float) {
    repeat(ROCKET_COUNT) { index ->
        val time = seconds + index * ROCKET_SECONDS / ROCKET_COUNT
        val launch = (time / ROCKET_SECONDS).toInt()
        // Gleicher Startwert, gleiche Rakete: So bleibt sie von Bild zu Bild dieselbe
        drawRocket(palette, Random(launch * ROCKET_COUNT + index), time % ROCKET_SECONDS)
    }
}

private fun DrawScope.drawRocket(palette: SeasonPalette, random: Random, time: Float) {
    val height = size.height / density
    val x = widthInDp * (0.15f + 0.7f * random.nextFloat())
    val top = height * (0.1f + 0.35f * random.nextFloat())
    val drift = 30f * (random.nextFloat() - 0.5f)
    val radius = 60f + 40f * random.nextFloat()
    val color = palette.muted(FireworkColors.random(random))
    val accent = palette.muted(FireworkColors.random(random))

    if (time < RISE_SECONDS) {
        val progress = time / RISE_SECONDS
        fun positionAt(part: Float): Offset {
            val remaining = (1f - part) * (1f - part)
            return Offset(x - drift * remaining, top + (height - top) * remaining)
        }
        drawAt(x = 0f, y = 0f) {
            drawLine(
                color = accent,
                start = positionAt((progress - 0.06f).coerceAtLeast(0f)),
                end = positionAt(progress),
                strokeWidth = 2f,
                cap = StrokeCap.Round,
                alpha = 0.7f,
            )
        }
        return
    }

    val progress = (time - RISE_SECONDS) / BURST_SECONDS
    if (progress < 1f) {
        drawAt(x = x, y = top) {
            drawBurst(color, radius, sparks = 26, progress = progress)
            drawBurst(accent, radius * 0.55f, sparks = 14, progress = progress)
        }
    }
}

/** Funken, die schnell nach außen schießen, langsamer werden, absinken und verglühen. */
private fun DrawScope.drawBurst(color: Color, radius: Float, sparks: Int, progress: Float) {
    fun spread(part: Float) = 1f - (1f - part) * (1f - part) * (1f - part)
    val outer = radius * spread(progress)
    val inner = radius * spread((progress - 0.1f).coerceAtLeast(0f))
    val drop = 34f * progress * progress
    repeat(sparks) { spark ->
        val angle = 2 * PI.toFloat() * spark / sparks
        // Abwechselnd kurze und lange Strahlen wirken lebendiger als ein glatter Kreis
        val reach = if (spark % 2 == 0) 1f else 0.82f
        val direction = Offset(cos(angle), sin(angle)) * reach
        drawLine(
            color = color,
            start = direction * inner + Offset(0f, drop * 0.8f),
            end = direction * outer + Offset(0f, drop),
            strokeWidth = 2.2f * (1f - 0.5f * progress),
            cap = StrokeCap.Round,
            alpha = 1f - progress * progress,
        )
    }
}
