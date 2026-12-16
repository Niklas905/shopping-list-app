package de.niklasrueth.shoppinglist.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import de.niklasrueth.shoppinglist.model.Season
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** @param isMoving hält die Bewegung an, solange die Einkaufsliste verdeckt ist */
@Composable
internal fun SeasonalBackground(season: Season, isMoving: Boolean) {
    when (season) {
        Season.WINTER -> Snowfall(isMoving)
    }
}

private const val SNOWFLAKE_COUNT = 45

/** Maße in dp. Große Flocken wirken näher: Sie fallen schneller und sind deutlicher zu sehen. */
private class Snowflake(random: Random) {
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

@Composable
private fun Snowfall(isMoving: Boolean) {
    val snowflakes = remember { List(SNOWFLAKE_COUNT) { Snowflake(Random) } }
    var seconds by remember { mutableFloatStateOf(0f) }
    // Weiß wäre auf dem hellen Hintergrund nicht zu sehen
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val color = if (isLight) Color(0xFF7F97B5) else Color.White

    LaunchedEffect(isMoving) {
        // Wer Animationen in Android abschaltet, sieht ruhende Flocken
        val hasAnimations = coroutineContext[MotionDurationScale]?.scaleFactor != 0f
        if (!isMoving || !hasAnimations) return@LaunchedEffect
        var lastFrame = withFrameNanos { it }
        while (true) {
            withFrameNanos { frame ->
                seconds += (frame - lastFrame) / 1_000_000_000f
                lastFrame = frame
            }
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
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
}
