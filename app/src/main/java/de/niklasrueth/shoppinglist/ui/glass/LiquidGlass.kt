package de.niklasrueth.shoppinglist.ui.glass

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Wölbt den Hintergrund am Rand wie eine Linse, tönt ihn für lesbaren Text
 * und setzt eine feine Lichtkante.
 */
private const val GLASS_SHADER = """
uniform shader content;
uniform float2 size;
uniform float radius;
uniform float depth;
uniform float bend;
uniform float rim;
uniform float isLight;

float roundedBox(float2 p, float2 halfSize) {
    float2 q = abs(p) - halfSize + radius;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - radius;
}

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 p = coord - halfSize;
    float d = roundedBox(p, halfSize);
    float2 gradient = float2(
        roundedBox(p + float2(1.0, 0.0), halfSize) - roundedBox(p - float2(1.0, 0.0), halfSize),
        roundedBox(p + float2(0.0, 1.0), halfSize) - roundedBox(p - float2(0.0, 1.0), halfSize)
    );
    float2 normal = gradient / max(length(gradient), 0.001);

    float t = clamp(1.0 + d / depth, 0.0, 1.0);
    float lens = 1.0 - sqrt(1.0 - t * t);
    float3 color = content.eval(coord - normal * lens * bend).rgb;

    float3 tint = mix(float3(0.15, 0.15, 0.16), float3(1.0, 1.0, 1.0), isLight);
    color = mix(color, tint, mix(0.58, 0.66, isLight));
    color += mix(0.03, -0.05, isLight) * t * t;

    float facing = dot(normal, normalize(float2(-0.45, -0.9)));
    float light = 0.10 + 0.34 * pow(max(facing, 0.0), 2.0) + 0.16 * pow(max(-facing, 0.0), 2.0);
    // Auf hellem Grund zeichnet Schatten statt Licht die Kante
    light = mix(light, -0.20 + 0.12 * max(facing, 0.0), isLight);
    color += light * smoothstep(-rim, -rim * 0.3, d);

    return half4(half3(clamp(color, 0.0, 1.0)), 1.0);
}
"""

/**
 * Der Inhalt, der hinter den Glasflächen liegt.
 *
 * @param contentVersion liest den Zustand, bei dessen Änderung das Glas neu gezeichnet werden muss
 * (z. B. das Layout der scrollenden Liste).
 */
@Stable
class GlassBackdrop(
    internal val layer: GraphicsLayer,
    internal val contentVersion: () -> Any?,
) {
    internal var position by mutableStateOf(Offset.Zero)
}

@Composable
fun rememberGlassBackdrop(contentVersion: () -> Any?): GlassBackdrop {
    val layer = rememberGraphicsLayer()
    return remember(layer) { GlassBackdrop(layer, contentVersion) }
}

/** Markiert den Inhalt, der durch das Glas zu sehen ist. Das Glas selbst darf nicht darin liegen. */
fun Modifier.glassBackdrop(backdrop: GlassBackdrop): Modifier = this
    .onGloballyPositioned { backdrop.position = it.positionInRoot() }
    .drawWithContent {
        backdrop.layer.record { this@drawWithContent.drawContent() }
        drawLayer(backdrop.layer)
    }

@Composable
fun Modifier.liquidGlass(backdrop: GlassBackdrop, cornerRadius: Dp): Modifier {
    val glassLayer = rememberGraphicsLayer()
    val shader = remember { RuntimeShader(GLASS_SHADER) }
    var position by remember { mutableStateOf(Offset.Zero) }
    val shape = RoundedCornerShape(cornerRadius)
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

    return this
        .onGloballyPositioned { position = it.positionInRoot() }
        .shadow(elevation = if (isLight) 4.dp else 10.dp, shape = shape, clip = false)
        .clip(shape)
        .drawBehind {
            backdrop.contentVersion()
            val offset = backdrop.position - position

            shader.setFloatUniform("size", size.width, size.height)
            shader.setFloatUniform("radius", minOf(cornerRadius.toPx(), size.minDimension / 2f))
            shader.setFloatUniform("depth", 16.dp.toPx())
            shader.setFloatUniform("bend", 26.dp.toPx())
            shader.setFloatUniform("rim", 1.2.dp.toPx())
            shader.setFloatUniform("isLight", if (isLight) 1f else 0f)
            val blur = RenderEffect.createBlurEffect(9.dp.toPx(), 9.dp.toPx(), Shader.TileMode.CLAMP)
            glassLayer.renderEffect = RenderEffect.createChainEffect(
                RenderEffect.createRuntimeShaderEffect(shader, "content"),
                blur,
            ).asComposeRenderEffect()

            glassLayer.record {
                translate(offset.x, offset.y) { drawLayer(backdrop.layer) }
            }
            drawLayer(glassLayer)
        }
}
