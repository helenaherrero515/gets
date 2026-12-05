package com.imposter.party.ui.results

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.sp
import com.imposter.party.ui.components.FittedWord
import com.imposter.party.ui.theme.LocalEntranceGate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.game.GameSession
import com.imposter.party.domain.game.VoteOutcome
import com.imposter.party.domain.models.Role
import com.imposter.party.domain.models.Team
import com.imposter.party.ui.components.ConfettiBurst
import com.imposter.party.ui.components.Hero
import com.imposter.party.ui.components.IconChip
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.PlayerAvatar
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.SecondaryButton
import com.imposter.party.ui.components.SectionHeader
import com.imposter.party.ui.components.enterStagger
import com.imposter.party.ui.components.fadingEdges
import com.imposter.party.ui.components.popIn
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.feedback.Sfx
import com.imposter.party.ui.game.GameViewModel
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Danger
import com.imposter.party.ui.theme.MascotBody
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.Pink
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.Success
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.Warning
import com.imposter.party.ui.voting.VoteBarRow

/**
 * Results (issue #11). Mockup: docs/design/mockups/Results.dc.html. The hero scrolls with the page;
 * Sus pops in, the cards follow in a cascade and confetti fires once from both sides.
 */
@Composable
fun ResultsScreen(game: GameViewModel, onPlayAgain: (GameSession) -> Unit, onHome: () -> Unit) {
    val session by game.session.collectAsStateWithLifecycle()
    val s = session ?: return
    val result = (s.phase as? GamePhase.Finished)?.result ?: return
    val civiliansWon = result.winner == Team.CIVILIANS
    val feedback = LocalFeedback.current
    LaunchedEffect(s.id) { feedback.play(Sfx.WIN) }
    val imposters = s.players.filter { s.assignments.getValue(it.id).role == Role.IMPOSTER }
    val names = s.players.associate { it.id to it.name }
    val indexOf = s.players.withIndex().associate { (i, p) -> p.id to i }
    // A missed final guess opens "MALI!" on top of this screen: hold the entrance and the confetti
    // until it's closed, so the celebration isn't spent behind the dialog.
    val reaction by game.reaction.collectAsStateWithLifecycle()
    val clear = reaction == null
    val gate = remember { mutableStateOf(false) }
    LaunchedEffect(clear) {
        // One frame's grace: the reaction is posted a moment after the phase changes.
        if (clear) {
            withFrameNanos { }
            if (game.reaction.value == null) gate.value = true
        }
    }

    CompositionLocalProvider(LocalEntranceGate provides gate) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            val scroll = rememberScrollState()
            Column(
                // Scrolled content clears the status bar band instead of crowding its icons.
                Modifier.weight(1f)
                    .fadingEdges(scroll, top = 16.dp, topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                    .verticalScroll(scroll),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val onHero = if (civiliansWon) TextPrimary else Color.White
                Hero(if (civiliansWon) Pink else Primary) {
                    Sus(
                        mood = SusMood.HAPPY,
                        bodyColor = if (civiliansWon) MascotBody else Orange,
                        size = 120.dp,
                        modifier = Modifier.popIn(from = 0.5f),
                    )
                    Text(
                        if (civiliansWon) "Civilians win!" else "Imposters win!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = onHero,
                        modifier = Modifier.popIn(delayMillis = 140, from = 0.85f),
                    )
                    Text(
                        imposters.joinToString(" & ") { it.name } + if (imposters.size == 1) " was the imposter" else " were the imposters",
                        style = MaterialTheme.typography.bodyLarge,
                        color = onHero,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.enterStagger(4),
                    )
                }

                Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        WordTile("CIVILIANS", s.wordPair.mainWord, Success, ImposterIcons.Users, Modifier.weight(1f).enterStagger(5))
                        WordTile("IMPOSTER CLUE", s.wordPair.clueWord, Warning, ImposterIcons.Mask, Modifier.weight(1f).enterStagger(6))
                    }

                    Section("Votes", ImposterIcons.Ballot, Modifier.enterStagger(7)) {
                        s.rounds.forEach { round ->
                            val max = round.outcome.tally.values.maxOrNull() ?: 1
                            if (s.rounds.size > 1) Text("Round ${round.number}", style = MaterialTheme.typography.labelLarge, color = TextMuted)
                            round.outcome.tally.entries.sortedByDescending { it.value }.forEachIndexed { i, (id, n) ->
                                VoteBarRow(names.getValue(id), n, max, delayMillis = 450 + 90 * i.coerceAtMost(4))
                            }
                            Text(
                                when (val o = round.outcome) {
                                    is VoteOutcome.Eliminated -> "${names[o.playerId]} eliminated in round ${round.number}"
                                    is VoteOutcome.Tie -> "Round ${round.number} was a tie"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                            )
                        }
                        result.finalGuesses.forEach { g ->
                            Text(
                                "${names[g.imposterId]} guessed “${g.guess}”: ${if (g.correct) "correct!" else "wrong"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (g.correct) Success else Danger,
                            )
                        }
                    }

                    if (s.settings.scoreTracking) {
                        Section("Points this game", ImposterIcons.Star, Modifier.enterStagger(8)) { Points(s, result.pointsEarned, indexOf) }
                    }
                }
            }
            Row(
                Modifier.navigationBarsPadding().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PrimaryButton("Play again", { onPlayAgain(s) }, modifier = Modifier.weight(1.2f))
                SecondaryButton("Home", onHome, modifier = Modifier.weight(1f), height = 62.dp, leadingIcon = ImposterIcons.Home)
            }
        }
        // Over everything, but it never takes a tap.
        ConfettiBurst(Modifier.fillMaxSize(), start = clear, delayMillis = 250, originY = 0.3f)
    }
    }
}

@Composable
private fun WordTile(label: String, word: String, color: Color, icon: ImageVector, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(24.dp)).background(Card).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        IconChip(icon, color, 30.dp)
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextMuted)
        // Long words shrink to fit on one line rather than breaking mid-word.
        FittedWord(word, MaterialTheme.typography.headlineSmall, minSize = 15.sp, color = color, centered = false)
    }
}

@Composable
private fun Section(title: String, icon: ImageVector, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Card).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionHeader(title, icon, Primary)
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Points(s: GameSession, points: Map<String, Int>, indexOf: Map<String, Int>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        s.players.sortedByDescending { points[it.id] ?: 0 }.forEachIndexed { i, p ->
            val pts = points[p.id] ?: 0
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(56.dp).popIn(delayMillis = 700 + 70 * i.coerceAtMost(8), from = 0.6f)) {
                PlayerAvatar(p.name, indexOf.getValue(p.id))
                Text(if (pts > 0) "+$pts" else "0", style = MaterialTheme.typography.titleSmall, color = if (pts > 0) Success else TextMuted)
                Text(p.name, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1)
            }
        }
    }
}
