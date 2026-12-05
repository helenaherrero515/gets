package com.imposter.party.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imposter.party.domain.models.PlayerAssignment
import com.imposter.party.domain.models.Role as PlayerRole
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.CardDots
import com.imposter.party.ui.theme.ImposterRed
import com.imposter.party.ui.theme.ImposterRedDeep
import com.imposter.party.ui.theme.ImposterRedLight
import com.imposter.party.ui.theme.Lavender
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.Motion
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.Pink
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.SurfaceRaised
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val CardShape = RoundedCornerShape(36.dp)
private val Gold = Color(0xFFFFD166)

/** What a card frame shows: the violet back (secret card and ballot), or one role's face. */
private enum class Face { BACK, CIVILIAN, IMPOSTER }

/**
 * The 300 × 380 card frame shared by the face-down card, both faces and the ballot, so every card
 * is exactly the same size. The back is violet, the civilian face white, and the imposter face red
 * (docs/adr/0006-imposter-card-is-red.md). [shine] sweeps a band of light across the back.
 */
@Composable
private fun CardFrame(
    face: Face,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shine: State<Float>? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val glow = when (face) {
        Face.BACK -> Primary
        Face.CIVILIAN -> Accent
        Face.IMPOSTER -> ImposterRed
    }
    Column(
        modifier
            .widthIn(max = 300.dp)
            .fillMaxWidth()
            .aspectRatio(300f / 380f)
            .shadow(20.dp, CardShape, ambientColor = glow, spotColor = glow)
            .clip(CardShape)
            .drawWithContent {
                drawFace(face)
                drawContent()
                shine?.let { drawShine(it.value) }
            }
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        content = content,
    )
}

private fun DrawScope.drawFace(face: Face) {
    val w = size.width
    val susCentre = Offset(w / 2, 60.dp.toPx())
    when (face) {
        Face.BACK -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9))))
            lattice(Color.White.copy(alpha = 0.08f), 26.dp.toPx())
            // A light medallion, so the violet mascot stands out from the violet back.
            val medallion = Offset(w / 2, size.height * 0.41f)
            drawCircle(Color.White.copy(alpha = 0.16f), w * 0.36f, medallion)
            drawCircle(SurfaceRaised, w * 0.3f, medallion)
            drawCircle(Color.White, w * 0.3f, medallion, style = Stroke(3.dp.toPx()))
            innerBorder(Color.White.copy(alpha = 0.35f))
            cornerSparkles(Color.White.copy(alpha = 0.8f))
        }
        Face.CIVILIAN -> {
            drawRect(Brush.verticalGradient(listOf(Color.White, Color(0xFFF6F0FF))))
            dots(CardDots)
            drawCircle(SurfaceRaised, 46.dp.toPx(), susCentre)
            innerBorder(Lavender.copy(alpha = 0.9f), 3.dp)
            confettiRing(Offset(38.dp.toPx(), 42.dp.toPx()), 7.dp.toPx(), Pink.copy(alpha = 0.55f))
            confettiTriangle(Offset(w - 40.dp.toPx(), 44.dp.toPx()), 7.dp.toPx(), Orange.copy(alpha = 0.7f), 18f)
            confettiSquiggle(Offset(30.dp.toPx(), size.height - 40.dp.toPx()), 26.dp.toPx(), Accent.copy(alpha = 0.45f))
            drawCircle(Pink.copy(alpha = 0.5f), 3.5.dp.toPx(), Offset(w - 38.dp.toPx(), size.height - 42.dp.toPx()))
        }
        Face.IMPOSTER -> {
            drawRect(Brush.verticalGradient(listOf(ImposterRed, ImposterRedDeep)))
            stripes(Color.White.copy(alpha = 0.06f), 30.dp.toPx(), 12.dp.toPx())
            drawCircle(Color.White.copy(alpha = 0.16f), 46.dp.toPx(), susCentre)
            drawCircle(Color.White.copy(alpha = 0.22f), 46.dp.toPx(), susCentre, style = Stroke(2.dp.toPx()))
            innerBorder(Color.White.copy(alpha = 0.38f))
            cornerSparkles(Gold.copy(alpha = 0.85f))
        }
    }
}

private fun DrawScope.lattice(color: Color, step: Float) {
    val h = size.height
    var x = -h
    while (x < size.width + h) {
        drawLine(color, Offset(x, 0f), Offset(x + h, h), 1.5.dp.toPx())
        drawLine(color, Offset(x, h), Offset(x + h, 0f), 1.5.dp.toPx())
        x += step
    }
}

