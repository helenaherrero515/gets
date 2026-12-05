package com.imposter.party.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ImposterColors = lightColorScheme(
    primary = Primary,
    // White on violet clears 5.7:1 (docs/design-system.md#colour); also gives switches white thumbs.
    onPrimary = Color.White,
    primaryContainer = Selected,
    onPrimaryContainer = TextPrimary,
    secondary = Accent,
    onSecondary = Color.White,
    tertiary = Orange,
    background = Background,
    onBackground = TextPrimary,
    surface = Card,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    // Every Material container maps to a design token, so no default greys leak into dialogs/cards.
    surfaceContainerLowest = Track,
    surfaceContainerLow = Card,
    surfaceContainer = Card,
    surfaceContainerHigh = Card,
    surfaceContainerHighest = SurfaceRaised,
    surfaceBright = SurfaceRaised,
    surfaceDim = Track,
    outline = Border,
    outlineVariant = Dashed,
    error = Danger,
)

private val ImposterShapes = Shapes(
    small = RoundedCornerShape(20.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(36.dp),
)

/** True when the user enabled "Reduce motion" in settings; animations should be skipped or shortened. */
val LocalReducedMotion = staticCompositionLocalOf { false }

/**
 * Opens when the opening animation starts to leave. Entrance animations wait for it, so Home's cards
 * cascade in as the intro lifts away instead of finishing unseen beneath it. Open by default.
 */
val LocalEntranceGate = staticCompositionLocalOf<State<Boolean>> { OpenGate }
private val OpenGate: State<Boolean> = mutableStateOf(true)

@Composable
fun ImposterTheme(reducedMotion: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
        MaterialTheme(
            colorScheme = ImposterColors,
            typography = ImposterTypography,
            shapes = ImposterShapes,
            content = content,
        )
    }
}
