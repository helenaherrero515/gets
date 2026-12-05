package com.imposter.party.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.imposter.party.ui.feedback.Feedback
import com.imposter.party.ui.theme.LocalReducedMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/*
 * Jiggicons on Android. The pack (tools/build_icons.py, git-ignored) holds each icon as a rig: its
 * drawing split into layers, each layer's motion baked frame by frame, and the name of its sound.
 * This file draws a rig, plays its motion when the icon's button is tapped, and plays its sound
 * through [Feedback]. Ported from the Jiggicons runtime (npm package "jiggicons", MIT License,
 * Copyright (c) 2026 Adrian Abelarde): the layer transform order, the rest pose, and quieter quick
 * taps. The icons, motions and sounds themselves are licensed and never in this repository.
 */

/** One icon from the pack: its layers' baked motion, its drawing and its sound. */
class JiggRig(
    val name: String,
    val ms: Int,
    val fps: Int,
    val sound: String?,
    val layers: List<JiggLayer>,
    val nodes: List<JiggNode>,
) {
    /** The icon at rest, for places that only show it (pills, headers, chips). */
    val vector: ImageVector by lazy { restVector() }

    private fun restVector(): ImageVector = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
        fun add(node: JiggNode) {
            when (node) {
                is JiggGroup -> node.children.forEach(::add)
                is JiggShape -> if (node.stroke > 0f) {
                    addPath(
                        pathData = PathParser().parsePathString(node.d).toNodes(),
                        stroke = SolidColor(Color.Black),
                        strokeAlpha = node.alpha,
                        strokeLineWidth = node.stroke,
                        strokeLineCap = node.cap,
                        strokeLineJoin = node.join,
                    )
                } else {
                    addPath(
                        pathData = PathParser().parsePathString(node.d).toNodes(),
                        pathFillType = if (node.evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
                        fill = SolidColor(Color.Black),
                        fillAlpha = node.alpha,
                    )
                }
            }
        }
        nodes.forEach(::add)
    }.build()
}

/** One layer's motion, one value per frame; a missing channel stays at rest. */
class JiggLayer(
    val x: FloatArray? = null,
    val y: FloatArray? = null,
    val r: FloatArray? = null,
    val sx: FloatArray? = null,
    val sy: FloatArray? = null,
    val o: FloatArray? = null,
)

sealed interface JiggNode

/** A group; when it belongs to [layer] (≥ 0) it moves with that layer about ([originX], [originY]). */
class JiggGroup(val layer: Int, val originX: Float, val originY: Float, val children: List<JiggNode>) : JiggNode

/** A path filled (stroke = 0) or stroked in the icon's colour, at [alpha]. */
class JiggShape(
    val d: String,
    val alpha: Float = 1f,
    val evenOdd: Boolean = false,
    val stroke: Float = 0f,
    val cap: StrokeCap = StrokeCap.Round,
    val join: StrokeJoin = StrokeJoin.Round,
) : JiggNode {
    internal val path: Path by lazy {
        PathParser().parsePathString(d).toPath().also { if (evenOdd) it.fillType = PathFillType.EvenOdd }
    }
}

// Builders the generated pack uses, so it holds data only.
internal fun group(layer: Int, originX: Float, originY: Float, vararg children: JiggNode) = JiggGroup(layer, originX, originY, children.toList())
internal fun plain(vararg children: JiggNode) = JiggGroup(-1, 0f, 0f, children.toList())
internal fun fill(d: String, alpha: Float = 1f, evenOdd: Boolean = false) = JiggShape(d, alpha, evenOdd)
internal fun line(d: String, width: Float, cap: StrokeCap = StrokeCap.Round, join: StrokeJoin = StrokeJoin.Round) =
    JiggShape(d, stroke = width, cap = cap, join = join)

/** Plays rigs' motion for one control. Does nothing with Reduce motion (the sound still plays). */
@Stable
class JiggPlayer internal constructor(private val scope: CoroutineScope, private val motion: Boolean) {
    /** Milliseconds into the motion; past the end means at rest. */
    internal val time = Animatable(Float.MAX_VALUE)

    fun play(rig: JiggRig) {
        if (!motion) return
        scope.launch {
            time.snapTo(0f)
            time.animateTo(rig.ms.toFloat(), tween(rig.ms, easing = LinearEasing))
            time.snapTo(Float.MAX_VALUE)
        }
    }
}

@Composable
fun rememberJiggPlayer(): JiggPlayer {
    val scope = rememberCoroutineScope()
    val reduced = LocalReducedMotion.current
    return remember(scope, reduced) { JiggPlayer(scope, motion = !reduced) }
}

/** The pack's rig for one of the app's icons, or null when the app runs on its own icons. */
fun rigOf(icon: ImageVector): JiggRig? = IconPack.rig(icon.name)

/**
 * An icon that answers taps: the Jiggicons rig when the pack has it (drawn at [player]'s current
 * frame, read only while drawing), otherwise the plain [icon]. Decorative; the control names itself.
 */
@Composable
fun AppIcon(icon: ImageVector, tint: Color, modifier: Modifier = Modifier, player: JiggPlayer? = null) {
    val rig = remember(icon) { rigOf(icon) }
    if (rig == null || player == null) {
        Icon(icon, contentDescription = null, tint = tint, modifier = modifier)
        return
    }
    Canvas(modifier.clearAndSetSemantics { }) {
        val t = player.time.value
        val frame = if (t >= rig.ms) -1f else t / 1000f * rig.fps
        scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
            rig.nodes.forEach { drawNode(it, rig, frame, tint, 1f) }
        }
    }
}

/**
 * A tap on a control with [icon]: plays the icon's Jiggicons motion and sound, or the plain tap
 * sound when the app runs on its own icons.
 */
fun Feedback.tapIcon(icon: ImageVector?, player: JiggPlayer, fallback: Feedback.() -> Unit = { tap() }) {
    val rig = icon?.let(::rigOf)
    if (rig == null) return fallback()
    player.play(rig)
    if (!playIcon(rig.sound)) fallback()
}

private fun DrawScope.drawNode(node: JiggNode, rig: JiggRig, frame: Float, tint: Color, alpha: Float) {
    when (node) {
        is JiggGroup -> {
            val layer = if (frame >= 0f && node.layer >= 0) rig.layers.getOrNull(node.layer) else null
            if (layer == null) {
                node.children.forEach { drawNode(it, rig, frame, tint, alpha) }
                return
            }
            val pivot = Offset(node.originX, node.originY)
            val a = alpha * layer.o.at(frame, 1f)
            // CSS order, as the web runtime: translate, then rotate and scale about the origin.
            withTransform({
                translate(layer.x.at(frame, 0f), layer.y.at(frame, 0f))
                rotate(layer.r.at(frame, 0f), pivot)
                scale(layer.sx.at(frame, 1f), layer.sy.at(frame, 1f), pivot)
            }) {
                node.children.forEach { drawNode(it, rig, frame, tint, a) }
            }
        }
        is JiggShape -> {
            val color = tint.copy(alpha = tint.alpha * node.alpha * alpha)
            if (node.stroke > 0f) drawPath(node.path, color, style = Stroke(node.stroke, cap = node.cap, join = node.join))
            else drawPath(node.path, color)
        }
    }
}

/** The channel's value at a fractional [frame], or [rest] when the layer doesn't move on it. */
private fun FloatArray?.at(frame: Float, rest: Float): Float {
    if (this == null || isEmpty()) return rest
    val i = frame.toInt()
    if (i >= size - 1) return this[size - 1]
    return this[i] + (this[i + 1] - this[i]) * (frame - i)
}
