package com.imposter.party.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.imposter.party.R

// Nunito is bundled in res/font (offline requirement, ADR 0003). Headings use 900.
val Nunito = FontFamily(
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
    Font(R.font.nunito_black, FontWeight.Black),
)

private fun style(size: Int, weight: FontWeight, lineHeight: Int? = null, tracking: Float = 0f) = TextStyle(
    fontFamily = Nunito,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (lineHeight ?: (size * 1.2f).toInt()).sp,
    letterSpacing = tracking.sp,
)

val ImposterTypography = Typography(
    displayLarge = style(60, FontWeight.Black, 63, -1f),     // big player names
    displayMedium = style(46, FontWeight.Black, 48, -1f),    // secret word
    displaySmall = style(34, FontWeight.Black, 40, -0.5f),   // app title
    headlineLarge = style(30, FontWeight.Black, 33),
    headlineMedium = style(28, FontWeight.Black, 32),        // screen titles
    headlineSmall = style(24, FontWeight.Black, 28),
    titleLarge = style(21, FontWeight.Black, 26),            // button labels, card titles
    titleMedium = style(19, FontWeight.Black, 24),           // section headings
    titleSmall = style(16, FontWeight.Black, 20),
    bodyLarge = style(18, FontWeight.ExtraBold, 25),
    bodyMedium = style(15, FontWeight.Bold, 21),
    bodySmall = style(14, FontWeight.Bold, 19),
    labelLarge = style(16, FontWeight.ExtraBold, 20),
    labelMedium = style(14, FontWeight.Black, 18, 2f),       // "YOUR WORD" caps labels
    labelSmall = style(13, FontWeight.ExtraBold, 16),
)
