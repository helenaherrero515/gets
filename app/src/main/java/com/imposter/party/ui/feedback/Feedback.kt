package com.imposter.party.ui.feedback

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Sound and haptic cues, gated by the user's settings. Tones come from the system ToneGenerator,
 * so there are no audio assets and nothing to download. Cues never depend on a player's role.
 */
class Feedback internal constructor(
    private val haptics: HapticFeedback?,
    private val tones: ToneGenerator?,
    private val soundOn: Boolean,
    private val hapticsOn: Boolean,
) {
    /** A card reveal or a locked-in vote. */
    fun tap() {
        if (hapticsOn) haptics?.performHapticFeedback(HapticFeedbackType.LongPress)
        if (soundOn) tones?.startTone(ToneGenerator.TONE_PROP_BEEP, 80)
    }

    /** Timer reached zero. */
    fun alarm() {
        if (hapticsOn) haptics?.performHapticFeedback(HapticFeedbackType.LongPress)
        if (soundOn) tones?.startTone(ToneGenerator.TONE_PROP_ACK, 400)
    }

    companion object {
        val Silent = Feedback(null, null, soundOn = false, hapticsOn = false)
    }
}

val LocalFeedback = staticCompositionLocalOf { Feedback.Silent }

@Composable
fun rememberFeedback(soundOn: Boolean, hapticsOn: Boolean): Feedback {
    val haptics = LocalHapticFeedback.current
    val tones = remember { runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 60) }.getOrNull() }
    DisposableEffect(tones) { onDispose { tones?.release() } }
    return remember(haptics, tones, soundOn, hapticsOn) { Feedback(haptics, tones, soundOn, hapticsOn) }
}
