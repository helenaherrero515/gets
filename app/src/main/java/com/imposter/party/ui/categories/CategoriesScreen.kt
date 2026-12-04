package com.imposter.party.ui.categories

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.imposter.party.domain.models.GameSettings
import com.imposter.party.ui.components.PlaceholderScreen
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.SecondaryButton
import com.imposter.party.ui.game.GameViewModel

// TODO(Phase 2): category list (built-in, custom, Random), difficulty, custom-words toggle.
// The game is started here with sample players until SetupScreen passes real ones.
@Composable
fun CategoriesScreen(game: GameViewModel, onBack: () -> Unit) {
    var noWords by remember { mutableStateOf(false) }
    PlaceholderScreen(
        title = "Words & Category",
        phase = "Phase 2 — Category selection",
        description = "Pick a category and difficulty. Secret words are never shown here.",
    ) {
        if (noWords) Text("No word pairs match these settings yet.")
        PrimaryButton("Start sample game (5 players)", onClick = {
            game.startGame((1..5).map { "Player $it" }, GameSettings()) { started -> noWords = !started }
        })
        SecondaryButton("Back", onBack)
    }
}
