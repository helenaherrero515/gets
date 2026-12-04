package com.imposter.party.ui.settings

import androidx.compose.runtime.Composable
import com.imposter.party.ui.components.PlaceholderScreen
import com.imposter.party.ui.components.SecondaryButton

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    PlaceholderScreen(
        title = "Settings",
        phase = "Phase 6 — Polish",
        description = "Sound, haptics, reduced motion, meme reactions, default game settings, and reset local data.",
    ) {
        SecondaryButton("Back", onBack)
    }
}
