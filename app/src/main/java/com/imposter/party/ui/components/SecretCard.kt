package com.imposter.party.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imposter.party.domain.models.PlayerAssignment
import com.imposter.party.domain.models.Role as PlayerRole
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.Border
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.CardDots
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.SurfaceRaised
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.sin

private val CardShape = RoundedCornerShape(36.dp)

/**
 * The 300 × 380 card frame shared by the hidden card and both revealed cards, so a bystander can't
 * tell roles apart by size, colour or mascot (docs/game-rules.md#secret-cards).
 */
@Composable
private fun CardFrame(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .widthIn(max = 300.dp)
            .fillMaxWidth()
            .aspectRatio(300f / 380f)
            .shadow(18.dp, CardShape, ambientColor = Accent, spotColor = Accent)
            .clip(CardShape)
            .background(Card)
            .drawBehind {
                val step = 18.dp.toPx()
                val r = 1.6.dp.toPx()
                var y = step / 2
                while (y < size.height) {
                    var x = step / 2
                    while (x < size.width) {
                        drawCircle(CardDots, r, Offset(x, y)); x += step
                    }
                    y += step
                }
            }
            .border(3.dp, Border, CardShape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        content = content,
    )
}

/** Face-down card on the Pass the Phone screen. */
@Composable
fun HiddenCard(onReveal: () -> Unit, modifier: Modifier = Modifier) {
    CardFrame(modifier.clearAndSetSemantics { contentDescription = "Tap to reveal your word"; role = Role.Button }, onClick = onReveal) {
        Sus(mood = SusMood.SUS, size = 150.dp)
        Row(
            Modifier.padding(top = 8.dp).clip(CircleShape)
                .background(SurfaceRaised).padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(ImposterIcons.Lock, contentDescription = null, tint = Accent, modifier = Modifier.size(20.dp))
            Text("Tap to reveal", style = MaterialTheme.typography.titleSmall.copy(fontSize = 18.sp), color = TextPrimary)
        }
    }
}

/**
 * Sealed ballot on the vote hand-off. The same card frame as the secret card, so passing the phone
 * always looks alike; tapping it opens the ballot.
 */
@Composable
fun BallotCard(onOpen: () -> Unit, modifier: Modifier = Modifier) {
    CardFrame(modifier.clearAndSetSemantics { contentDescription = "Tap to vote"; role = Role.Button }, onClick = onOpen) {
        Sus(mood = SusMood.SHOCK, size = 150.dp)
        Row(
            Modifier.padding(top = 8.dp).clip(CircleShape)
                .background(SurfaceRaised).padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(ImposterIcons.Ballot, contentDescription = null, tint = Accent, modifier = Modifier.size(20.dp))
            Text("Tap to vote", style = MaterialTheme.typography.titleSmall.copy(fontSize = 18.sp), color = TextPrimary)
        }
    }
}

/**
 * The word or clue, shrunk until its longest word fits on one line (no mid-word breaks) and the
 * whole phrase fits in two lines. Keeps every card the same size whatever the word.
 */
@Composable
internal fun FittedWord(
    text: String,
    base: TextStyle,
    minSize: TextUnit = 22.sp,
    color: Color = TextPrimary,
    centered: Boolean = true,
) {
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = if (centered) Alignment.Center else Alignment.CenterStart) {
        val measurer = rememberTextMeasurer()
        val maxPx = constraints.maxWidth
        val style = remember(text, base, maxPx) {
            var size = base.fontSize
            val longest = text.split(' ').maxByOrNull { it.length } ?: text
            while (size > minSize) {
                val st = base.copy(fontSize = size, lineHeight = size * 1.05f)
                val word = measurer.measure(longest, st, maxLines = 1, softWrap = false)
                val all = measurer.measure(text, st, constraints = Constraints(maxWidth = maxPx))
                if (word.size.width <= maxPx && all.lineCount <= 2) return@remember st
                size *= 0.92f
            }
            base.copy(fontSize = minSize, lineHeight = minSize * 1.05f)
        }
        Text(text, style = style, color = color, textAlign = if (centered) TextAlign.Center else TextAlign.Start, maxLines = 2)
    }
}

