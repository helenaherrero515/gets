package com.imposter.party.ui.mascot

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.MascotBody
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

enum class SusMood { SUS, HAPPY, SHOCK, WINK }

/**
 * Sus, the Imposter mascot, rebuilt from docs/design/Sus.svg (120 × 120 viewBox) as three layers:
 * body, eyes and mouth. Each mood has its own idle animation:
 * - SUS: slow float, blinks, and glances left and right.
 * - HAPPY: bouncy hop with a little squash.
 * - SHOCK: jumps when it appears, then trembles.
 * - WINK: tilts and sways.
 * Switching mood gives a squash-and-stretch pop. [animated] = false, or Reduce motion on, draws it still.
 * Decorative: no content description.
 */
@Composable
fun Sus(
    modifier: Modifier = Modifier,
    mood: SusMood = SusMood.SUS,
    bodyColor: Color = MascotBody,
    size: Dp = 120.dp,
    animated: Boolean = true,
) {
    val body = remember(bodyColor) { bodyVector(bodyColor) }
    val eyes = remember(mood) { eyesVector(mood) }
    val mouth = remember(mood) { mouthVector(mood) }
    val still = !animated || LocalReducedMotion.current

    if (still) {
        Box(modifier.size(size).clearAndSetSemantics { }) {
            Image(body, null, Modifier.fillMaxSize())
            Image(eyes, null, Modifier.fillMaxSize())
            Image(mouth, null, Modifier.fillMaxSize())
        }
        return
    }

    // The looping phase is only ever read inside graphicsLayer blocks (draw phase), so the idle
    // animation never triggers recomposition.
    val t = rememberInfiniteTransition(label = "sus")
    val phaseState = t.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "phase")

    // Blink: eyes squash to a line for a moment every few seconds (not while winking).
    val blink = remember { Animatable(1f) }
    LaunchedEffect(mood) {
        blink.snapTo(1f) // a mood change can interrupt a blink half-way
        if (mood == SusMood.WINK) return@LaunchedEffect
        while (true) {
            delay(2400L + (size.value.toLong() * 7) % 900)
            blink.animateTo(0.1f, tween(70))
            blink.animateTo(1f, tween(110))
        }
    }

    // Side-eye glance for SUS.
    val glance = remember { Animatable(0f) }
    LaunchedEffect(mood) {
        glance.snapTo(0f)
        if (mood != SusMood.SUS) return@LaunchedEffect
        while (true) {
            delay(1800)
            glance.animateTo(-1f, tween(260, easing = FastOutSlowInEasing))
            delay(700)
            glance.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
            delay(600)
            glance.animateTo(0f, tween(260))
        }
    }

    // Mood change: squash-and-stretch pop; SHOCK also jumps.
    val pop = remember { Animatable(1f) }
    val jump = remember { Animatable(0f) }
    LaunchedEffect(mood) {
        launch {
            pop.snapTo(0.82f)
            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMediumLow))
        }
        if (mood == SusMood.SHOCK) {
            jump.snapTo(0f)
            jump.animateTo(0f, keyframes { durationMillis = 520; -0.16f at 160; 0.02f at 360 })
        }
    }

    val px = size.value
    Box(
        modifier
            .size(size)
            .clearAndSetSemantics { }
            .graphicsLayer {
                val phase = phaseState.value
                val wave = sin(phase * 2 * PI).toFloat()
                val bounce = kotlin.math.abs(sin(phase * 4 * PI).toFloat())
                val hop = if (mood == SusMood.HAPPY) -bounce * 0.07f else 0f
                val tremble = if (mood == SusMood.SHOCK) sin(phase * 40 * PI).toFloat() * 1.2f else 0f
                val tilt = when (mood) {
                    SusMood.WINK -> -7f + wave * 3f
                    SusMood.SUS -> wave * 1.5f
                    else -> 0f
                } + tremble
                val squash = if (mood == SusMood.HAPPY) 1f + bounce * 0.04f else 1f
                translationY = (wave * 0.025f + hop + jump.value) * px * density
                rotationZ = tilt
                scaleX = pop.value * squash
                scaleY = (2f - pop.value) * (2f - squash)
                transformOrigin = TransformOrigin(0.5f, 0.95f)
            },
    ) {
        Image(body, null, Modifier.fillMaxSize())
        Image(
            eyes,
            null,
            Modifier.fillMaxSize().graphicsLayer {
                scaleY = blink.value
                translationX = glance.value * px * density * 0.035f
                transformOrigin = TransformOrigin(0.5f, 57f / 120f)
            },
        )
        Image(mouth, null, Modifier.fillMaxSize())
    }
}

private val Ink = Color(0xFF1B1433)
private val White = Color.White
private val Amber = Color(0xFFFBBF24)
private val Blush = Color(0xFFF472B6)

private fun ellipse(cx: Float, cy: Float, rx: Float, ry: Float) =
    "M${cx - rx},$cy a$rx,$ry 0 1,0 ${2 * rx},0 a$rx,$ry 0 1,0 ${-2 * rx},0 Z"

private fun circle(cx: Float, cy: Float, r: Float) = ellipse(cx, cy, r, r)

