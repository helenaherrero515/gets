package com.imposter.party.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.game.GameSession
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.SecondaryButton
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextSecondary

// TODO(#24): full Home layout and bottom navigation per docs/design/mockups/Main.dc.html.
@Composable
fun HomeScreen(
    savedGame: GameSession?,
    onResume: () -> Unit,
    onDiscard: () -> Unit,
    onPlay: () -> Unit,
    onCustomWords: () -> Unit,
    onScoreboard: () -> Unit,
    onSettings: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Sus(mood = SusMood.SUS, size = 50.dp)
            Text("Imposter", style = MaterialTheme.typography.displaySmall)
        }
        Text("One phone. One secret word. Someone is bluffing.", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)

        savedGame?.let { ResumeCard(it, onResume, onDiscard) }

        Spacer(Modifier.padding(4.dp))
        PrimaryButton("Play game", onPlay, trailingIcon = ImposterIcons.ArrowRight)
        SecondaryButton("Word vault", onCustomWords, leadingIcon = ImposterIcons.Vault)
        SecondaryButton("Scores", onScoreboard, leadingIcon = ImposterIcons.Scores)
        SecondaryButton("Settings", onSettings, leadingIcon = ImposterIcons.Settings)
    }
}

/** A game interrupted by an accidental close (issue #4). */
@Composable
private fun ResumeCard(saved: GameSession, onResume: () -> Unit, onDiscard: () -> Unit) {
    val where = when (val p = saved.phase) {
        is GamePhase.CardDistribution -> "Dealing cards · ${p.currentIndex} of ${saved.players.size} seen"
        is GamePhase.Discussion -> "Round ${p.round} · clues"
        is GamePhase.Voting -> "Round ${p.round} · voting"
        is GamePhase.VoteReveal -> "Round ${p.round.number} · results"
        is GamePhase.FinalGuess -> "Final guess"
        is GamePhase.Finished -> "Finished"
    }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Card).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Sus(mood = SusMood.WINK, size = 52.dp)
            Column {
                Text("Game in progress", style = MaterialTheme.typography.titleLarge)
                Text("${saved.players.size} players · $where", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton("Resume", onResume, modifier = Modifier.weight(1.2f), height = 56.dp)
            SecondaryButton("Discard", onDiscard, modifier = Modifier.weight(1f), height = 56.dp)
        }
    }
}
