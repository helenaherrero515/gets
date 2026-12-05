package com.imposter.party.ui.voting

import com.imposter.party.ui.components.decorBackground
import com.imposter.party.ui.components.awaitOpen
import com.imposter.party.ui.theme.LocalEntranceGate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imposter.party.domain.game.GameEngine
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.game.GameSession
import com.imposter.party.domain.game.VoteOutcome
import com.imposter.party.domain.models.Player
import com.imposter.party.domain.models.Role as PlayerRole
import com.imposter.party.ui.components.BallotCard
import com.imposter.party.ui.components.HeroBackdrop
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.InfoNote
import com.imposter.party.ui.components.Pill
import com.imposter.party.ui.components.PlayerAvatar
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.ProgressSegments
import com.imposter.party.ui.components.SectionHeader
import com.imposter.party.ui.components.enterStagger
import com.imposter.party.ui.components.fadingEdges
import com.imposter.party.ui.components.pressScale
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.feedback.Sfx
import com.imposter.party.ui.game.GameViewModel
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.Border
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Dashed
import com.imposter.party.ui.theme.Lavender
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.MascotBody
import com.imposter.party.ui.theme.Motion
import com.imposter.party.ui.theme.NavInactive
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.Selected
import com.imposter.party.ui.theme.Success
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.TextSecondary
import com.imposter.party.ui.theme.Track
import com.imposter.party.ui.theme.Warning
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * When the vote reveal's verdict lands, in ms after the screen appears: the tally grows first, then
 * the verdict pops. The "MALI!" card for a wrong vote waits for it (see ImposterNavHost).
 */
const val VERDICT_LANDS_MS = 950L

/** Private Vote (issue #9) and the tally reveal (issue #10). Mockup: docs/design/mockups/Vote.dc.html. */
@Composable
fun VotingScreen(game: GameViewModel) {
    val session by game.session.collectAsStateWithLifecycle()
    val s = session ?: return
    when (val phase = s.phase) {
        is GamePhase.Voting -> {
            val voter = GameEngine.currentVoter(s) ?: return
            var readyVoterId by rememberSaveable(phase.round) { mutableStateOf<String?>(null) }
            // Swapped without a cross-fade on purpose: a locked-in ballot must not linger on screen.
            if (readyVoterId != voter.id) {
                VoterHandOff(s, phase, voter) { readyVoterId = voter.id }
            } else {
                val feedback = LocalFeedback.current
                Ballot(s, phase, voter) { target -> feedback.lock(); game.submitVote(target) }
            }
        }
        is GamePhase.VoteReveal -> Reveal(s, phase, game::continueAfterReveal)
        else -> Unit
    }
}

private fun GameSession.indexOf(playerId: String) = players.indexOfFirst { it.id == playerId }

@Composable
private fun Header(s: GameSession, phase: GamePhase.Voting) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Pill("Round ${phase.round} · Vote")
        Spacer(Modifier.weight(1f))
        Text("${phase.votes.size} of ${s.activePlayers.size} voted", style = MaterialTheme.typography.bodySmall, color = TextMuted)
    }
}

/**
 * Between voters: the phone goes to the next person before any choices are shown. Laid out like
 * the card hand-off (hero, progress, name, sealed card) so passing the phone always looks the same.
 */
@Composable
private fun VoterHandOff(s: GameSession, phase: GamePhase.Voting, voter: Player, onReady: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        HeroBackdrop(Lavender, Modifier.height(330.dp))
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp, vertical = 22.dp)) {
            val scroll = rememberScrollState()
            Column(
                Modifier.weight(1f).fadingEdges(scroll).verticalScroll(scroll),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Header(s, phase)
                    ProgressSegments(total = s.activePlayers.size, current = phase.votes.size, onHero = true)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Pass the phone to",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                        color = TextPrimary,
                    )
                    Text(voter.name, style = MaterialTheme.typography.displayLarge, color = TextPrimary, textAlign = TextAlign.Center, maxLines = 2)
                }
                BallotCard(onOpen = onReady, modifier = Modifier.enterStagger(0))
                InfoNote(ImposterIcons.EyeOff, Warning, "Vote in private. Results show at the end.", Modifier.enterStagger(1))
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton("I'm ${voter.name}, let me vote", onClick = onReady)
        }
    }
}