private fun DrawScope.stripes(color: Color, step: Float, width: Float) {
    val h = size.height
    var x = -h
    while (x < size.width) {
        drawLine(color, Offset(x, h), Offset(x + h, 0f), width)
        x += step
    }
}

private fun DrawScope.dots(color: Color) {
    val step = 18.dp.toPx()
    val r = 1.6.dp.toPx()
    var y = step / 2
    while (y < size.height) {
        var x = step / 2
        while (x < size.width) {
            drawCircle(color, r, Offset(x, y)); x += step
        }
        y += step
    }
}

private fun DrawScope.innerBorder(color: Color, stroke: Dp = 2.5.dp) {
    val inset = 12.dp.toPx()
    drawRoundRect(
        color,
        topLeft = Offset(inset, inset),
        size = Size(size.width - 2 * inset, size.height - 2 * inset),
        cornerRadius = CornerRadius(26.dp.toPx()),
        style = Stroke(stroke.toPx()),
    )
}

private fun DrawScope.cornerSparkles(color: Color) {
    val i = 30.dp.toPx()
    val r = 6.dp.toPx()
    listOf(Offset(i, i), Offset(size.width - i, i), Offset(i, size.height - i), Offset(size.width - i, size.height - i))
        .forEach { sparkle(it, r, color) }
}

/** A four-pointed twinkle. */
private fun DrawScope.sparkle(c: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(c.x, c.y - r)
        quadraticTo(c.x, c.y, c.x + r, c.y)
        quadraticTo(c.x, c.y, c.x, c.y + r)
        quadraticTo(c.x, c.y, c.x - r, c.y)
        quadraticTo(c.x, c.y, c.x, c.y - r)
        close()
    }
    drawPath(p, color)
}

/** A band of light that crosses the card in the first 40% of each loop, then rests. */
private fun DrawScope.drawShine(t: Float) {
    val p = t / 0.4f
    if (p >= 1f) return
    val w = size.width
    val h = size.height
    val band = 46.dp.toPx()
    val x = -w * 0.6f + p * w * 2.2f
    rotate(22f, Offset(w / 2, h / 2)) {
        drawRect(
            Brush.horizontalGradient(
                listOf(Color.Transparent, Color.White.copy(alpha = 0.24f), Color.Transparent),
                startX = x - band,
                endX = x + band,
            ),
            topLeft = Offset(x - band, -h),
            size = Size(band * 2, h * 3),
        )
    }
}

/** A slow 0→1 loop for the card back's float and shine. Null with Reduce motion. */
@Composable
private fun rememberIdle(durationMillis: Int = 4200): State<Float>? {
    if (LocalReducedMotion.current) return null
    return rememberInfiniteTransition(label = "cardIdle")
        .animateFloat(0f, 1f, infiniteRepeatable(tween(durationMillis, easing = LinearEasing)), label = "idle")
}

/** Face-down card on the Pass the Phone screen: the violet back, with a shine that sweeps across it. */
@Composable
fun HiddenCard(onReveal: () -> Unit, modifier: Modifier = Modifier) {
    val shine = rememberIdle(3600)
    CardFrame(
        Face.BACK,
        modifier.clearAndSetSemantics { contentDescription = "Tap to reveal your word"; role = Role.Button },
        onClick = onReveal,
        shine = shine,
    ) {
        Sus(mood = SusMood.SUS, size = 150.dp)
        BackPill(ImposterIcons.Lock, "Tap to reveal")
    }
}

/**
 * Sealed ballot on the vote hand-off. The same card back as the secret card, so passing the phone
 * always looks alike; tapping it opens the ballot.
 */
@Composable
fun BallotCard(onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val shine = rememberIdle(3600)
    CardFrame(
        Face.BACK,
        modifier.clearAndSetSemantics { contentDescription = "Tap to vote"; role = Role.Button },
        onClick = onOpen,
        shine = shine,
    ) {
        Sus(mood = SusMood.SHOCK, size = 150.dp)
        BackPill(ImposterIcons.Ballot, "Tap to vote")
    }
}

