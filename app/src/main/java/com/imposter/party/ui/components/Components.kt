package com.imposter.party.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.AvatarColors
import com.imposter.party.ui.theme.Border
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Danger
import com.imposter.party.ui.theme.InputFill
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.Motion
import com.imposter.party.ui.theme.NavInactive
import com.imposter.party.ui.theme.OnAvatar
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.Success
import com.imposter.party.ui.theme.SurfaceRaised
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.TextSecondary
import com.imposter.party.ui.theme.Track

/**
 * Pill button. Primary ones get the darker inner bottom edge; on press the edge compresses from 5 to
 * 2dp while the label travels down with it, so the button reads as a key being pushed. Enabling and
 * disabling fades instead of snapping.
 */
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
    val reduced = LocalReducedMotion.current
    val player = rememberJiggPlayer()
    val press by animateFloatAsState(if (pressed && enabled) 1f else 0f, Motion.press(), label = "press")
    val bg by animateColorAsState(if (enabled) container else SurfaceRaised, Motion.fade(Motion.MEDIUM), label = "pillBg")
    val fg by animateColorAsState(if (enabled) content else TextMuted, Motion.fade(Motion.MEDIUM), label = "pillFg")
    val edge by animateFloatAsState(if (pressableEdge && enabled) 1f else 0f, Motion.fade(Motion.MEDIUM), label = "edge")
    Box(
        modifier
            .graphicsLayer {
                if (!reduced) {
                    val s = 1f - 0.03f * press
                    scaleX = s; scaleY = s
                }
            }
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(bg)
            .drawWithContent {
                drawContent()
                if (edge > 0f) {
                    val h = (5f - 3f * press).dp.toPx()
                    drawRect(Color.Black.copy(alpha = 0.22f * edge), Offset(0f, size.height - h), Size(size.width, h))
                }
            }
            .clickable(interaction, ripple(), enabled = enabled, role = Role.Button) { feedback.tapIcon(leadingIcon ?: trailingIcon, player); onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier
                .padding(horizontal = 20.dp)
                .graphicsLayer { translationY = if (pressableEdge) press * 2.dp.toPx() else 0f },
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leadingIcon?.let { AppIcon(it, fg, Modifier.size(22.dp), player) }
            Text(text, style = MaterialTheme.typography.titleLarge, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
            trailingIcon?.let { AppIcon(it, fg, Modifier.size(22.dp), player) }
        }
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

/** Destructive confirm (leave, clear, delete): white on `danger`, with the pressable edge. */
@Composable
fun DangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    height: Dp = 56.dp,
) = PillButton(text, onClick, modifier, true, Danger, Color.White, true, height, leadingIcon, null)

/** Round icon-only button (back, add, stepper). 44dp minimum touch target. White icon on violet. */
@Composable
fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = Card,
    tint: Color = if (container == Primary) Color.White else TextPrimary,
    size: Dp = 44.dp,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val feedback = LocalFeedback.current
    val player = rememberJiggPlayer()
    val bg by animateColorAsState(if (enabled) container else SurfaceRaised, Motion.fade(), label = "circleBg")
    val fg by animateColorAsState(if (enabled) tint else TextMuted, Motion.fade(), label = "circleFg")
    Box(
        modifier
            .pressScale(interaction, 0.92f)
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .clickable(interaction, ripple(), enabled = enabled, role = Role.Button) { feedback.tapIcon(icon, player); onClick() }
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        AppIcon(icon, fg, Modifier.size(size * 0.5f), player)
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

/**
 * Selectable chip (categories). 44dp tall; dips on press and fades between states. [icon] is a
 * tinted line icon; [art] a full-colour sticker (a category's art), drawn as is.
 */
@Composable
fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    art: ImageVector? = null,
) {
    val feedback = LocalFeedback.current
    val player = rememberJiggPlayer()
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(22.dp)
    val bg by animateColorAsState(if (selected) Primary else Card, Motion.fade(), label = "chip")
    val fg by animateColorAsState(if (selected) Color.White else TextPrimary, Motion.fade(), label = "chipText")
    val stroke by animateColorAsState(if (selected) Primary else Border, Motion.fade(), label = "chipBorder")
    Row(
        modifier
            .pressScale(interaction, 0.95f)
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(bg)
            .border(2.dp, stroke, shape)
            .clickable(interaction, ripple(), role = Role.RadioButton) { feedback.tapIcon(if (selected) null else icon, player) { select() }; onClick() }
            .semantics { this.selected = selected }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        icon?.let { AppIcon(it, fg, Modifier.size(16.dp), player) }
        art?.let { Image(it, contentDescription = null, modifier = Modifier.size(24.dp)) }
        Text(label, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}

/**
 * Segmented control on the inset track (difficulty, timer). A violet thumb slides to the chosen
 * segment. The white labels are a second layer clipped to the thumb, so each label turns white
 * exactly as the thumb passes under it rather than cross-fading on its own clock.
 */
@Composable
fun SegmentedControl(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val feedback = LocalFeedback.current
    val reduced = LocalReducedMotion.current
    val gap = 4.dp
    val position by animateFloatAsState(
        selectedIndex.coerceAtLeast(0).toFloat(),
        if (reduced) snap() else Motion.snappy(),
        label = "thumb",
    )
    // Left edge and width of the thumb, in px, for a track of [width].
    fun thumb(width: Float, gapPx: Float): Pair<Float, Float> {
        val segment = (width - gapPx * (options.size - 1)) / options.size
        return position * (segment + gapPx) to segment
    }
    Box(
        modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(Track)
            .padding(4.dp)
            .drawBehind {
                if (selectedIndex < 0) return@drawBehind
                val (x, w) = thumb(size.width, gap.toPx())
                drawRoundRect(Primary, Offset(x, 0f), Size(w, size.height), CornerRadius(size.height / 2))
            },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            options.forEachIndexed { i, label ->
                val on = i == selectedIndex
                Box(
                    Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.RadioButton) { feedback.select(); onSelect(i) }
                        .semantics { this.selected = on },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, style = MaterialTheme.typography.titleSmall, color = TextMuted)
                }
            }
        }
        // The same labels in white, visible only inside the thumb. Hidden from TalkBack and tests.
        Row(
            Modifier
                .matchParentSize()
                .clearAndSetSemantics { }
                .drawWithContent {
                    if (selectedIndex < 0) return@drawWithContent
                    val (x, w) = thumb(size.width, gap.toPx())
                    clipRect(left = x, right = x + w) { this@drawWithContent.drawContent() }
                },
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            options.forEach { label ->
                Box(Modifier.weight(1f).height(44.dp), contentAlignment = Alignment.Center) {
                    Text(label, style = MaterialTheme.typography.titleSmall, color = Color.White)
                }
            }
        }
    }
}

