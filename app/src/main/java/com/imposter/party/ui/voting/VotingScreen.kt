package com.imposter.party.ui.voting

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imposter.party.domain.game.GameEngine
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.game.VoteOutcome
import com.imposter.party.ui.components.PlaceholderScreen
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.SecondaryButton
import com.imposter.party.ui.game.GameViewModel

// TODO(Phase 4): hand-off screen between voters, confirm step, animated tally.
@Composable
fun VotingScreen(game: GameViewModel) {
    val session by game.session.collectAsStateWithLifecycle()
    val s = session ?: return
    when (val phase = s.phase) {
        is GamePhase.Voting -> {
            val voter = GameEngine.currentVoter(s) ?: return
            PlaceholderScreen(
                title = "${voter.name}, cast your vote",
                phase = "Phase 4 — Private voting",
                description = "Pick who you think has a different word. Votes stay hidden until everyone has voted.",
            ) {
                GameEngine.eligibleTargets(s, voter.id).forEach { target ->
                    SecondaryButton(target.name, onClick = { game.submitVote(target.id) })
                }
            }
        }
        is GamePhase.VoteReveal -> {
            val names = s.players.associate { it.id to it.name }
            val outcome = phase.round.outcome
            val headline = when (outcome) {
                is VoteOutcome.Eliminated -> "${names[outcome.playerId]} is eliminated"
                is VoteOutcome.Tie -> "Tie — nobody is eliminated. Discuss and vote again."
            }
            PlaceholderScreen(title = headline, phase = "Votes", description = "") {
                outcome.tally.entries.sortedByDescending { it.value }.forEach { (id, n) -> Text("${names[id]}: $n") }
                PrimaryButton("Continue", game::continueAfterReveal)
            }
        }
        else -> Unit
    }
}