@Composable
private fun BackPill(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        Modifier.padding(top = 8.dp).clip(CircleShape).background(Color.White)
            .drawWithContent {
                drawContent()
                val h = 4.dp.toPx()
                drawRect(Color.Black.copy(alpha = 0.10f), Offset(0f, size.height - h), Size(size.width, h))
            }
            .padding(horizontal = 22.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
        Text(text, style = MaterialTheme.typography.titleSmall.copy(fontSize = 18.sp), color = TextPrimary)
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
 * The revealed card. One frame for both roles, with Sus pinned to the top in the same spot; the
 * text block is centred below it. Civilians get the white face and their word; the imposter gets
 * the red face, "Imposter" stamped across it and the clue on a white tag. As the face lands, the
 * headline stamps in (from 160%) or the word pops (from 80%).
 */
@Composable
fun SecretCard(role: PlayerRole, word: String, modifier: Modifier = Modifier) {
    val caps = MaterialTheme.typography.labelMedium
    val big = MaterialTheme.typography.displayMedium
    val reduced = LocalReducedMotion.current
    val stamp = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (reduced) return@LaunchedEffect
        delay(110)
        stamp.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 420f))
    }
    when (role) {
        PlayerRole.CIVILIAN -> CardFrame(Face.CIVILIAN, modifier) {
            Sus(mood = SusMood.HAPPY, size = 72.dp)
            Column(
                Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            ) {
                Text(
                    "YOUR WORD",
                    style = caps,
                    color = Color.White,
                    modifier = Modifier.clip(CircleShape).background(Primary).padding(horizontal = 14.dp, vertical = 5.dp),
                )
                Box(Modifier.graphicsLayer { popFrom(stamp.value, 0.8f) }) {
                    FittedWord(word, big.copy(fontSize = 58.sp))
                }
                Squiggle(Accent)
                Text("Clue it. Don't say it.", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp), color = TextSecondary, textAlign = TextAlign.Center)
            }
        }
        PlayerRole.IMPOSTER -> CardFrame(Face.IMPOSTER, modifier) {
            Sus(mood = SusMood.SUS, size = 72.dp)
            Column(
                Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            ) {
                Text("YOU ARE THE", style = caps, color = Color.White)
                Text(
                    "Imposter",
                    style = big,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        popFrom(stamp.value, 1.6f)
                        rotationZ = -4f
                    },
                )
                Column(
                    Modifier
                        .padding(top = 4.dp)
                        .graphicsLayer { rotationZ = 2f }
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("YOUR CLUE", style = caps, color = ImposterRed)
                    FittedWord(word, MaterialTheme.typography.headlineLarge, minSize = 18.sp)
                }
                Text("Blend in. Guess the word.", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp), color = Color.White, textAlign = TextAlign.Center)
            }
        }
    }
}

/** Scale/alpha for a pop that starts at [from] (above 1 = a stamp coming down, below = growing in). */
private fun androidx.compose.ui.graphics.GraphicsLayerScope.popFrom(p: Float, from: Float) {
    val s = from + (1f - from) * p
    scaleX = s; scaleY = s
    alpha = (p * 2f).coerceIn(0f, 1f)
}

