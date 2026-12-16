package de.niklasrueth.shoppinglist.ui.seasons

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private const val SNOWFLAKE_COUNT = 45

/** Maße in dp. Große Flocken wirken näher: Sie fallen schneller und sind deutlicher zu sehen. */
internal class Snowflake(random: Random) {
    private val closeness = random.nextFloat()
    val x = random.nextFloat()
    val startY = random.nextFloat()
    val radius = 1f + 1.6f * closeness
    val speed = 14f + 22f * closeness
    val alpha = 0.2f + 0.35f * closeness
    val sway = 6f + 10f * random.nextFloat()
    val swaySeconds = 5f + 5f * random.nextFloat()
    val swayOffset = random.nextFloat()
}

internal fun createSnowflakes(): List<Snowflake> = List(SNOWFLAKE_COUNT) { Snowflake(Random) }

internal fun DrawScope.drawSnowfall(palette: SeasonPalette, snowflakes: List<Snowflake>, seconds: Float) {
    // Weiß wäre auf dem hellen Hintergrund nicht zu sehen
    val color = if (palette.isLight) Color(0xFF7F97B5) else Color.White
    snowflakes.forEach { flake ->
        val radius = flake.radius.dp.toPx()
        val fallHeight = size.height + 2 * radius
        val y = (flake.startY * fallHeight + flake.speed.dp.toPx() * seconds) % fallHeight - radius
        val swing = sin(2 * PI.toFloat() * (seconds / flake.swaySeconds + flake.swayOffset))
        drawCircle(
            color = color,
            radius = radius,
            center = Offset(flake.x * size.width + flake.sway.dp.toPx() * swing, y),
            alpha = flake.alpha,
        )
    }
}
