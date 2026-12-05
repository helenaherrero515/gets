package com.imposter.party.ui.cards

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imposter.party.domain.game.GameEngine
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.models.Role
import com.imposter.party.ui.components.FlipSecretCard
import com.imposter.party.ui.components.HeroBackdrop
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.InfoNote
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.ProgressSegments
import com.imposter.party.ui.components.fadingEdges
import com.imposter.party.ui.components.rememberCardTurn
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.game.GameViewModel
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.Motion
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.TextPrimary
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
    val reduced = LocalReducedMotion.current
    val turn = rememberCardTurn()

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
            val scroll = rememberScrollState()
            Column(
                Modifier.weight(1f).fadingEdges(scroll).verticalScroll(scroll),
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
                    // The next player's name rises in, so the change of hands is obvious.
                    AnimatedContent(
                        targetState = holder.name,
                        transitionSpec = {
                            if (reduced) EnterTransition.None togetherWith ExitTransition.None
                            else (fadeIn(tween(Motion.MEDIUM, easing = Motion.EaseOut)) +
                                slideInVertically(tween(Motion.MEDIUM + 60, easing = Motion.EaseOut)) { it / 3 }) togetherWith
                                fadeOut(tween(90))
                        },
                        label = "holder",
                    ) { name ->
                        Text(name, style = MaterialTheme.typography.displayLarge, color = TextPrimary, textAlign = TextAlign.Center, maxLines = 2)
                    }
                }

                // Turns over on reveal; snaps face down on hide. Same motion for every role.
                FlipSecretCard(revealed, onReveal = reveal, turn = turn)

                if (revealed == null) {
                    InfoNote(ImposterIcons.EyeOff, Warning, "Only ${holder.name} looks.")
                } else {
                    // Same box, same height for both roles; only the sentence differs. It fades in as
                    // the card's face settles.
                    InfoNote(
                        ImposterIcons.Info,
                        Accent,
                        if (revealed.role == Role.IMPOSTER) "Caught? One guess at the word wins it."
                        else "Find who only has a clue.",
                        modifier = Modifier.heightIn(min = 64.dp).graphicsLayer { alpha = turn.faceProgress },
                    )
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