/**
 * The revealed card. ONE composable for both roles: same frame, mascot, spacing and motion.
 * Only the text differs (plan §19.1). Sus is pinned to the top so it sits in exactly the same
 * spot on both cards; the text block is centred in the space below it.
 */
@Composable
fun SecretCard(role: PlayerRole, word: String, modifier: Modifier = Modifier) {
    val caps = MaterialTheme.typography.labelMedium
    val big = MaterialTheme.typography.displayMedium
    CardFrame(modifier) {
        Sus(mood = SusMood.SUS, size = 72.dp)
        Column(
            Modifier.weight(1f).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        ) {
            when (role) {
                PlayerRole.CIVILIAN -> {
                    Text("YOUR WORD", style = caps, color = TextMuted)
                    FittedWord(word, big.copy(fontSize = 58.sp))
                    Divider()
                    Text("Give a clue about it without saying the word.", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp), color = TextSecondary, textAlign = TextAlign.Center)
                }
                PlayerRole.IMPOSTER -> {
                    Text("YOU ARE THE", style = caps, color = TextMuted)
                    Text("Imposter", style = big, color = TextPrimary, textAlign = TextAlign.Center)
                    Divider()
                    Text("YOUR CLUE", style = caps, color = TextMuted)
                    FittedWord(word, MaterialTheme.typography.headlineLarge)
                    Text("Blend in and work out the word from everyone's clues.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

/**
 * How far the pass-the-phone card has turned: 0° face down, 180° face up. Lets the screen fade
 * the note under the card in step with the flip.
 */
class CardTurn internal constructor(internal val angle: Animatable<Float, AnimationVector1D>) {
    /** 0 until the card is edge-on, then rising to 1 as the face settles. */
    val faceProgress: Float get() = ((angle.value - 90f) / 90f).coerceIn(0f, 1f)
}

@Composable
fun rememberCardTurn(): CardTurn = remember { CardTurn(Animatable(0f)) }

/**
 * The pass-the-phone card. Revealing turns it over in 3D, lifting slightly mid-turn like a card
 * picked up off a table. The secret face is only composed once the card is past edge-on, and the
 * flip is identical for both roles. Hiding is instant, never animated: the word must not linger,
 * so the card is simply face down again for the next player. Reduce motion skips the turn.
 */
@Composable
fun FlipSecretCard(revealed: PlayerAssignment?, onReveal: () -> Unit, modifier: Modifier = Modifier, turn: CardTurn = rememberCardTurn()) {
    val reduced = LocalReducedMotion.current
    val isRevealed = revealed != null
    LaunchedEffect(isRevealed) {
        when {
            !isRevealed -> turn.angle.snapTo(0f)
            reduced -> turn.angle.snapTo(180f)
            // ~310ms to face up, then an ~8° overshoot that settles: a card with weight, not a slide.
            else -> turn.angle.animateTo(180f, spring(dampingRatio = 0.7f, stiffness = 110f))
        }
    }
    val pastEdge: State<Boolean> = remember { derivedStateOf { turn.angle.value >= 90f } }
    Box(
        modifier.graphicsLayer {
            val a = if (isRevealed) turn.angle.value else 0f
            rotationY = a
            cameraDistance = 14f * density
            val lift = 1f + 0.08f * sin(a / 180f * PI.toFloat())
            scaleX = lift; scaleY = lift
        },
        contentAlignment = Alignment.Center,
    ) {
        if (revealed != null && pastEdge.value) {
            // Drawn turned around, so it reads the right way once the card is over.
            SecretCard(revealed.role, revealed.assignedWord, Modifier.graphicsLayer { rotationY = 180f })
        } else {
            HiddenCard(onReveal)
        }
    }
}

@Composable
private fun Divider() {
    Box(Modifier.padding(vertical = 6.dp).width(48.dp).height(4.dp).clip(CircleShape).background(Accent))
}
