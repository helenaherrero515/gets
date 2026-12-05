package com.imposter.party.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.imposter.party.ui.theme.LocalEntranceGate
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.Motion
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** Waits for the entrance gate to open (see [LocalEntranceGate]); never longer than a few seconds. */
internal suspend fun androidx.compose.runtime.State<Boolean>.awaitOpen() {
    withTimeoutOrNull(3_500) { snapshotFlow { value }.first { it } }
}

/** Shrinks slightly while [interaction] is pressed: the tap was heard. Off with Reduce motion. */
fun Modifier.pressScale(interaction: InteractionSource, pressedScale: Float = 0.97f): Modifier = composed {
    val pressed by interaction.collectIsPressedAsState()
    val reduced = LocalReducedMotion.current
    val scale by animateFloatAsState(if (pressed && !reduced) pressedScale else 1f, Motion.press(), label = "pressScale")
    graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * Entrance for list items and cards: fade and a short rise, staggered by [index] (40ms apart, capped
 * so long lists don't make anyone wait). Decorative only; it never blocks taps. Off with Reduce motion.
 */
fun Modifier.enterStagger(index: Int): Modifier = composed {
    if (LocalReducedMotion.current) return@composed this
    val gate = LocalEntranceGate.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        gate.awaitOpen()
        delay(index.coerceIn(0, 8) * 40L)
        progress.animateTo(1f, tween(380, easing = Motion.EaseOut))
    }
    graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * 14.dp.toPx()
    }
}

/**
 * Entrance for tiles and folders that arrive as a set (the Word Vault): each one is dealt onto the
 * table, rising 18dp and settling from 85% with a slight turn that wobbles out, 35ms apart (capped).
 * [enabled] = false places it at rest, e.g. when coming back to a grid that was already dealt.
 * Decorative only; it never blocks taps. Off with Reduce motion.
 */
fun Modifier.dealIn(index: Int, enabled: Boolean = true): Modifier = composed {
    if (!enabled || LocalReducedMotion.current) return@composed this
    val gate = LocalEntranceGate.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        gate.awaitOpen()
        delay(index.coerceIn(0, 10) * 35L)
        progress.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 420f))
    }
    graphicsLayer {
        val p = progress.value
        alpha = (p * 1.8f).coerceIn(0f, 1f)
        val s = 0.85f + 0.15f * p
        scaleX = s; scaleY = s
        translationY = (1f - p) * 18.dp.toPx()
        rotationZ = (1f - p) * if (index % 2 == 0) -4f else 4f
    }
}

/**
 * Pop-in for a hero element (mascot, verdict): scales up from [from] with a little bounce while it
 * fades in. Never from zero: a balloon has a shape even when it's flat. Off with Reduce motion.
 */
fun Modifier.popIn(delayMillis: Int = 0, from: Float = 0.7f): Modifier = composed {
    if (LocalReducedMotion.current) return@composed this
    val gate = LocalEntranceGate.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        gate.awaitOpen()
        delay(delayMillis.toLong())
        progress.animateTo(1f, Motion.bouncy())
    }
    graphicsLayer {
        val p = progress.value
        alpha = (p * 1.6f).coerceIn(0f, 1f)
        val s = from + (1f - from) * p
        scaleX = s; scaleY = s
    }
}

/**
 * Fades content out at the edges of a scrolling viewport, but only on a side that has more to
 * scroll, so a list cut off above a pinned button reads as "there's more" instead of a hard line.
 * Apply before `verticalScroll(state)` so it covers the viewport, not the content. A size of 0
 * turns that side off. On screens that scroll under the status bar, pass its height as [topInset]:
 * scrolled content is cleared from that band and fades in below it, so it never collides with the
 * clock and battery icons.
 */
fun Modifier.fadingEdges(state: ScrollState, top: Dp = 16.dp, bottom: Dp = 28.dp, topInset: Dp = 0.dp): Modifier =
    graphicsLayer {
        // The fade needs its own layer to blend into, but only while one is actually showing.
        val fading = (top > 0.dp && state.value > 0) || (bottom > 0.dp && state.value < state.maxValue)
        compositingStrategy = if (fading) CompositingStrategy.Offscreen else CompositingStrategy.Auto
    }
        .drawWithContent {
            drawContent()
            val topPx = top.toPx()
            val insetPx = topInset.toPx()
            val bottomPx = bottom.toPx()
            // Ramp each fade in over its own length of scrolling, so it never pops on or off.
            val topFade = if (topPx > 0f) (state.value / topPx).coerceIn(0f, 1f) else 0f
            val bottomFade = if (bottomPx > 0f) ((state.maxValue - state.value) / bottomPx).coerceIn(0f, 1f) else 0f
            if (topFade > 0f) {
                val edge = Color.Black.copy(alpha = 1f - topFade)
                val end = insetPx + topPx
                drawRect(
                    Brush.verticalGradient(0f to edge, (insetPx / end) to edge, 1f to Color.Black, startY = 0f, endY = end),
                    size = Size(size.width, end),
                    blendMode = BlendMode.DstIn,
                )
            }
            if (bottomFade > 0f) {
                val y = size.height - bottomPx
                drawRect(
                    Brush.verticalGradient(0f to Color.Black, 1f to Color.Black.copy(alpha = 1f - bottomFade), startY = y, endY = size.height),
                    topLeft = Offset(0f, y),
                    size = Size(size.width, bottomPx),
                    blendMode = BlendMode.DstIn,
                )
            }
        }
