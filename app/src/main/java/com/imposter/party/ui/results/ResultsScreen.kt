package com.imposter.party.ui.results

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.ui.components.PlaceholderScreen
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.SecondaryButton
import com.imposter.party.ui.game.GameViewModel

// TODO(Phase 5): styled results — winner banner, roles, both words, vote history, points.
@Composable
fun ResultsScreen(game: GameViewModel, onPlayAgain: () -> Unit, onHome: () -> Unit) {
    val session by game.session.collectAsStateWithLifecycle()
    val s = session ?: return
    val names = s.players.associate { it.id to it.name }
    when (val phase = s.phase) {
        is GamePhase.FinalGuess -> {
            var guess by rememberSaveable { mutableStateOf("") }
            PlaceholderScreen(
                title = "${names[phase.imposterId]} was an imposter!",
                phase = "Final guess",
                description = "One chance: guess the civilians' word to steal the win.",
            ) {
                OutlinedTextField(guess, { guess = it }, Modifier.fillMaxWidth(), label = { Text("Civilians' word") }, singleLine = true)
                PrimaryButton("Submit guess", { game.submitFinalGuess(guess) }, enabled = guess.isNotBlank())
            }
        }
        is GamePhase.Finished -> {
            val result = phase.result
            PlaceholderScreen(
                title = "${result.winner.name.lowercase().replaceFirstChar { it.uppercase() }} win!",
                phase = "Civilians: ${s.wordPair.mainWord} · Imposters: ${s.wordPair.imposterWord}",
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
        else -> Unit
    }
}
