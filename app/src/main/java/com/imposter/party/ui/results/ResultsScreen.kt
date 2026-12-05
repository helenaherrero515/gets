package com.imposter.party.ui.results

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.game.GameSession
import com.imposter.party.domain.game.VoteOutcome
import com.imposter.party.domain.models.Role
import com.imposter.party.domain.models.Team
import com.imposter.party.ui.components.HeroBackdrop
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.Pink
import com.imposter.party.ui.components.IconChip
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.PlayerAvatar
import com.imposter.party.ui.components.SectionHeader
import com.imposter.party.ui.components.enterStagger
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.SecondaryButton
import androidx.compose.runtime.LaunchedEffect
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.feedback.Sfx
import com.imposter.party.ui.game.GameViewModel
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Danger
import com.imposter.party.ui.theme.MascotBody
import com.imposter.party.ui.theme.Success
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.TextSecondary
import com.imposter.party.ui.theme.Track
import com.imposter.party.ui.theme.Warning

/** Results (issue #11). Mockup: docs/design/mockups/Results.dc.html. */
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

    Box(Modifier.fillMaxSize()) {
    HeroBackdrop(if (civiliansWon) Pink else Primary, Modifier.height(330.dp))
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp, vertical = 22.dp)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val onHero = if (civiliansWon) TextPrimary else androidx.compose.ui.graphics.Color.White
            Sus(mood = SusMood.HAPPY, bodyColor = if (civiliansWon) MascotBody else Orange, size = 120.dp)
            Text(if (civiliansWon) "Civilians win!" else "Imposters win!", style = MaterialTheme.typography.headlineLarge, color = onHero)
            Text(
                imposters.joinToString(" & ") { it.name } + if (imposters.size == 1) " was the imposter" else " were the imposters",
                style = MaterialTheme.typography.bodyLarge,
                color = onHero,
                modifier = Modifier.padding(bottom = 26.dp),
                textAlign = TextAlign.Center,
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WordTile("CIVILIANS", s.wordPair.mainWord, Success, ImposterIcons.Users, Modifier.weight(1f).enterStagger(0))
                WordTile("IMPOSTER CLUE", s.wordPair.clueWord, Warning, ImposterIcons.Mask, Modifier.weight(1f).enterStagger(1))
            }

            Section("Votes", ImposterIcons.Ballot, Modifier.enterStagger(2)) {
                s.rounds.forEach { round ->
                    val max = round.outcome.tally.values.maxOrNull() ?: 1
                    if (s.rounds.size > 1) Text("Round ${round.number}", style = MaterialTheme.typography.labelLarge, color = TextMuted)
                    round.outcome.tally.entries.sortedByDescending { it.value }.forEach { (id, n) ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(names.getValue(id), style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(88.dp), maxLines = 1)
                            Box(Modifier.weight(1f).height(14.dp).clip(CircleShape).background(Track)) {
                                Box(Modifier.fillMaxHeight().fillMaxWidth(n.toFloat() / max).clip(CircleShape).background(if (n == max) Accent else TextMuted))
                            }
                            Text("$n", style = MaterialTheme.typography.titleSmall, color = if (n == max) TextPrimary else TextMuted)
                        }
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
                Section("Points this game", ImposterIcons.Star, Modifier.enterStagger(3)) { Points(s, result.pointsEarned, indexOf) }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton("Play again", { onPlayAgain(s) }, modifier = Modifier.weight(1.2f))
            SecondaryButton("Home", onHome, modifier = Modifier.weight(1f), height = 62.dp, leadingIcon = ImposterIcons.Home)
        }
    }
    }
}

@Composable
private fun WordTile(label: String, word: String, color: androidx.compose.ui.graphics.Color, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(24.dp)).background(Card).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        IconChip(icon, color, 30.dp)
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextMuted)
        Text(word, style = MaterialTheme.typography.headlineSmall, color = color)
    }
}

@Composable
private fun Section(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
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
        s.players.sortedByDescending { points[it.id] ?: 0 }.forEach { p ->
            val pts = points[p.id] ?: 0
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(56.dp)) {
                PlayerAvatar(p.name, indexOf.getValue(p.id))
                Text(if (pts > 0) "+$pts" else "0", style = MaterialTheme.typography.titleSmall, color = if (pts > 0) Success else TextMuted)
                Text(p.name, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1)
            }
        }
    }
}
