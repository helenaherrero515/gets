package com.imposter.party.ui.voting

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.InfoNote
import com.imposter.party.ui.components.SectionHeader
import com.imposter.party.ui.components.Pill
import com.imposter.party.ui.components.PlayerAvatar
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.game.GameViewModel
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.Lavender
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.Border
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Dashed
import com.imposter.party.ui.theme.NavInactive
import com.imposter.party.ui.theme.OnAvatar
import com.imposter.party.ui.theme.Selected
import com.imposter.party.ui.theme.Success
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.TextSecondary
import com.imposter.party.ui.theme.Track
import com.imposter.party.ui.theme.Warning
import kotlinx.coroutines.delay

/** Private Vote (issue #9) and the tally reveal (issue #10). Mockup: docs/design/mockups/Vote.dc.html. */
@Composable
fun VotingScreen(game: GameViewModel) {
    val session by game.session.collectAsStateWithLifecycle()
    val s = session ?: return
    when (val phase = s.phase) {
        is GamePhase.Voting -> {
            val voter = GameEngine.currentVoter(s) ?: return
            var readyVoterId by rememberSaveable(phase.round) { mutableStateOf<String?>(null) }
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
    Row(verticalAlignment = Alignment.CenterVertically) {
        Pill("Round ${phase.round} · Vote")
        Spacer(Modifier.weight(1f))
        Text("${phase.votes.size} of ${s.activePlayers.size} voted", style = MaterialTheme.typography.bodySmall, color = TextMuted)
    }
}

/** Between voters: the phone goes to the next person before any choices are shown. */
@Composable
private fun VoterHandOff(s: GameSession, phase: GamePhase.Voting, voter: Player, onReady: () -> Unit) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp, vertical = 22.dp)) {
        Header(s, phase)
        Column(
            Modifier.weight(1f).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
        ) {
            Sus(mood = SusMood.SHOCK, size = 120.dp)
            Text("Pass the phone to", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
            Text(voter.name, style = MaterialTheme.typography.displayLarge, textAlign = TextAlign.Center, maxLines = 2)
            InfoNote(ImposterIcons.EyeOff, Warning, "Vote in private. Results show at the end.")
        }
        PrimaryButton("I'm ${voter.name}, let me vote", onClick = onReady)
    }
}

@Composable
private fun Ballot(s: GameSession, phase: GamePhase.Voting, voter: Player, onLockIn: (String) -> Unit) {
    var choice by rememberSaveable(voter.id, phase.round) { mutableStateOf<String?>(null) }
    val targets = GameEngine.eligibleTargets(s, voter.id)
    val chosen = targets.firstOrNull { it.id == choice }

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp, vertical = 22.dp)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Header(s, phase)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Sus(mood = SusMood.SHOCK, size = 76.dp)
                Column {
                    Text("Your turn, ${voter.name}", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                    Text("Who's the imposter?", style = MaterialTheme.typography.headlineLarge)
                }
            }
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                targets.forEach { p ->
                    val on = p.id == choice
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (on) Selected else Card)
                            .border(2.dp, if (on) Accent else Border, RoundedCornerShape(22.dp))
                            .selectable(selected = on, role = Role.RadioButton) { choice = p.id }
                            .padding(start = 12.dp, end = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        PlayerAvatar(p.name, s.indexOf(p.id))
                        Text(p.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        RadioDot(on)
                    }
                }
                // The voter's own row: shown, dashed, not selectable.
                Row(
                    Modifier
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

private fun Modifier.dashedBorder(): Modifier = drawBehind {
    val r = 22.dp.toPx()
    drawRoundRect(
        color = Border,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r),
        style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
    )
}

@Composable
private fun RadioDot(on: Boolean) {
    if (on) {
        Box(Modifier.size(26.dp).clip(CircleShape).background(Accent), contentAlignment = Alignment.Center) {
            Icon(ImposterIcons.Check, contentDescription = null, tint = OnAvatar, modifier = Modifier.size(14.dp))
        }
    } else {
        Box(Modifier.size(26.dp).border(3.dp, Dashed, CircleShape))
    }
}

/** All votes revealed together: tie (revote) or elimination with the player's role. */
@Composable
private fun Reveal(s: GameSession, phase: GamePhase.VoteReveal, onContinue: () -> Unit) {
    val outcome = phase.round.outcome
    val names = s.players.associate { it.id to it.name }
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp, vertical = 22.dp)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Pill("Round ${phase.round.number} · Results")
            when (outcome) {
                is VoteOutcome.Tie -> {
                    Sus(mood = SusMood.SHOCK, size = 104.dp)
                    Text("It's a tie!", style = MaterialTheme.typography.headlineLarge)
                    Text("Nobody is out. Talk it over and vote again.", style = MaterialTheme.typography.bodyLarge, color = TextSecondary, textAlign = TextAlign.Center)
                }
                is VoteOutcome.Eliminated -> {
                    val imposter = s.assignments.getValue(outcome.playerId).role == PlayerRole.IMPOSTER
                    Sus(mood = if (imposter) SusMood.HAPPY else SusMood.SHOCK, bodyColor = if (imposter) Success else com.imposter.party.ui.theme.MascotBody, size = 104.dp)
                    Text("${names[outcome.playerId]} is out", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                    Text(
                        if (imposter) "…and was an imposter!" else "…and was a civilian.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (imposter) Success else Warning,
                    )
                }
            }
            VoteBars(s, outcome.tally)
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(if (outcome is VoteOutcome.Tie) "Discuss again" else "Continue", onClick = onContinue)
    }
}

@Composable
private fun VoteBars(s: GameSession, tally: Map<String, Int>) {
    val max = tally.values.maxOrNull() ?: 1
    val reduced = LocalReducedMotion.current
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Card).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionHeader("Votes", ImposterIcons.Ballot, Primary)
        tally.entries.sortedByDescending { it.value }.forEachIndexed { i, (id, n) ->
            val top = n == max
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(s.players.first { it.id == id }.name, style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(90.dp), maxLines = 1)
                Box(Modifier.weight(1f).height(14.dp).clip(CircleShape).background(Track)) {
                    val grow = remember { Animatable(if (reduced) 1f else 0f) }
                    LaunchedEffect(Unit) { delay(120L * i); grow.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) }
                    Box(Modifier.fillMaxHeight().fillMaxWidth((n.toFloat() / max) * grow.value.coerceAtLeast(0.01f)).clip(CircleShape).background(if (top) Accent else Lavender))
                }
                Text("$n", style = MaterialTheme.typography.titleSmall, color = if (top) TextPrimary else TextMuted)
            }
        }
    }
}
