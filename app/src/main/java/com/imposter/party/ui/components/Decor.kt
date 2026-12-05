package com.imposter.party.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.Pink
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Soft background shapes in the brand colours: two big blurred blobs plus a few small confetti
 * shapes (ring, triangle, squiggle, dots) that drift slowly. Purely decorative; still with Reduce motion.
 */
@Composable
fun DecorBackground(modifier: Modifier = Modifier, seed: Int = 0) {
    val reduced = LocalReducedMotion.current
    // Read only inside the draw lambda, so the drift never recomposes anything.
    val driftState = if (reduced) null else
        rememberInfiniteTransition(label = "decor").animateFloat(0f, 1f, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "drift")
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val a = (driftState?.value ?: 0f) * 2 * PI.toFloat()
        val flip = if (seed % 2 == 0) 1f else -1f
        // Blobs
        drawCircle(Pink.copy(alpha = 0.16f), radius = w * 0.42f, center = Offset(w * (0.5f + 0.5f * flip) + sin(a) * 12f, -w * 0.08f + cos(a) * 10f))
        drawCircle(Orange.copy(alpha = 0.14f), radius = w * 0.3f, center = Offset(w * (0.5f - 0.55f * flip) + cos(a) * 10f, w * 0.32f + sin(a) * 8f))
        drawCircle(Accent.copy(alpha = 0.10f), radius = w * 0.22f, center = Offset(w * (0.5f + 0.38f * flip), w * 0.62f + sin(a + 1f) * 10f))
        // Confetti
        confettiRing(Offset(w * (0.5f + 0.38f * flip), w * 0.12f + sin(a) * 6f), 9.dp.toPx(), Primary.copy(alpha = 0.35f))
        confettiTriangle(Offset(w * (0.5f - 0.4f * flip), w * 0.07f + cos(a) * 6f), 8.dp.toPx(), Orange.copy(alpha = 0.55f), a * 30f)
        confettiSquiggle(Offset(w * (0.5f + 0.1f * flip), w * 0.03f), 22.dp.toPx(), Pink.copy(alpha = 0.5f))
        drawCircle(Orange.copy(alpha = 0.5f), 3.dp.toPx(), Offset(w * (0.5f + 0.2f * flip), w * 0.24f + sin(a * 2) * 5f))
        drawCircle(Primary.copy(alpha = 0.35f), 2.5.dp.toPx(), Offset(w * (0.5f - 0.15f * flip), w * 0.2f + cos(a * 2) * 5f))
    }
}

private fun DrawScope.confettiRing(c: Offset, r: Float, color: Color) =
    drawCircle(color, r, c, style = Stroke(width = r * 0.45f))

private fun DrawScope.confettiTriangle(c: Offset, r: Float, color: Color, angle: Float) = rotate(angle, c) {
    val p = Path().apply {
        moveTo(c.x, c.y - r); lineTo(c.x + r, c.y + r * 0.8f); lineTo(c.x - r, c.y + r * 0.8f); close()
    }
    drawPath(p, color)
}

private fun DrawScope.confettiSquiggle(start: Offset, len: Float, color: Color) {
    val p = Path().apply {
        moveTo(start.x, start.y)
        val step = len / 4
        for (i in 1..4) quadraticTo(start.x + step * (i - 0.5f), start.y + if (i % 2 == 0) step * 0.6f else -step * 0.6f, start.x + step * i, start.y)
    }
    drawPath(p, color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
}

/** Rounded-square icon chip in a brand tint, used to label sections instead of extra words. */
@Suppress("ModifierParameter") // positional (icon, tint, size) reads better at call sites
@Composable
fun IconChip(icon: ImageVector, tint: Color = Primary, size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Box(
        modifier.size(size).clip(RoundedCornerShape(size * 0.32f)).background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.56f))
    }
}

/** Section title with an icon chip and an optional trailing slot (counts, actions). */
@Suppress("ModifierParameter") // positional (icon, tint, size) reads better at call sites
@Composable
fun SectionHeader(
    title: String,
    icon: ImageVector,
    tint: Color = Primary,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        IconChip(icon, tint, 32.dp)
        Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
        trailing()
    }
}

/** Small icon + value pill, e.g. a timer icon with "60s". Replaces a sentence of settings. */
@Suppress("ModifierParameter") // positional (icon, tint, size) reads better at call sites
@Composable
fun InfoPill(icon: ImageVector, text: String, tint: Color = Primary, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(CircleShape).background(tint.copy(alpha = 0.10f)).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

/**
 * Entrance animation for list items and cards: fade + rise, staggered by [index].
 * Does nothing with Reduce motion on.
 */
fun Modifier.enterStagger(index: Int): Modifier = composed {
    if (LocalReducedMotion.current) return@composed this
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 55L)
        progress.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow))
    }
    graphicsLayer {
        alpha = progress.value.coerceIn(0f, 1f)
        translationY = (1f - progress.value) * 24.dp.toPx()
    }
}

