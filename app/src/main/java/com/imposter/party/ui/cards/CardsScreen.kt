package com.imposter.party.ui.cards

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imposter.party.domain.game.GameEngine
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.PrivacyCard
import com.imposter.party.ui.game.GameViewModel

/** Private card distribution. Privacy rules: docs/offline-and-privacy.md. */
@Composable
fun CardsScreen(game: GameViewModel) {
    val session by game.session.collectAsStateWithLifecycle()
    val s = session ?: return
    val holder = GameEngine.currentCardHolder(s) ?: return
    val revealed = GameEngine.revealedAssignment(s)

    // Leaving the app (home button, lock screen, app switcher) re-hides the word.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { game.hideCurrentCard() }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(holder.name, style = MaterialTheme.typography.headlineMedium)
        Text(
            if (revealed == null) "Pass the phone to ${holder.name}. Make sure no one else can see the screen."
            else "Memorise your word, then tap Hide.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PrivacyCard(
            word = revealed?.assignedWord,
            modifier = Modifier.weight(1f, fill = false).clickable(enabled = revealed == null) { game.revealCard() },
        )
        if (revealed != null) PrimaryButton("Hide & pass the phone", game::hideCard)
        else PrimaryButton("Reveal my word", game::revealCard)
    }
}
