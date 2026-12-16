package de.niklasrueth.shoppinglist.ui.seasons

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import de.niklasrueth.shoppinglist.model.Season

/**
 * Zeichnet die Motive der laufenden Saisons hinter die Einkaufsliste.
 *
 * @param isMoving hält die Bewegung an, solange die Einkaufsliste verdeckt ist
 * @param groundHeight Abstand vom unteren Rand, auf dem stehende Motive wie Blumen und Kürbisse aufsetzen
 * @param isGroundFree ob unten Platz ist; sonst tauchen die stehenden Motive ab, bis die Liste ganz nach unten gescrollt ist
 */
@Composable
internal fun SeasonalBackground(
    seasons: List<Season>,
    isMoving: Boolean,
    groundHeight: () -> Dp,
    isGroundFree: Boolean,
) {
    val snowflakes = remember { createSnowflakes() }
    val palette = SeasonPalette(MaterialTheme.colorScheme.background)
    val seconds by rememberSeconds(isMoving)
    val sinking by animateFloatAsState(if (isGroundFree) 0f else 1f, tween(SINK_MILLIS), label = "sinking")

    Canvas(modifier = Modifier.fillMaxSize()) {
        val ground = (size.height - groundHeight().toPx()) / density
        seasons.forEach { season ->
            when (season) {
                Season.NEW_YEAR -> drawFireworks(palette, seconds)
                Season.SPRING -> aboveGround(ground, sinking) { drawFlowers(palette, it, seconds) }
                Season.EASTER -> aboveGround(ground, sinking) { drawEasterEggs(palette, it, seconds) }
                Season.PRIDE -> drawHearts(palette, seconds)
                Season.HALLOWEEN -> {
                    drawSpiderWebs(palette)
                    aboveGround(ground, sinking) { drawPumpkins(palette, it, seconds) }
                }

                Season.WINTER -> drawSnowfall(palette, snowflakes, seconds)
                Season.CHRISTMAS -> drawSantaSleigh(palette, seconds)
            }
        }
    }
}

private const val SINK_MILLIS = 450

/** Höher ist kein stehendes Motiv, so tief müssen sie zum Abtauchen sinken. */
private const val MAX_MOTIF_HEIGHT = 135f

/** Zeichnet stehende Motive nur oberhalb des Bodens und lässt sie mit steigendem [sinking] darin verschwinden. */
private inline fun DrawScope.aboveGround(ground: Float, sinking: Float, draw: DrawScope.(ground: Float) -> Unit) {
    if (sinking == 1f) return
    clipRect(bottom = (ground + 4f) * density) { draw(ground + sinking * MAX_MOTIF_HEIGHT) }
}

/** Dämpft die Farben der Motive, damit sie hinter der Liste zurücktreten. */
internal class SeasonPalette(private val background: Color) {
    val isLight = background.luminance() > 0.5f

    /** @param fade wie weit die Farbe im Hintergrund aufgeht, von 0 bis 1 */
    fun muted(color: Color, fade: Float = 0.3f): Color = lerp(color, background, fade)
    fun muted(argb: Long, fade: Float = 0.3f): Color = muted(Color(argb), fade)
}

/** Standbild für alle, die Animationen in Android abgeschaltet haben: Blumen blühen, der Schlitten ist zu sehen. */
private const val STILL_SECONDS = 7f

/** Läuft, solange [isRunning] gilt, und macht nach einer Pause an derselben Stelle weiter. */
@Composable
internal fun rememberSeconds(isRunning: Boolean): FloatState {
    val seconds = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isRunning) {
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) {
            seconds.floatValue = STILL_SECONDS
            return@LaunchedEffect
        }
        if (!isRunning) return@LaunchedEffect
        var lastFrame = withFrameNanos { it }
        while (true) {
            withFrameNanos { frame ->
                seconds.floatValue += (frame - lastFrame) / 1_000_000_000f
                lastFrame = frame
            }
        }
    }
    return seconds
}

/** Breite der Zeichenfläche in dp. */
internal val DrawScope.widthInDp: Float get() = size.width / density

/** Zeichnet ein Motiv mit seinem Nullpunkt an die Stelle ([x], [y]). Alle Maße darin sind dp. */
internal inline fun DrawScope.drawAt(
    x: Float,
    y: Float,
    scale: Float = 1f,
    degrees: Float = 0f,
    block: DrawScope.() -> Unit,
) {
    val pixels = density
    withTransform(
        transformBlock = {
            translate(x * pixels, y * pixels)
            rotate(degrees, Offset.Zero)
            scale(scale * pixels, scale * pixels, Offset.Zero)
        },
        drawBlock = block,
    )
}
