package com.imposter.party.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.Peach
import com.imposter.party.ui.theme.Pink
import com.imposter.party.ui.theme.Primary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

private const val BURST_MS = 2600

private class Piece(
    val fromLeft: Boolean,
    val delay: Float,      // s
    val speed: Float,      // dp/s
    val angle: Float,      // radians, measured from straight up, tilted inwards
    val spin: Float,       // degrees/s
    val flutter: Float,    // rad/s: how fast the paper turns over
    val phase: Float,
    val size: Float,       // dp
    val shape: Int,        // 0 ribbon, 1 dot, 2 triangle
    val color: Color,
)

/**
 * Two party poppers fire from the left and right edges at [originY] (a fraction of the height):
 * paper shoots up and inwards, slows in the air, flutters and falls. Plays once, about 2.6s, drawn
 * entirely in the draw phase. Nothing with Reduce motion on. Doesn't take touches.
 */
@Composable
fun ConfettiBurst(modifier: Modifier = Modifier, start: Boolean = true, delayMillis: Long = 0, originY: Float = 0.38f, count: Int = 72) {
    if (LocalReducedMotion.current) return
    val colors = remember { listOf(Primary, Orange, Pink, Accent, Peach, Color(0xFFFFD166)) }
    val pieces = remember {
        val r = Random(7)
        List(count) { i ->
            Piece(
                fromLeft = i % 2 == 0,
                delay = r.nextFloat() * 0.14f,
                speed = 700f + r.nextFloat() * 650f,
                angle = (0.18f + r.nextFloat() * 0.62f), // 10°–46° off vertical, towards the middle
                spin = (r.nextFloat() - 0.5f) * 720f,
                flutter = 6f + r.nextFloat() * 10f,
                phase = r.nextFloat() * 2f * PI.toFloat(),
                size = 6f + r.nextFloat() * 5f,
                shape = if (i % 5 == 0) 1 else if (i % 7 == 0) 2 else 0,
                color = colors[i % colors.size],
            )
        }
    }
    val clock = remember { Animatable(0f) }
    // Fires [delayMillis] after [start] turns true (e.g. once a dialog is out of the way); once
    // fired it always runs to the end, even if [start] flips back.
    var fired by remember { mutableStateOf(false) }
    LaunchedEffect(start) {
        if (start && !fired) {
            delay(delayMillis)
            fired = true
        }
    }
    LaunchedEffect(fired) { if (fired) clock.animateTo(1f, tween(BURST_MS, easing = LinearEasing)) }
    val triangle = remember { Path() }

    Canvas(modifier) {
        val elapsed = clock.value * BURST_MS / 1000f
        if (clock.value <= 0f || clock.value >= 1f) return@Canvas
        val dp = density
        val drag = 2.1f          // 1/s: air slows the paper down quickly
        val gravity = 720f * dp  // px/s²; terminal speed = gravity / drag
        for (p in pieces) {
            val t = elapsed - p.delay
            if (t <= 0f) continue
            val v0 = p.speed * dp
            val vx = sin(p.angle) * v0 * (if (p.fromLeft) 1f else -1f)
            val vy = -cos(p.angle) * v0
            val decay = (1f - exp(-drag * t)) / drag
            val x = (if (p.fromLeft) 0f else size.width) + vx * decay + sin(t * 3f + p.phase) * 10f * dp
            val y = size.height * originY + (gravity / drag) * t + (vy - gravity / drag) * decay
            if (y > size.height + 40f * dp) continue
            // Fade out over the last 30% of the burst.
            val alpha = ((1f - clock.value) / 0.3f).coerceIn(0f, 1f)
            val s = p.size * dp
            translate(x, y) {
                rotate(p.spin * t, pivot = Offset.Zero) {
                    scale(scaleX = cos(t * p.flutter + p.phase), scaleY = 1f, pivot = Offset.Zero) {
                        val c = p.color.copy(alpha = alpha)
                        when (p.shape) {
                            1 -> drawCircle(c, s * 0.42f, Offset.Zero)
                            2 -> {
                                triangle.reset()
                                triangle.moveTo(0f, -s * 0.6f); triangle.lineTo(s * 0.55f, s * 0.4f); triangle.lineTo(-s * 0.55f, s * 0.4f); triangle.close()
                                drawPath(triangle, c)
                            }
                            else -> drawRect(c, Offset(-s * 0.5f, -s * 0.22f), Size(s, s * 0.44f))
                        }
                    }
                }
            }
        }
    }
}
