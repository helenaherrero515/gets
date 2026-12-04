package com.imposter.party.ui.theme

import androidx.compose.ui.graphics.Color

// Design tokens: docs/design-system.md (plan Revision 1, §19.2). Dark only.
val Background = Color(0xFF0B0A14)
val Card = Color(0xFF191530)
val SurfaceRaised = Color(0xFF262046)
val Track = Color(0xFF16122B)
val Border = Color(0xFF2E2752)
val Primary = Color(0xFF7C4DFF)
val Accent = Color(0xFFA78BFA)
val AccentPressed = Color(0xFFC4B5FD)
val Success = Color(0xFF34D399)
val Warning = Color(0xFFFBBF24)
val Pink = Color(0xFFF472B6)
val Blue = Color(0xFF60A5FA)
val TextPrimary = Color(0xFFF4F1FF)
val TextSecondary = Color(0xFFC9C2E8)
val TextMuted = Color(0xFFA49DC4)
val OnAvatar = Color(0xFF1B1433)
val MascotBody = Color(0xFF8B5CF6)

// Extra values used in the mockups.
val NavInactive = Color(0xFF8C85AD)
val InputFill = Color(0xFF120F22)
val Dashed = Color(0xFF4A4170)
val Selected = Color(0xFF2A2156)
val CardDots = Color(0xFF2A2350)
val Panel = Color(0xFF211A3E)
val Danger = Color(0xFFF87171)

/** Avatar colours cycle by player position: violet, green, amber, pink, blue. */
val AvatarColors = listOf(MascotBody, Success, Warning, Pink, Blue)