/** Small wavy divider: a doodle instead of a plain bar. */
@Composable
private fun Squiggle(color: Color) {
    Canvas(Modifier.padding(vertical = 4.dp).size(width = 64.dp, height = 10.dp)) {
        val p = Path().apply {
            moveTo(0f, size.height / 2)
            val step = size.width / 4
            for (i in 1..4) {
                quadraticTo(step * (i - 0.5f), if (i % 2 == 0) size.height else 0f, step * i, size.height / 2)
            }
        }
        drawPath(p, color, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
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
 * The pass-the-phone card. Face down it floats and glows softly, inviting a tap. Revealing turns it
 * over in 3D, lifting mid-turn like a card picked up off a table; as the face lands, sparks burst
 * from its edges in the face's colours, and the imposter's red card gives a short shake. The secret
 * face is only composed once the card is past edge-on. Sound and haptics stay identical for both
 * roles. Hiding is instant, never animated: the word (and the red) must not linger, so the card is
 * simply face down again for the next player. Reduce motion skips the turn and the effects.
 */
@Composable
fun FlipSecretCard(revealed: PlayerAssignment?, onReveal: () -> Unit, modifier: Modifier = Modifier, turn: CardTurn = rememberCardTurn()) {
    val reduced = LocalReducedMotion.current
    val isRevealed = revealed != null
    val imposter = revealed?.role == PlayerRole.IMPOSTER
    val burst = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    LaunchedEffect(isRevealed) {
        if (!isRevealed) {
            turn.angle.snapTo(0f)
            burst.snapTo(0f)
            shake.snapTo(0f)
            return@LaunchedEffect
        }
        if (reduced) {
            turn.angle.snapTo(180f)
            return@LaunchedEffect
        }
        // ~310ms to face up, then an ~8° overshoot that settles: a card with weight, not a slide.
        launch { turn.angle.animateTo(180f, spring(dampingRatio = 0.7f, stiffness = 110f)) }
        snapshotFlow { turn.angle.value }.first { it >= 160f }
        launch { burst.animateTo(1f, tween(720, easing = Motion.EaseOut)) }
        if (imposter) {
            shake.animateTo(0f, keyframes { durationMillis = 480; -5f at 60; 5f at 140; -3.5f at 220; 2.5f at 300; -1f at 380 })
        }
    }
    val pastEdge: State<Boolean> = remember { derivedStateOf { turn.angle.value >= 90f } }
    val idle = rememberIdle()
    Box(
        modifier
            .drawBehind {
                val pulse = 0.75f + 0.25f * sin((idle?.value ?: 0f) * 4f * PI.toFloat())
                if (isRevealed) aura(if (imposter) ImposterRed else Accent, turn.faceProgress * pulse)
                else aura(Primary, 0.55f * pulse)
            }
            .drawWithContent {
                drawContent()
                val p = burst.value
                if (isRevealed && p > 0f && p < 1f) sparks(p, imposter)
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.graphicsLayer {
                val a = if (isRevealed) turn.angle.value else 0f
                rotationY = a
                cameraDistance = 14f * density
                val lift = 1f + 0.08f * sin(a / 180f * PI.toFloat())
                scaleX = lift; scaleY = lift
                // Face down it bobs gently; the bob eases out as the card turns over.
                val calm = 1f - (a / 180f).coerceIn(0f, 1f)
                val phase = (idle?.value ?: 0f) * 2f * PI.toFloat()
                translationY = sin(phase) * 5.dp.toPx() * calm
                rotationZ = sin(phase + 0.8f) * 1.2f * calm + shake.value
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
}

/** A soft glow just outside the card: stacked rounded rects, each a little bigger and fainter. */
private fun DrawScope.aura(color: Color, strength: Float) {
    if (strength <= 0f) return
    val r = 36.dp.toPx()
    for (i in 1..5) {
        val grow = i * 5.dp.toPx()
        drawRoundRect(
            color.copy(alpha = (0.09f * strength * (6 - i) / 5f).coerceIn(0f, 1f)),
            topLeft = Offset(-grow, -grow),
            size = Size(size.width + 2 * grow, size.height + 2 * grow),
            cornerRadius = CornerRadius(r + grow),
        )
    }
}

/**
 * The landing: a ring in the face's colour ripples out from the card's edge while twinkles, dots
 * and triangles burst outwards from it and fade.
 */
private fun DrawScope.sparks(p: Float, imposter: Boolean) {
    val colors = if (imposter) listOf(ImposterRed, Gold, ImposterRedLight, Orange) else listOf(Primary, Pink, Orange, Gold, Accent)
    val fade = 1f - p
    val grow = 24.dp.toPx() * p
    drawRoundRect(
        (if (imposter) ImposterRed else Accent).copy(alpha = 0.55f * fade),
        topLeft = Offset(-grow, -grow),
        size = Size(size.width + 2 * grow, size.height + 2 * grow),
        cornerRadius = CornerRadius(36.dp.toPx() + grow),
        style = Stroke((6.dp.toPx() * fade).coerceAtLeast(1f)),
    )
    val cx = size.width / 2
    val cy = size.height / 2
    val travel = 38.dp.toPx()
    val count = 22
    for (i in 0 until count) {
        val a = i * 2f * PI.toFloat() / count + 0.17f * (i % 3)
        val dx = cos(a)
        val dy = sin(a)
        // Start just inside the card's edge in this direction, then fly outwards.
        val t = min(cx / abs(dx).coerceAtLeast(0.001f), cy / abs(dy).coerceAtLeast(0.001f)) * 0.94f
        val reach = travel * (0.5f + 0.5f * ((i * 37) % 10) / 10f) * p
        val pos = Offset(cx + dx * (t + reach), cy + dy * (t + reach))
        val s = 8.dp.toPx() * (1f - 0.45f * p)
        val c = colors[i % colors.size].copy(alpha = fade)
        when (i % 3) {
            0 -> sparkle(pos, s * 1.4f, c)
            1 -> drawCircle(c, s * 0.55f, pos)
            else -> confettiTriangle(pos, s * 0.75f, c, p * 220f + i * 23f)
        }
    }
}
