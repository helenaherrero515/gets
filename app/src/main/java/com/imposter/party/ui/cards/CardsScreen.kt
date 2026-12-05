package com.imposter.party.ui.cards

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imposter.party.domain.game.GameEngine
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.models.Role
import com.imposter.party.ui.components.HeroBackdrop
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.components.HiddenCard
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.InfoNote
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.ProgressSegments
import com.imposter.party.ui.components.SecretCard
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.game.GameViewModel
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextSecondary
import com.imposter.party.ui.theme.Warning

/**
 * Pass the Phone → Secret Card (issue #5). Mockups: Pass.dc.html, Reveal.dc.html, ImposterReveal.dc.html.
 * Privacy rules: docs/offline-and-privacy.md#shared-device-secrecy.
 */
@Composable
fun CardsScreen(game: GameViewModel) {
    val session by game.session.collectAsStateWithLifecycle()
    val s = session ?: return
    val phase = s.phase as? GamePhase.CardDistribution ?: return
    val holder = s.players[phase.currentIndex]
    val revealed = GameEngine.revealedAssignment(s)
    val next = s.players.getOrNull(phase.currentIndex + 1)
    val feedback = LocalFeedback.current

    // Home button, app switcher, screen lock or a call: the word is hidden again (same player's turn).
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { game.hideCurrentCard() }

    // Identical cue for every reveal, whatever the role.
    val reveal = {
        feedback.reveal()
        game.revealCard()
    }

    Box(Modifier.fillMaxSize()) {
    HeroBackdrop(Orange, Modifier.height(330.dp))
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp, vertical = 22.dp)) {
    Column(
        Modifier.weight(1f).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "CARD ${phase.currentIndex + 1} OF ${s.players.size}",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = MaterialTheme.typography.labelMedium.letterSpacing * 0.5f),
                color = TextPrimary,
            )
            ProgressSegments(total = s.players.size, current = phase.currentIndex, onHero = true)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (revealed == null) "Pass the phone to" else "Keep it secret,",
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                color = TextPrimary,
            )
            Text(holder.name, style = MaterialTheme.typography.displayLarge, color = TextPrimary, textAlign = TextAlign.Center, maxLines = 2)
        }

        // The flip keys only on hidden/revealed, never on the role, so every card animates the same.
        val reduced = LocalReducedMotion.current
        AnimatedContent(
            targetState = revealed,
            contentKey = { it != null },
            transitionSpec = {
                // Hiding is instant: the word must never linger, not even for a fade.
                if (reduced || targetState == null) EnterTransition.None togetherWith ExitTransition.None
                else (fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.92f)) togetherWith ExitTransition.None
            },
            label = "card",
        ) { shown ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            if (shown == null) {
                HiddenCard(onReveal = reveal)
                InfoNote(
                    ImposterIcons.EyeOff,
                    Warning,
                    "Only ${holder.name} looks.",
                )
            } else {
                SecretCard(role = shown.role, word = shown.assignedWord)
                // Same box, same height for both roles; only the sentence differs.
                InfoNote(
                    ImposterIcons.Info,
                    Accent,
                    if (shown.role == Role.IMPOSTER) "Caught? One guess at the word wins it."
                    else "Find who only has a clue.",
                    // Same box for both roles, whatever the sentence length.
                    modifier = Modifier.heightIn(min = 64.dp),
                )
            }
            }
        }
    }
        Spacer(Modifier.height(16.dp))
        if (revealed == null) {
            PrimaryButton("I'm ${holder.name}, show me", onClick = reveal)
        } else {
            PrimaryButton(
                if (next != null) "Hide & pass to ${next.name}" else "Hide & start the round",
                onClick = game::hideCard,
                leadingIcon = ImposterIcons.EyeOff,
            )
        }
    }
}
}
