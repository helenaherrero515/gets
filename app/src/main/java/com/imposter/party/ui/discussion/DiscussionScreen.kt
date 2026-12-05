package com.imposter.party.ui.discussion

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import com.imposter.party.ui.components.decorBackground
import com.imposter.party.ui.components.fadingEdges
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.Motion
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imposter.party.domain.game.GameEngine
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.models.GameSettings
import com.imposter.party.ui.components.CircleIconButton
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.InfoPill
import com.imposter.party.ui.components.Pill
import com.imposter.party.ui.components.SectionHeader
import com.imposter.party.ui.components.enterStagger
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.Pink
import com.imposter.party.ui.components.PlayerAvatar
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.SegmentedControl
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.game.GameViewModel
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.SurfaceRaised
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.Track
import com.imposter.party.ui.theme.Warning
import kotlinx.coroutines.delay

/** Discussion (issue #8). No mockup; built from docs/design-system.md like the Vote screen. */
@Composable
fun DiscussionScreen(game: GameViewModel) {
    val session by game.session.collectAsStateWithLifecycle()
    val s = session ?: return
    val phase = s.phase as? GamePhase.Discussion ?: return
    val order = GameEngine.speakingOrder(s, phase.round)
    val indexOf = s.players.withIndex().associate { (i, p) -> p.id to i }

    Column(Modifier.fillMaxSize().decorBackground(seed = 2).safeDrawingPadding().padding(horizontal = 20.dp, vertical = 22.dp)) {
        val scroll = rememberScrollState()
        Column(Modifier.weight(1f).fadingEdges(scroll).verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill("Round ${phase.round} · Clues")
                Spacer(Modifier.weight(1f))
                Text("${order.size} players in", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Sus(mood = SusMood.SUS, size = 64.dp)
                Column {
                    Text("Clue time", style = MaterialTheme.typography.headlineLarge)
                    Text("One clue each. Don't say the word.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                }
            }

            ClueTimer(key = phase.round, default = s.settings.timerSeconds)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader("Speaking order", ImposterIcons.Chat, Pink)
                order.forEachIndexed { i, p ->
                    Row(
                        Modifier.enterStagger(i).fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Card).padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text("${i + 1}", style = MaterialTheme.typography.titleMedium, color = TextMuted, modifier = Modifier.size(width = 22.dp, height = 24.dp))
                        PlayerAvatar(p.name, indexOf.getValue(p.id))
                        Text(p.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        if (i == 0) InfoPill(ImposterIcons.PlayFilled, "First", Orange)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton("Start voting", onClick = game::startVoting)
    }
}

/**
 * Optional clue timer: Off / 30 / 45 / 60 / 90 s. Counts against the elapsed-realtime clock, so it
 * keeps time through rotation and backgrounding. Cues at zero with sound and/or haptics per settings.
 * The ring sweeps continuously (animated over the time left, read only when drawing) rather than
 * ticking; the last ten seconds pulse, and the ring shakes once at zero.
 */
@Composable
private fun ClueTimer(key: Int, default: Int?) {
    val options = GameSettings.TIMER_OPTIONS
    var selected by rememberSaveable(key) { mutableIntStateOf(options.indexOf(default).coerceAtLeast(0)) }
    val total = (options[selected] ?: 0) * 1000L
    var running by rememberSaveable(key) { mutableStateOf(false) }
    var remaining by rememberSaveable(key) { mutableLongStateOf(total) }
    var endsAt by rememberSaveable(key) { mutableLongStateOf(0L) }
    val feedback = LocalFeedback.current
    val reduced = LocalReducedMotion.current
    val sweep = remember(key) { Animatable(1f) }
    val pulse = remember { Animatable(1f) }
    val shake = remember { Animatable(0f) }

    // Text and alarm: checked five times a second.
    LaunchedEffect(running, endsAt) {
        while (running) {
            remaining = (endsAt - SystemClock.elapsedRealtime()).coerceAtLeast(0)
            if (remaining == 0L) {
                running = false
                feedback.alarm()
            }
            delay(200)
        }
    }
    // Ring: one linear sweep over whatever time is left; snaps to the exact spot on pause/reset.
    LaunchedEffect(running, endsAt, total) {
        if (total == 0L) return@LaunchedEffect
        val left = if (running) (endsAt - SystemClock.elapsedRealtime()).coerceAtLeast(0) else remaining
        sweep.snapTo(left.toFloat() / total)
        if (running && left > 0) sweep.animateTo(0f, tween(left.toInt(), easing = LinearEasing))
    }
    val seconds = ((remaining + 999) / 1000).toInt()
    val warn = seconds <= 10
    // A heartbeat on each of the last ten seconds.
    LaunchedEffect(seconds, running) {
        if (running && warn && seconds > 0 && !reduced) {
            pulse.snapTo(1.1f)
            pulse.animateTo(1f, tween(420, easing = Motion.EaseOut))
        }
    }
    // Time's up: a short shake of the ring alongside the alarm.
    val timeUp = total > 0 && remaining == 0L
    LaunchedEffect(timeUp) {
        if (timeUp && !reduced) {
            shake.animateTo(0f, keyframes {
                durationMillis = 520
                -7f at 60; 7f at 150; -5f at 240; 5f at 330; -2f at 420
            })
        }
    }

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Card).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeader("Timer", ImposterIcons.Timer, Primary, Modifier.fillMaxWidth())
        SegmentedControl(
            options = listOf("Off", "30s", "45s", "60s", "90s"),
            selectedIndex = selected,
            onSelect = {
                selected = it
                running = false
                remaining = (options[it] ?: 0) * 1000L
            },
        )
        // The card eases to its new height when the ring appears or goes away.
        AnimatedContent(
            targetState = total > 0,
            transitionSpec = {
                if (reduced) EnterTransition.None togetherWith ExitTransition.None
                else fadeIn(tween(Motion.MEDIUM, delayMillis = 60, easing = Motion.EaseOut)) togetherWith fadeOut(tween(90)) using
                    SizeTransform { _, _ -> tween(Motion.MEDIUM, easing = Motion.EaseOut) }
            },
            label = "timerBody",
        ) { on ->
            if (on) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    val ringColor by animateColorAsState(if (warn) Warning else Accent, Motion.fade(Motion.MEDIUM), label = "ring")
                    Box(Modifier.size(150.dp).graphicsLayer { rotationZ = shake.value }, contentAlignment = Alignment.Center) {
                        Canvas(Modifier.fillMaxSize()) {
                            val w = 12.dp.toPx()
                            val arc = Size(size.width - w, size.height - w)
                            val topLeft = Offset(w / 2, w / 2)
                            drawArc(Track, -90f, 360f, false, topLeft, arc, style = Stroke(w))
                            drawArc(ringColor, -90f, 360f * sweep.value, false, topLeft, arc, style = Stroke(w, cap = StrokeCap.Round))
                        }
                        Text(
                            "%d:%02d".format(seconds / 60, seconds % 60),
                            style = MaterialTheme.typography.displayMedium,
                            color = if (warn) Warning else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier
                                .graphicsLayer { scaleX = pulse.value; scaleY = pulse.value }
                                .semantics { liveRegion = LiveRegionMode.Polite; contentDescription = "$seconds seconds left" },
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        CircleIconButton(ImposterIcons.Reset, "Reset timer", {
                            running = false
                            remaining = total
                        }, container = SurfaceRaised, size = 52.dp)
                        CircleIconButton(
                            if (running) ImposterIcons.Pause else ImposterIcons.Play,
                            if (running) "Pause timer" else "Start timer",
                            {
                                if (running) {
                                    // Stop exactly where the ring is, not up to 200ms back.
                                    remaining = (endsAt - SystemClock.elapsedRealtime()).coerceAtLeast(0)
                                    running = false
                                } else if (remaining > 0) {
                                    endsAt = SystemClock.elapsedRealtime() + remaining
                                    running = true
                                }
                            },
                            container = Primary,
                            size = 52.dp,
                            enabled = running || remaining > 0,
                        )
                    }
                }
            } else {
                Text("No rush.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
        }
    }
}