@Composable
private fun Ballot(s: GameSession, phase: GamePhase.Voting, voter: Player, onLockIn: (String) -> Unit) {
    var choice by rememberSaveable(voter.id, phase.round) { mutableStateOf<String?>(null) }
    val targets = GameEngine.eligibleTargets(s, voter.id)
    val chosen = targets.firstOrNull { it.id == choice }
    val feedback = LocalFeedback.current

    Column(Modifier.fillMaxSize().decorBackground(seed = 3).safeDrawingPadding().padding(horizontal = 20.dp, vertical = 22.dp)) {
        val scroll = rememberScrollState()
        Column(Modifier.weight(1f).fadingEdges(scroll).verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Header(s, phase)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Sus(mood = SusMood.SHOCK, size = 76.dp)
                Column {
                    Text("Your turn, ${voter.name}", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                    Text("Who's the imposter?", style = MaterialTheme.typography.headlineLarge)
                }
            }
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                targets.forEachIndexed { i, p ->
                    BallotRow(p, s.indexOf(p.id), on = p.id == choice, Modifier.enterStagger(i)) {
                        if (choice != p.id) feedback.select()
                        choice = p.id
                    }
                }
                // The voter's own row: shown, dashed, not selectable.
                Row(
                    Modifier
                        .enterStagger(targets.size)
                        .fillMaxWidth()
                        .height(60.dp)
                        .dashedBorder()
                        .padding(start = 12.dp, end = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    PlayerAvatar(voter.name, s.indexOf(voter.id), dimmed = true)
                    Text("${voter.name} · that's you", style = MaterialTheme.typography.labelLarge, color = NavInactive)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            if (chosen != null) "Lock in vote for ${chosen.name}" else "Pick someone",
            onClick = { chosen?.let { onLockIn(it.id) } },
            enabled = chosen != null,
            leadingIcon = ImposterIcons.Lock,
        )
        Text(
            "Hidden until everyone votes.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp),
        )
    }
}

/** One candidate. Picking it fades the row to the selected style and pops the check in. */
@Composable
private fun BallotRow(p: Player, index: Int, on: Boolean, modifier: Modifier, onPick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(22.dp)
    val bg by animateColorAsState(if (on) Selected else Card, Motion.fade(), label = "rowBg")
    val stroke by animateColorAsState(if (on) Accent else Border, Motion.fade(), label = "rowBorder")
    Row(
        modifier
            .pressScale(interaction, 0.98f)
            .fillMaxWidth()
            .height(68.dp)
            .clip(shape)
            .background(bg)
            .border(2.dp, stroke, shape)
            .selectable(selected = on, interactionSource = interaction, indication = ripple(), role = Role.RadioButton, onClick = onPick)
            .padding(start = 12.dp, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        PlayerAvatar(p.name, index)
        Text(p.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        RadioDot(on)
    }
}

private fun Modifier.dashedBorder(): Modifier = drawBehind {
    val r = 22.dp.toPx()
    drawRoundRect(
        color = Border,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r),
        style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
    )
}

/** Empty dashed ring; when picked, a violet dot with a white check springs out of its centre. */
@Composable
private fun RadioDot(on: Boolean) {
    val reduced = LocalReducedMotion.current
    val fill by animateFloatAsState(if (on) 1f else 0f, if (reduced) snap() else Motion.bouncy(), label = "radio")
    Box(Modifier.size(26.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(26.dp).border(3.dp, Dashed, CircleShape))
        Box(
            Modifier
                .size(26.dp)
                .graphicsLayer {
                    val s = 0.4f + 0.6f * fill
                    scaleX = s; scaleY = s
                    alpha = fill.coerceIn(0f, 1f)
                }
                .clip(CircleShape)
                .background(Accent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(ImposterIcons.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
        }
    }
}

/**
 * All votes revealed together, staged like a game show: the tally grows and counts up, then the
 * verdict lands (tie, or who is out and what they were) and Sus reacts. Everything is in the layout
 * from the start, so nothing jumps and TalkBack reads it at once. Reduce motion shows it all at once.
 */
@Composable
private fun Reveal(s: GameSession, phase: GamePhase.VoteReveal, onContinue: () -> Unit) {
    val outcome = phase.round.outcome
    val names = s.players.associate { it.id to it.name }
    val reduced = LocalReducedMotion.current
    val feedback = LocalFeedback.current
    val verdict = remember(phase.round.number) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(phase.round.number) {
        if (reduced) return@LaunchedEffect
        delay(VERDICT_LANDS_MS)
        feedback.play(Sfx.POP)
        verdict.animateTo(1f, Motion.bouncy())
    }
    val landed by remember { derivedStateOf { verdict.value > 0.02f } }
    val title = Modifier.graphicsLayer {
        val v = verdict.value
        alpha = (v * 1.6f).coerceIn(0f, 1f)
        val sc = 0.8f + 0.2f * v
        scaleX = sc; scaleY = sc
    }
    val subtitle = Modifier.graphicsLayer {
        val v = ((verdict.value - 0.25f) / 0.75f).coerceIn(0f, 1f)
        alpha = v
        translationY = (1f - v) * 10.dp.toPx()
    }

    Column(Modifier.fillMaxSize().decorBackground(seed = 0).safeDrawingPadding().padding(horizontal = 20.dp, vertical = 22.dp)) {
        val scroll = rememberScrollState()
        Column(
            Modifier.weight(1f).fadingEdges(scroll).verticalScroll(scroll),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Pill("Round ${phase.round.number} · Results")
            when (outcome) {
                is VoteOutcome.Tie -> {
                    Sus(mood = SusMood.SHOCK, size = 104.dp)
                    VerdictTitle({ verdict.value }) { Text("It's a tie!", style = MaterialTheme.typography.headlineLarge, modifier = title) }
                    Text(
                        "Nobody is out. Talk it over and vote again.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = subtitle,
                    )
                }
                is VoteOutcome.Eliminated -> {
                    val imposter = s.assignments.getValue(outcome.playerId).role == PlayerRole.IMPOSTER
                    // Wide-eyed while the votes come in; delighted (and green) if the imposter was caught.
                    val caught = imposter && landed
                    Sus(mood = if (caught) SusMood.HAPPY else SusMood.SHOCK, bodyColor = if (caught) Success else MascotBody, size = 104.dp)
                    VerdictTitle({ verdict.value }) {
                        Text("${names[outcome.playerId]} is out", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center, modifier = title)
                    }
                    Text(
                        if (imposter) "…and was an imposter!" else "…and was a civilian.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (imposter) Success else Warning,
                        modifier = subtitle,
                    )
                }
            }
            VoteBars(s, outcome.tally)
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(if (outcome is VoteOutcome.Tie) "Discuss again" else "Continue", onClick = onContinue)
    }
}

/** The verdict, with "The votes are in…" holding its place until it lands. */
@Composable
private fun VerdictTitle(verdict: () -> Float, title: @Composable () -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        Text(
            "The votes are in…",
            style = MaterialTheme.typography.titleLarge,
            color = TextMuted,
            modifier = Modifier.clearAndSetSemantics { }.graphicsLayer { alpha = (1f - verdict() * 2.5f).coerceIn(0f, 1f) },
        )
        title()
    }
}

@Composable
private fun VoteBars(s: GameSession, tally: Map<String, Int>) {
    val max = tally.values.maxOrNull() ?: 1
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Card).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionHeader("Votes", ImposterIcons.Ballot, Primary)
        tally.entries.sortedByDescending { it.value }.forEachIndexed { i, (id, n) ->
            VoteBarRow(s.players.first { it.id == id }.name, n, max, delayMillis = 150 + 90 * i.coerceAtMost(4))
        }
    }
}

/**
 * One tally line: name, a bar that grows to its share while the count ticks up with it. The
 * leader is violet, the rest lavender. Shared with Results.
 */
@Composable
internal fun VoteBarRow(name: String, votes: Int, max: Int, delayMillis: Int = 0) {
    val reduced = LocalReducedMotion.current
    val top = votes == max
    val grow = remember { Animatable(if (reduced) 1f else 0f) }
    val gate = LocalEntranceGate.current
    LaunchedEffect(Unit) {
        gate.awaitOpen() // On Results, waits until a "MALI!" card is closed.
        delay(delayMillis.toLong())
        grow.animateTo(1f, tween(520, easing = Motion.EaseOut))
    }
    val fraction = votes.toFloat() / max.coerceAtLeast(1)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(name, style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(90.dp), maxLines = 1)
        Box(Modifier.weight(1f).height(14.dp).clip(CircleShape).background(Track)) {
            Box(
                Modifier
                    .fillMaxHeight()
                    // Width set at layout time from the animation, so growing never recomposes.
                    .layout { measurable, constraints ->
                        val w = (constraints.maxWidth * fraction * grow.value).roundToInt().coerceIn(0, constraints.maxWidth)
                        val placeable = measurable.measure(constraints.copy(minWidth = w, maxWidth = w))
                        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                    }
                    .clip(CircleShape)
                    .background(if (top) Accent else Lavender),
            )
        }
        Text(
            "${(votes * grow.value).roundToInt()}",
            style = MaterialTheme.typography.titleSmall,
            color = if (top) TextPrimary else TextMuted,
            modifier = Modifier.width(20.dp),
            textAlign = TextAlign.End,
        )
    }
}