/** "CARD 3 OF 5" style progress: done, current, upcoming. Segments fade to their new state. */
@Composable
fun ProgressSegments(total: Int, current: Int, modifier: Modifier = Modifier, onHero: Boolean = false) {
    Row(modifier.widthIn(max = 320.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { i ->
            val target = when {
                i < current -> if (onHero) TextPrimary else Success
                i == current -> if (onHero) Color.White else Accent
                else -> if (onHero) Color.White.copy(alpha = 0.45f) else Border
            }
            val color by animateColorAsState(target, Motion.fade(Motion.MEDIUM), label = "segment")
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

/**
 * Pill-shaped single-line input. The border turns violet with a soft halo while focused, red on
 * [isError]. [contentDescription] names the field for TalkBack and tests.
 */
@Composable
fun PillTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    contentDescription: String = placeholder,
    height: Dp = 52.dp,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    centered: Boolean = false,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val stroke by animateColorAsState(
        when {
            isError -> Danger
            focused -> Accent
            else -> Border
        },
        Motion.fade(),
        label = "fieldBorder",
    )
    val halo by animateFloatAsState(if (focused && !isError) 1f else 0f, Motion.fade(), label = "fieldHalo")
    val hint by animateFloatAsState(if (focused) 0.45f else 1f, Motion.fade(), label = "fieldHint")
    @Suppress("DEPRECATION")
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = textStyle.copy(color = TextPrimary, textAlign = if (centered) TextAlign.Center else TextAlign.Start),
        cursorBrush = SolidColor(Accent),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interaction,
        modifier = modifier
            .height(height)
            .drawBehind {
                if (halo > 0f) {
                    val r = 4.dp.toPx()
                    drawRoundRect(
                        Accent.copy(alpha = 0.18f * halo),
                        topLeft = Offset(-r, -r),
                        size = Size(size.width + 2 * r, size.height + 2 * r),
                        cornerRadius = CornerRadius(size.height / 2 + r),
                    )
                }
            }
            .semantics { this.contentDescription = contentDescription },
        decorationBox = { inner ->
            Box(
                Modifier.fillMaxSize().clip(CircleShape).background(InputFill).border(2.dp, stroke, CircleShape).padding(horizontal = 20.dp),
                contentAlignment = if (centered) Alignment.Center else Alignment.CenterStart,
            ) {
                if (value.isEmpty()) Text(placeholder, style = textStyle, color = NavInactive, modifier = Modifier.graphicsLayer { alpha = hint })
                inner()
            }
        },
    )
}

/**
 * A number that rolls when it changes: up from below when it grows, down from above when it shrinks,
 * like a counter wheel. Used by the steppers. Reduce motion swaps it in place.
 */
@Composable
fun RollingNumber(value: Int, style: TextStyle, modifier: Modifier = Modifier, color: Color = TextPrimary) {
    val reduced = LocalReducedMotion.current
    AnimatedContent(
        targetState = value,
        modifier = modifier,
        contentAlignment = Alignment.Center,
        transitionSpec = {
            if (reduced) return@AnimatedContent EnterTransition.None togetherWith ExitTransition.None
            val up = targetState > initialState
            (slideInVertically(tween(Motion.SHORT + 40, easing = Motion.EaseOut)) { if (up) it else -it } + fadeIn(tween(Motion.SHORT))) togetherWith
                (slideOutVertically(tween(Motion.SHORT, easing = Motion.EaseOut)) { if (up) -it else it } + fadeOut(tween(Motion.PRESS))) using
                SizeTransform(clip = true)
        },
        label = "rollingNumber",
    ) { n ->
        Text("$n", style = style, color = color, textAlign = TextAlign.Center)
    }
}
