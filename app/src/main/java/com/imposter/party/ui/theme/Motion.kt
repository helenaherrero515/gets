package com.imposter.party.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * Motion tokens (docs/design-system.md#motion). One vocabulary for every animation in the app:
 *
 * - Things entering or reacting to a tap use [EaseOut]: they move at once and settle softly.
 * - Things travelling across the screen use [EaseInOut].
 * - Exits are shorter than entrances; the eye has already moved on.
 * - UI feedback stays under 300 ms. Only rare moments (the card flip, the verdict, the win) run longer.
 */
object Motion {
    /** Strong ease-out: entrances, reveals, presses. */
    val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

    /** Strong ease-in-out: on-screen movement such as the card flip. */
    val EaseInOut = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)

    /** Drawer curve: bars and sheets that slide in from an edge. */
    val EaseDrawer = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

    const val PRESS = 110
    const val SHORT = 180
    const val MEDIUM = 260
    const val LONG = 420

    /** Press feedback: fast and without bounce, so it tracks the finger. */
    fun <T> press(): FiniteAnimationSpec<T> = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 1400f)

    /** Sliding indicators and thumbs: quick, with the slightest settle. */
    fun <T> snappy(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.82f, stiffness = 520f)

    /** Playful pops for rare moments (a verdict, a mascot entrance). */
    fun <T> bouncy(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.55f, stiffness = 380f)

    /** Colour and fade changes on a control. */
    fun <T> fade(duration: Int = SHORT): FiniteAnimationSpec<T> = tween(duration, easing = EaseOut)
}
