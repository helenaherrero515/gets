package com.imposter.party.ui.intro

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusBodyPath
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.Background
import com.imposter.party.ui.theme.Motion
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.Pink
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Opening animation, about 2.4 s, tap to skip.
 *
 * 1. A violet pen traces Sus's outline from the SVG body path.
 * 2. The body fills in with a bouncy pop while two rings and a burst of confetti shoot outwards.
 * 3. Sus acts: side-eye (SUS), gets spotted (SHOCK), then plays it cool (WINK).
 * 4. "GETS" springs in letter by letter and an orange underline swooshes beneath it.
 * 5. Everything lifts away as the background fades to reveal Home. [onLeaving] fires as that
 *    starts, so Home's cards can cascade in underneath instead of having finished unseen.
 */
@Composable
fun IntroAnimation(onFinished: () -> Unit, onLeaving: () -> Unit = {}) {
    val outline = remember { Animatable(0f) }
    val fill = remember { Animatable(0f) }
    val pop = remember { Animatable(0.6f) }
    val burst = remember { Animatable(0f) }
    val underline = remember { Animatable(0f) }
    val leave = remember { Animatable(0f) }
    val title = "GETS"
    val letters = remember { List(title.length) { Animatable(0f) } }
    var mood by remember { mutableStateOf(SusMood.SUS) }

    val path = remember { PathParser().parsePathString(SusBodyPath).toPath() }
    val measure = remember { PathMeasure().apply { setPath(path, false) } }

    LaunchedEffect(Unit) {
        outline.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        launch { fill.animateTo(1f, tween(200)) }
        launch { pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)) }
        launch { burst.animateTo(1f, tween(700, easing = LinearOutSlowInEasing)) }
        delay(380)
        mood = SusMood.SHOCK
        letters.forEachIndexed { i, a ->
            launch {
                delay(i * 45L)
                a.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
            }
        }
        delay(520)
        mood = SusMood.WINK
        underline.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        delay(520)
        onLeaving()
        leave.animateTo(1f, tween(320, easing = Motion.EaseOut))
        onFinished()
    }

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = 1f - leave.value }
            .background(Background)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onFinished)
            .semantics { contentDescription = "GETS. Tap to skip" },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.graphicsLayer {
                translationY = -leave.value * 60.dp.toPx()
                val s = 1f + leave.value * 0.08f
                scaleX = s; scaleY = s
            },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
                // Rings and confetti shooting out from behind Sus.
                Canvas(Modifier.fillMaxSize()) {
                    val b = burst.value
                    if (b > 0f) {
                        val c = center
                        val fade = (1f - b).coerceIn(0f, 1f)
                        drawCircle(Pink.copy(alpha = 0.35f * fade), radius = size.minDimension * (0.22f + 0.28f * b), center = c, style = Stroke(6.dp.toPx() * fade + 1f))
                        drawCircle(Orange.copy(alpha = 0.30f * fade), radius = size.minDimension * (0.16f + 0.24f * b), center = c, style = Stroke(4.dp.toPx() * fade + 1f))
                        val colours = listOf(Primary, Orange, Pink, Accent)
                        repeat(12) { i ->
                            val angle = (i / 12f) * 2 * PI.toFloat() + 0.3f
                            val dist = size.minDimension * (0.2f + 0.3f * b)
                            val p = Offset(c.x + cos(angle) * dist, c.y + sin(angle) * dist)
                            drawCircle(colours[i % 4].copy(alpha = fade), radius = (if (i % 3 == 0) 5.dp else 3.dp).toPx() * (0.6f + 0.4f * fade), center = p)
                        }
                    }
                }
                // The SVG body path traced like a pen stroke, with a dot riding the tip.
                Canvas(Modifier.size(170.dp).graphicsLayer { alpha = 1f - fill.value }) {
                    val segment = Path()
                    val end = measure.length * outline.value
                    measure.getSegment(0f, end, segment, true)
                    scale(size.width / 120f, pivot = Offset.Zero) {
                        drawPath(segment, Primary, style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        if (outline.value in 0.01f..0.99f) drawCircle(Orange, radius = 3.2f, center = measure.getPosition(end))
                    }
                }
                Sus(
                    mood = mood,
                    size = 170.dp,
                    modifier = Modifier.graphicsLayer {
                        alpha = fill.value
                        scaleX = pop.value
                        scaleY = pop.value
                    },
                )
            }
            Row {
                title.forEachIndexed { i, ch ->
                    Text(
                        ch.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        color = TextPrimary,
                        modifier = Modifier.graphicsLayer {
                            val p = letters[i].value
                            alpha = p.coerceIn(0f, 1f)
                            translationY = (1f - p) * 36.dp.toPx()
                            rotationZ = (1f - p) * if (i % 2 == 0) -14f else 14f
                        },
                    )
                }
            }
            // Orange underline swoosh.
            Canvas(Modifier.width(190.dp).height(14.dp)) {
                val u = underline.value
                if (u > 0f) {
                    val p = Path().apply {
                        moveTo(0f, size.height * 0.5f)
                        quadraticTo(size.width * 0.5f, size.height * 1.3f, size.width, size.height * 0.3f)
                    }
                    val m = PathMeasure().apply { setPath(p, false) }
                    val seg = Path()
                    m.getSegment(0f, m.length * u, seg, true)
                    drawPath(seg, Orange, style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round))
                }
            }
        }
    }
}
