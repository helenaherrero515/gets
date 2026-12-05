package com.imposter.party.ui.theme

import androidx.compose.ui.graphics.Color

// Design tokens: docs/design-system.md. Light theme built around white, violet, orange and pink.
// Every *text* token clears WCAG AA (4.5:1) on Background and Card; Accent is for icons and strokes.

// Surfaces
val Background = Color(0xFFFFF8F3)     // warm white
val Card = Color(0xFFFFFFFF)           // white cards
val SurfaceRaised = Color(0xFFF4ECFF)  // soft violet: secondary buttons, chips
val Track = Color(0xFFF6EEF8)          // inset tracks: toggles, progress, timer ring, notes
val Border = Color(0xFFECDDF3)
val Dashed = Color(0xFFD5C2E6)
val Selected = Color(0xFFEFE4FF)
val InputFill = Color(0xFFFFFFFF)
val CardDots = Color(0xFFF0E4F6)
val Panel = Color(0xFFFFF0E6)          // peach panel behind the vault illustration

// Brand colours
val Primary = Color(0xFF7C3AED)        // violet: primary buttons, Play
val Accent = Color(0xFF8B5CF6)         // violet: icons, progress, strokes (not body text)
val AccentPressed = Color(0xFF6D28D9)
val Orange = Color(0xFFFF8A3D)         // fills
val Pink = Color(0xFFFF5FA2)           // fills
val Lavender = Color(0xFFC4B5FD)
val Peach = Color(0xFFFFB47A)

// Text-safe semantic colours
val Warning = Color(0xFFC2410C)        // deep orange: clue word, timer warning, trophy
val Success = Color(0xFF15803D)        // civilians win, correct
val Danger = Color(0xFFB91C1C)
val PinkText = Color(0xFFBE185D)

// Text
val TextPrimary = Color(0xFF24123F)    // deep violet ink
val TextSecondary = Color(0xFF4B3B66)
val TextMuted = Color(0xFF6B5B84)
val NavInactive = Color(0xFF6B5B84)
val OnAvatar = Color(0xFF24123F)

val MascotBody = Color(0xFF8B5CF6)

// Imposter red: the imposter's secret card and the imposter tokens (docs/adr/0006). Fills only;
// text on it is white (4.8:1 on ImposterRed, 7.9:1 on ImposterRedDeep). Light is for glows.
val ImposterRed = Color(0xFFDC2626)
val ImposterRedDeep = Color(0xFFA3141B)
val ImposterRedLight = Color(0xFFFF6B5E)

/** Avatar colours cycle by player position: violet, orange, pink, lavender, peach (ink initials). */
val AvatarColors = listOf(Color(0xFFA78BFA), Orange, Pink, Lavender, Peach)
