package com.imposter.party.ui.scoreboard

import androidx.compose.runtime.Composable
import com.imposter.party.ui.components.PlaceholderScreen
import com.imposter.party.ui.components.SecondaryButton

@Composable
fun ScoreboardScreen(onBack: () -> Unit) {
    PlaceholderScreen(
        title = "Scoreboard & History",
        phase = "Phase 5 — Results and Persistence",
        description = "Player rankings, wins by team, games played and recent games. Clear with confirmation.",
    ) {
        SecondaryButton("Back", onBack)
    }
}
