package com.imposter.party.ui.finalguess

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.InfoNote
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.game.GameViewModel
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.Border
import com.imposter.party.ui.theme.InputFill
import com.imposter.party.ui.theme.NavInactive
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.TextSecondary

/**
 * Final Guess (issue #10): the caught imposter gets one guess at the main word. A correct guess wins
 * it for the imposters (+2 bonus). Case and extra spaces are ignored. No mockup; built from the
 * design system.
 */
@Composable
fun FinalGuessScreen(game: GameViewModel) {
    val session by game.session.collectAsStateWithLifecycle()
    val s = session ?: return
    val phase = s.phase as? GamePhase.FinalGuess ?: return
    val name = s.players.first { it.id == phase.imposterId }.name
    var guess by rememberSaveable(phase.imposterId) { mutableStateOf("") }
    val feedback = LocalFeedback.current
    val submit = { if (guess.isNotBlank()) { feedback.lock(); game.submitFinalGuess(guess) } }

    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().padding(horizontal = 20.dp, vertical = 22.dp)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Sus(mood = SusMood.SUS, size = 120.dp)
            Text("Caught you, $name!", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            Text(
                "Guess the word to steal the win.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )
            BasicTextField(
                value = guess,
                onValueChange = { guess = it.take(40) },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, textAlign = TextAlign.Center),
                cursorBrush = SolidColor(Accent),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth().height(60.dp).semantics { contentDescription = "Your guess" },
                decorationBox = { inner ->
                    Box(
                        Modifier.fillMaxSize().background(InputFill, CircleShape).border(2.dp, Border, CircleShape).padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (guess.isEmpty()) Text("The word is…", style = MaterialTheme.typography.titleLarge, color = NavInactive)
                        inner()
                    }
                },
            )
            InfoNote(ImposterIcons.Info, Accent, "One try. Capitals don't matter.")
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton("Lock in my guess", onClick = submit, enabled = guess.isNotBlank(), leadingIcon = ImposterIcons.Lock)
    }
}