/**
 * Illustrated hero backdrop: a solid brand colour with slowly turning sunburst rays, drifting
 * clouds and a cloud-shaped bottom edge that melts into the page background.
 */
@Composable
fun HeroBackdrop(color: Color, modifier: Modifier = Modifier) {
    val reduced = LocalReducedMotion.current
    val driftState = if (reduced) null else
        rememberInfiniteTransition(label = "hero").animateFloat(0f, 1f, infiniteRepeatable(tween(14000, easing = LinearEasing)), label = "heroDrift")
    Canvas(modifier.fillMaxWidth().clipToBounds()) {
        val drift = driftState?.value ?: 0f
        val w = size.width
        val h = size.height
        drawRect(color)
        // Sunburst: 12 wedges turning by one wedge pitch per loop, so the loop is seamless.
        val c = Offset(w / 2, h * 0.42f)
        val reach = maxOf(w, h) * 1.3f
        rotate(drift * 30f, c) {
            repeat(12) { i ->
                drawArc(
                    Color.White.copy(alpha = 0.14f), startAngle = i * 30f, sweepAngle = 13f, useCenter = true,
                    topLeft = Offset(c.x - reach, c.y - reach), size = androidx.compose.ui.geometry.Size(reach * 2, reach * 2),
                )
            }
        }
        // Clouds drifting sideways.
        val sway = sin(drift * 2 * PI.toFloat())
        cloud(Offset(w * 0.10f + sway * 14.dp.toPx(), h * 0.30f), 13.dp.toPx())
        cloud(Offset(w * 0.90f - sway * 18.dp.toPx(), h * 0.20f), 10.dp.toPx())
        // Cloud-shaped bottom edge in the page colour.
        val base = com.imposter.party.ui.theme.Background
        val radii = listOf(30.dp, 22.dp, 34.dp, 26.dp).map { it.toPx() }
        val step = 42.dp.toPx()
        var x = -step / 2
        var i = 0
        while (x < w + step) {
            val r = radii[i % radii.size]
            drawCircle(base, r, Offset(x, h - 4.dp.toPx() + r * 0.45f))
            x += step; i++
        }
        drawRect(base, topLeft = Offset(0f, h - 6.dp.toPx()), size = androidx.compose.ui.geometry.Size(w, 6.dp.toPx()))
    }
}

private fun DrawScope.cloud(c: Offset, r: Float) {
    val col = Color.White
    drawCircle(col, r, c)
    drawCircle(col, r * 0.75f, Offset(c.x - r * 1.1f, c.y + r * 0.25f))
    drawCircle(col, r * 0.8f, Offset(c.x + r * 1.15f, c.y + r * 0.2f))
    drawRect(col, topLeft = Offset(c.x - r * 1.1f, c.y + r * 0.2f), size = androidx.compose.ui.geometry.Size(r * 2.25f, r * 0.8f))
}

/** A hero section: [HeroBackdrop] sized to its content, which sits below the status bar. */
@Composable
fun Hero(color: Color, modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Box(modifier.fillMaxWidth()) {
        HeroBackdrop(color, Modifier.matchParentSize())
        androidx.compose.foundation.layout.Column(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 46.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

/** Lets a child ignore [horizontal] padding of its parent on both sides (full-bleed heroes). */
fun Modifier.bleed(horizontal: Dp): Modifier = layout { measurable, constraints ->
    val extra = horizontal.roundToPx() * 2
    val placeable = measurable.measure(constraints.copy(minWidth = constraints.maxWidth + extra, maxWidth = constraints.maxWidth + extra))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
}

/** Compact hero used as a screen title: big title on the left, Sus on the right. */
@Composable
fun HeroTitle(title: String, color: Color, mood: com.imposter.party.ui.mascot.SusMood, modifier: Modifier = Modifier) {
    Hero(color, modifier.bleed(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.displaySmall, color = TextPrimary, modifier = Modifier.weight(1f))
            com.imposter.party.ui.mascot.Sus(mood = mood, size = 84.dp)
        }
    }
}

/** Chunky stat tile for heroes: icon, big value, tiny label. */
@Composable
fun StatTile(icon: ImageVector, value: String, label: String, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(22.dp)).background(Color.White.copy(alpha = 0.45f)).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Color.White), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Primary, modifier = Modifier.size(22.dp))
        }
        androidx.compose.foundation.layout.Column {
            Text(value, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextPrimary.copy(alpha = 0.75f))
        }
    }
}
