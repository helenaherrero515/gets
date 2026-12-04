package com.imposter.party.ui.setup

import androidx.compose.runtime.Composable
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.SecondaryButton
import com.imposter.party.ui.components.PlaceholderScreen

// TODO(Phase 2): player list (add/edit/remove, 3–20), imposter count, live SetupValidator errors.
@Composable
fun SetupScreen(onNext: () -> Unit, onBack: () -> Unit) {
    PlaceholderScreen(
        title = "Player Setup",
        phase = "Phase 2 — Home and Player Setup",
        description = "Add 3–20 players, choose the number of imposters, and see the rules summary.",
    ) {
        PrimaryButton("Next: Words", onNext)
        SecondaryButton("Back", onBack)
    }
}
