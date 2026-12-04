package com.imposter.party.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.SecondaryButton

@Composable
fun HomeScreen(
    onPlay: () -> Unit,
    onCustomWords: () -> Unit,
    onCategories: () -> Unit,
    onScoreboard: () -> Unit,
    onSettings: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(Modifier.weight(1f))
        Text("IMPOSTER", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.secondary)
        Text(
            "One phone. One secret word. Someone is lying.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))
        PrimaryButton("Play Game", onPlay)
        SecondaryButton("Custom Words", onCustomWords)
        SecondaryButton("Categories", onCategories)
        SecondaryButton("Scoreboard & History", onScoreboard)
        SecondaryButton("Settings", onSettings)
    }
}
