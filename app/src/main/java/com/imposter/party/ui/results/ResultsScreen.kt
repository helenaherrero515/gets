package com.imposter.party.ui.results

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.ui.components.PlaceholderScreen
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.SecondaryButton
import com.imposter.party.ui.game.GameViewModel

// TODO(#11): styled results per docs/design/mockups/Results.dc.html.
@Composable
fun ResultsScreen(game: GameViewModel, onPlayAgain: () -> Unit, onHome: () -> Unit) {
    val session by game.session.collectAsStateWithLifecycle()
    val s = session ?: return
    val result = (s.phase as? GamePhase.Finished)?.result ?: return
    PlaceholderScreen(
        title = "${result.winner.name.lowercase().replaceFirstChar { it.uppercase() }} win!",
        phase = "Civilians: ${s.wordPair.mainWord} · Imposter clue: ${s.wordPair.clueWord}",
        description = "",
    ) {
        s.players.forEach { p ->
            val role = s.assignments.getValue(p.id).role.name.lowercase()
            Text("${p.name} — $role — +${result.pointsEarned[p.id] ?: 0}")
        }
        PrimaryButton("Play again", onPlayAgain)
        SecondaryButton("Home", onHome)
    }
}
