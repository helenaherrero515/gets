package com.imposter.party.ui.words

import androidx.compose.runtime.Composable
import com.imposter.party.ui.components.PlaceholderScreen
import com.imposter.party.ui.components.SecondaryButton

@Composable
fun WordsScreen(onBack: () -> Unit) {
    PlaceholderScreen(
        title = "Custom Words",
        phase = "Phase 5 — Custom words and categories",
        description = "Add, edit and delete word pairs; create and rename categories. Stored on this device only.",
    ) {
        SecondaryButton("Back", onBack)
    }
}