private fun roundRect(x: Float, y: Float, w: Float, h: Float, r: Float) =
    "M${x + r},$y h${w - 2 * r} a$r,$r 0 0,1 $r,$r v${h - 2 * r} a$r,$r 0 0,1 ${-r},$r " +
        "h${-(w - 2 * r)} a$r,$r 0 0,1 ${-r},${-r} v${-(h - 2 * r)} a$r,$r 0 0,1 $r,${-r} Z"

private fun rect(x: Float, y: Float, w: Float, h: Float) = "M$x,$y h$w v$h h${-w} Z"

private fun ImageVector.Builder.fill(d: String, color: Color, alpha: Float = 1f) =
    addPath(pathData = PathParser().parsePathString(d).toNodes(), fill = SolidColor(color), fillAlpha = alpha)

private fun ImageVector.Builder.stroke(d: String, color: Color, width: Float) = addPath(
    pathData = PathParser().parsePathString(d).toNodes(),
    stroke = SolidColor(color),
    strokeLineWidth = width,
    strokeLineCap = StrokeCap.Round,
    strokeLineJoin = StrokeJoin.Round,
)

private fun layer(name: String, block: ImageVector.Builder.() -> Unit) =
    ImageVector.Builder(name, 120.dp, 120.dp, 120f, 120f).apply(block).build()

/** The body outline path, also used by the opening animation to draw Sus in. */
const val SusBodyPath =
    "M60 16 C88 16 102 38 102 64 L102 98 Q102 107 94 104 Q88 101 84 105 Q78 111 72 105 Q66 100 60 105 " +
        "Q54 111 48 105 Q42 100 36 105 Q30 111 26 104 Q18 107 18 98 L18 64 C18 38 32 16 60 16 Z"

internal fun bodyVector(body: Color) = layer("SusBody") {
    fill(ellipse(60f, 113f, 32f, 4.5f), Color.Black, 0.18f)
    fill(SusBodyPath, body)
    fill(
        "M102 64 L102 98 Q102 107 94 104 Q88 101 84 105 Q78 111 72 105 Q80 96 86 80 Q92 60 86 30 Q102 42 102 64 Z",
        Color.Black, 0.16f,
    )
    addGroup(rotate = -35f, pivotX = 38f, pivotY = 38f)
    fill(ellipse(38f, 38f, 9f, 5f), White, 0.35f)
    clearGroup()
    addGroup(rotate = -9f, pivotX = 60f, pivotY = 20f) // hat
    fill("M38 22 Q39 3 60 5 Q81 3 82 22 Z", Ink)
    fill(rect(38.5f, 15f, 43f, 6f), Amber)
    fill(ellipse(60f, 22.5f, 35f, 6f), Ink)
    clearGroup()
    fill("M98 50 L112 43 L109 52 L113 60 L98 58 Z", Ink) // mask tail
    fill(roundRect(19f, 44f, 82f, 25f, 12.5f), Ink) // mask
    fill(ellipse(32f, 80f, 6f, 3.5f), Blush, 0.6f)
    fill(ellipse(88f, 80f, 6f, 3.5f), Blush, 0.6f)
}

internal fun eyesVector(mood: SusMood) = layer("SusEyes") {
    when (mood) {
        SusMood.SUS -> {
            fill(ellipse(44f, 57f, 9f, 8f), White)
            fill(ellipse(76f, 57f, 9f, 8f), White)
            fill(circle(49f, 59f, 4.2f), Ink)
            fill(circle(81f, 59f, 4.2f), Ink)
            fill(rect(34f, 47f, 21f, 6f), Ink)
            fill(rect(66f, 47f, 21f, 6f), Ink)
        }
        SusMood.HAPPY -> {
            stroke("M37 60 Q44 50 51 60", White, 4.5f)
            stroke("M69 60 Q76 50 83 60", White, 4.5f)
        }
        SusMood.SHOCK -> {
            fill(circle(44f, 56f, 10f), White)
            fill(circle(76f, 56f, 10f), White)
            fill(circle(44f, 56f, 3.6f), Ink)
            fill(circle(76f, 56f, 3.6f), Ink)
        }
        SusMood.WINK -> {
            stroke("M37 58 Q44 52 51 58", White, 4.5f)
            fill(ellipse(76f, 57f, 9f, 8f), White)
            fill(circle(78f, 57f, 4.2f), Ink)
        }
    }
}

internal fun mouthVector(mood: SusMood) = layer("SusMouth") {
    when (mood) {
        SusMood.SUS -> stroke("M49 85 Q61 91 72 80", Ink, 4f)
        SusMood.HAPPY -> {
            fill("M47 80 Q60 96 73 80 Z", Ink)
            stroke("M47 80 Q60 96 73 80 Z", Ink, 3f)
            fill("M54 88 Q60 84 66 88 Q60 92 54 88 Z", Blush)
        }
        SusMood.SHOCK -> fill(ellipse(60f, 87f, 6f, 8f), Ink)
        SusMood.WINK -> stroke("M48 82 Q60 92 72 82", Ink, 4f)
    }
}

@Preview(backgroundColor = 0xFFFFF8F3, showBackground = true)
@Composable
private fun SusMoodsPreview() {
    Row {
        SusMood.entries.forEach { Sus(mood = it, size = 80.dp, animated = false) }
        Sus(mood = SusMood.HAPPY, bodyColor = Color(0xFF15803D), size = 80.dp, animated = false)
    }
}
