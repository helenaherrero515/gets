package com.imposter.party.ui.discussion

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imposter.party.domain.game.GameEngine
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.ui.components.PlaceholderScreen
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.game.GameViewModel

// TODO(Phase 4): styled clue order list, optional timer (start/pause/reset).
@Composable
fun DiscussionScreen(game: GameViewModel) {
    val session by game.session.collectAsStateWithLifecycle()
    val s = session ?: return
    val phase = s.phase as? GamePhase.Discussion ?: return
    PlaceholderScreen(
        title = "Discussion — round ${phase.round}",
        phase = "Phase 4 — Discussion and Voting",
        description = "Give one clue each, in order. Don't say your word.",
    ) {
        GameEngine.speakingOrder(s, phase.round).forEachIndexed { i, p -> Text("${i + 1}. ${p.name}") }
        PrimaryButton("Start voting", game::startVoting)
    }
}
