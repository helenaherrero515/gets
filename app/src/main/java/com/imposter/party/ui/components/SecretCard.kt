package com.imposter.party.ui.components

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imposter.party.domain.models.Role as PlayerRole
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.SurfaceRaised
import com.imposter.party.ui.theme.Border
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.CardDots
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.TextSecondary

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
 * The word or clue, shrunk until its longest word fits on one line (no mid-word breaks) and the
 * whole phrase fits in two lines. Keeps every card the same size whatever the word.
 */
@Composable
private fun FittedWord(text: String, base: TextStyle, minSize: TextUnit = 22.sp) {
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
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
        Text(text, style = style, color = TextPrimary, textAlign = TextAlign.Center, maxLines = 2)
    }
}

/**
 * The revealed card. ONE composable for both roles: same frame, mascot, spacing and motion.
 * Only the text differs (plan §19.1).
 */
@Composable
fun SecretCard(role: PlayerRole, word: String, modifier: Modifier = Modifier) {
    val caps = MaterialTheme.typography.labelMedium
    val big = MaterialTheme.typography.displayMedium
    CardFrame(modifier) {
        Sus(mood = SusMood.SUS, size = 72.dp)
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

@Composable
private fun Divider() {
    Box(Modifier.padding(vertical = 6.dp).width(48.dp).height(4.dp).clip(CircleShape).background(Accent))
}
