package com.imposter.party.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.theme.AvatarColors
import com.imposter.party.ui.theme.Border
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.OnAvatar
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.SurfaceRaised
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.TextSecondary
import com.imposter.party.ui.theme.Track

/** Pill button. Primary ones get the darker inner bottom edge, which compresses while pressed. */
@Composable
private fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    container: Color,
    content: Color,
    pressableEdge: Boolean,
    height: Dp,
    leadingIcon: ImageVector?,
    trailingIcon: ImageVector?,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val feedback = LocalFeedback.current
    val edge = if (!pressableEdge || !enabled) 0.dp else if (pressed) 2.dp else 5.dp
    val reduced = LocalReducedMotion.current
    val scale by animateFloatAsState(if (pressed && !reduced) 0.97f else 1f, spring(stiffness = Spring.StiffnessMediumLow), label = "press")
    Row(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(if (enabled) container else SurfaceRaised)
            .drawWithContent {
                drawContent()
                if (edge > 0.dp) {
                    val h = edge.toPx()
                    drawRect(Color.Black.copy(alpha = 0.22f), Offset(0f, size.height - h), Size(size.width, h))
                }
            }
            .clickable(interaction, ripple(), enabled = enabled, role = Role.Button) { feedback.tap(); onClick() }
            .padding(horizontal = 20.dp)
            .offset { IntOffset(0, if (pressed && pressableEdge) 1.dp.roundToPx() else 0) },
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val tint = if (enabled) content else TextMuted
        leadingIcon?.let { Icon(it, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp)) }
        Text(text, style = MaterialTheme.typography.titleLarge, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
        trailingIcon?.let { Icon(it, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp)) }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    height: Dp = 62.dp,
) = PillButton(text, onClick, modifier, enabled, Primary, Color.White, true, height, leadingIcon, trailingIcon)

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    height: Dp = 60.dp,
) = PillButton(text, onClick, modifier, enabled, SurfaceRaised, TextPrimary, false, height, leadingIcon, null)

/** Round icon-only button (back, add, stepper). 44dp minimum touch target. */
@Composable
fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = Card,
    tint: Color = TextPrimary,
    size: Dp = 44.dp,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val feedback = LocalFeedback.current
    val scale by animateFloatAsState(if (pressed && !LocalReducedMotion.current) 0.9f else 1f, spring(stiffness = Spring.StiffnessMedium), label = "press")
    Box(
        modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .size(size)
            .clip(CircleShape)
            .background(if (enabled) container else SurfaceRaised)
            .clickable(interaction, ripple(), enabled = enabled, role = Role.Button) { feedback.tap(); onClick() }
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = if (enabled) tint else TextMuted, modifier = Modifier.size(size * 0.5f))
    }
}

fun avatarColor(index: Int): Color = AvatarColors[index.mod(AvatarColors.size)]

/**
 * Coloured circle with the player's initial. [index] is the player's setup position. Decorative:
 * the name is always shown beside it, so TalkBack skips the initial.
 */
@Composable
fun PlayerAvatar(name: String, index: Int, modifier: Modifier = Modifier, size: Dp = 44.dp, dimmed: Boolean = false) {
    Box(
        modifier
            .clearAndSetSemantics { }
            .size(size)
            .clip(CircleShape)
            .background(if (dimmed) SurfaceRaised else avatarColor(index))
            .drawWithContent {
                drawContent()
                if (!dimmed) {
                    val h = 4.dp.toPx() * (size / 46.dp)
                    drawRect(Color.Black.copy(alpha = 0.12f), Offset(0f, this.size.height - h), Size(this.size.width, h))
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            name.trim().take(1).uppercase(),
            style = MaterialTheme.typography.titleLarge.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize * (size / 46.dp)),
            color = if (dimmed) TextMuted else OnAvatar,
        )
    }
}

/** Selectable chip (categories). 44dp tall. */
@Composable
fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val feedback = LocalFeedback.current
    val bg by animateColorAsState(if (selected) Primary else Card, label = "chip")
    val fg by animateColorAsState(if (selected) Color.White else TextPrimary, label = "chipText")
    Row(
        modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .border(2.dp, if (selected) Primary else Border, RoundedCornerShape(22.dp))
            .clickable(role = Role.RadioButton) { feedback.select(); onClick() }
            .semantics { this.selected = selected }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        icon?.let { Icon(it, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp)) }
        Text(label, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}

/** Segmented control on the inset track (difficulty, timer). */
@Composable
fun SegmentedControl(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val feedback = LocalFeedback.current
    Row(
        modifier.fillMaxWidth().clip(CircleShape).background(Track).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { i, label ->
            val on = i == selectedIndex
            val segBg by animateColorAsState(if (on) Primary else Color.Transparent, label = "seg")
            Box(
                Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(segBg)
                    .clickable(role = Role.RadioButton) { feedback.select(); onSelect(i) }
                    .semantics { this.selected = on },
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = MaterialTheme.typography.titleSmall, color = if (on) Color.White else TextMuted)
            }
        }
    }
}

/** "CARD 3 OF 5" style progress: done, current, upcoming. */
@Composable
fun ProgressSegments(total: Int, current: Int, modifier: Modifier = Modifier, onHero: Boolean = false) {
    Row(modifier.widthIn(max = 320.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { i ->
            val color = when {
                i < current -> if (onHero) TextPrimary else com.imposter.party.ui.theme.Success
                i == current -> if (onHero) Color.White else com.imposter.party.ui.theme.Accent
                else -> if (onHero) Color.White.copy(alpha = 0.45f) else Border
            }
            Box(Modifier.weight(1f).widthIn(max = 36.dp).height(8.dp).clip(CircleShape).background(color))
        }
    }
}

/** Small note on the inset track with a leading icon. */
@Composable
fun InfoNote(icon: ImageVector, iconTint: Color, text: String, modifier: Modifier = Modifier, minLines: Int = 1) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Track).padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, minLines = minLines)
    }
}

/** Rounded content card on the card surface. */
@Composable
fun ContentCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Card).padding(16.dp)) { content() }
}

/** Small rounded label, e.g. "Round 1 · Vote". */
@Composable
fun Pill(text: String, modifier: Modifier = Modifier, leading: (@Composable RowScope.() -> Unit)? = null) {
    Row(
        modifier.clip(CircleShape).background(Card).padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke(this)
        Text(text, style = MaterialTheme.typography.bodySmall.copy(fontWeight = MaterialTheme.typography.titleSmall.fontWeight), color = TextSecondary, textAlign = TextAlign.Center)
    }
}
