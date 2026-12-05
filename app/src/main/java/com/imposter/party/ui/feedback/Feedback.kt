package com.imposter.party.ui.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import com.imposter.party.R

/** The bundled sound effects (res/raw, synthesised by tools/build_sounds.py). */
enum class Sfx(val res: Int) {
    TAP(R.raw.sfx_tap),
    SELECT(R.raw.sfx_select),
    POP(R.raw.sfx_pop),
    LOCK(R.raw.sfx_lock),
    ALARM(R.raw.sfx_alarm),
    WIN(R.raw.sfx_win),
    WRONG(R.raw.sfx_wrong),
    START(R.raw.sfx_start),
}

/**
 * Sound and haptic cues, gated by the user's settings. Sounds are short WAVs bundled in the APK and
 * played through a SoundPool. Cues never depend on a player's role: every card reveal sounds the same.
 */
class Feedback internal constructor(
    private val haptics: HapticFeedback?,
    private val pool: SoundPool?,
    private val ids: Map<Sfx, Int>,
    private val soundOn: Boolean,
    private val hapticsOn: Boolean,
) {
    fun play(sfx: Sfx, haptic: Boolean = false) {
        if (soundOn) ids[sfx]?.let { pool?.play(it, 0.9f, 0.9f, 1, 0, 1f) }
        if (haptic && hapticsOn) haptics?.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    /** Any button. */
    fun tap() = play(Sfx.TAP)

    /** Picking a chip, tab or name. */
    fun select() = play(Sfx.SELECT)

    /** A card flips open. */
    fun reveal() = play(Sfx.POP, haptic = true)

    /** A vote or guess is locked in. */
    fun lock() = play(Sfx.LOCK, haptic = true)

    /** Timer reached zero. */
    fun alarm() = play(Sfx.ALARM, haptic = true)

    companion object {
        val Silent = Feedback(null, null, emptyMap(), soundOn = false, hapticsOn = false)
    }
}

val LocalFeedback = staticCompositionLocalOf { Feedback.Silent }

private fun loadPool(context: Context): Pair<SoundPool, Map<Sfx, Int>> {
    val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    return pool to Sfx.entries.associateWith { pool.load(context, it.res, 1) }
}

@Composable
fun rememberFeedback(soundOn: Boolean, hapticsOn: Boolean): Feedback {
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current.applicationContext
    val loaded = remember { runCatching { loadPool(context) }.getOrNull() }
    DisposableEffect(loaded) { onDispose { loaded?.first?.release() } }
    return remember(haptics, loaded, soundOn, hapticsOn) {
        Feedback(haptics, loaded?.first, loaded?.second ?: emptyMap(), soundOn, hapticsOn)
    }
}
