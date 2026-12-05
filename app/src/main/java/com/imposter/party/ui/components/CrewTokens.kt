package com.imposter.party.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.imposter.party.domain.game.SetupValidator
import com.imposter.party.ui.theme.ImposterRed
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.Motion
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.SurfaceRaised
import com.imposter.party.ui.theme.TextPrimary

/**
 * The crew as tokens: the first [imposters] are red with a mask, the rest are civilians. A token
 * that changes side pops and fades to its new colour, so a stepper's +/− is visible at a glance.
 * [onHero] draws civilians white (on a coloured hero) instead of soft violet. Read as one sentence
 * by TalkBack.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CrewTokens(players: Int, imposters: Int, modifier: Modifier = Modifier, size: Dp = 26.dp, onHero: Boolean = false) {
    val civilians = (players - imposters).coerceAtLeast(0)
    FlowRow(
        modifier.clearAndSetSemantics {
            contentDescription = "$imposters ${if (imposters == 1) "imposter" else "imposters"}, $civilians ${if (civilians == 1) "civilian" else "civilians"}"
        },
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        repeat(players) { i -> CrewToken(imposter = i < imposters, size = size, onHero = onHero) }
    }
}

@Composable
private fun CrewToken(imposter: Boolean, size: Dp, onHero: Boolean) {
    val reduced = LocalReducedMotion.current
    val civilian = if (onHero) Color.White else SurfaceRaised
    val bg by animateColorAsState(if (imposter) ImposterRed else civilian, Motion.fade(Motion.MEDIUM), label = "token")
    val pop = remember { Animatable(1f) }
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(imposter) {
        if (first) { first = false; return@LaunchedEffect }
        if (reduced) return@LaunchedEffect
        pop.snapTo(0.72f)
        pop.animateTo(1f, Motion.bouncy())
    }
    Box(
        Modifier
            .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .drawWithContent {
                drawContent()
                val h = this.size.height * 0.14f
                drawRect(Color.Black.copy(alpha = 0.14f), Offset(0f, this.size.height - h), Size(this.size.width, h))
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (imposter) ImposterIcons.MaskSolid else ImposterIcons.Smile,
            contentDescription = null,
            tint = if (imposter) Color.White else Primary,
            modifier = Modifier.size(size * 0.62f),
        )
    }
}

/** What it takes to add one more imposter: imposters stay fewer than civilians (docs/game-rules.md). */
fun imposterCapHint(imposters: Int): String {
    val next = imposters + 1
    val needed = 2 * next + 1
    return if (needed > SetupValidator.MAX_PLAYERS) "$imposters imposters is the most" else "$needed+ players for $next imposters"
}

/**
 * A nudge for a "+" that can't go further: shakes [shake] side to side. Run it when a capped
 * button is tapped, alongside a hint, instead of leaving the button silently disabled.
 */
suspend fun nudge(shake: Animatable<Float, *>) {
    shake.snapTo(0f)
    shake.animateTo(0f, keyframes { durationMillis = 420; -6f at 60; 6f at 140; -4f at 220; 3f at 300; -1f at 370 })
}

/** The line under a capped stepper explaining the limit; it slides in and out. */
@Composable
fun CapHint(
    visible: Boolean,
    imposters: Int,
    modifier: Modifier = Modifier,
    color: Color = TextPrimary,
    background: Color = Color.White.copy(alpha = 0.7f),
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(Motion.SHORT)) + expandVertically(tween(Motion.SHORT, easing = Motion.EaseOut)),
        exit = fadeOut(tween(Motion.PRESS)) + shrinkVertically(tween(Motion.SHORT, easing = Motion.EaseOut)),
    ) {
        Row(
            Modifier.clip(CircleShape).background(background).padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(ImposterIcons.Users, contentDescription = null, tint = ImposterRed, modifier = Modifier.size(16.dp))
            Text(imposterCapHint(imposters), style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}
