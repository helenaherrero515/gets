package com.imposter.party.ui.memes

import android.content.res.AssetManager
import kotlin.random.Random

enum class ReactionKind {
    /** The group voted out a civilian. */
    WRONG_VOTE,

    /** An eliminated imposter's final guess missed. */
    WRONG_GUESS,
}

/** [imageAsset] is a path under assets/, or null for a caption-only card. */
data class MemeReaction(val kind: ReactionKind, val caption: String, val imageAsset: String?)

/** Original Taglish captions. Add more freely; keep them free of anyone's real name. */
object MemeCaptions {
    val wrongVote = listOf(
        "Charot! Hindi siya imposter, bes.",
        "Ay, sablay! Sayang ang boto.",
        "Edi wow. Inosente pala 'yon.",
        "Na-scam kayo ng imposter. Sana all magaling magtago.",
        "Akala n'yo siya na… parang crush mo lang. Hindi pala.",
        "Wrong send! Civilian 'yon, mga marites.",
        "Plot twist: kakampi n'yo pala.",
        "Ghinost n'yo ang sarili n'yong kakampi.",
        "Imposter ngayon: *tahimik na tumatawa sa gilid*",
        "Okay na 'to? Hindi. Hindi okay 'to.",
        "Pak! Ganern! …sa maling tao.",
        "Mahiya naman kayo sa civilian n'yo.",
    )

    val wrongGuess = listOf(
        "Mali! Parang sagot mo sa exam na hula-hula lang.",
        "Ay, hindi 'yan, bossing.",
        "Close… pero walang kanin.",
        "Delulu ka, mhie. Mali ang hula.",
        "Wala. Nganga.",
        "Hindi 'yan, pero A for effort.",
        "Lutang ka ba, teh? Mali.",
        "Sumablay ka, parang sweldo sa petsa de peligro.",
    )

    fun forKind(kind: ReactionKind) = if (kind == ReactionKind.WRONG_VOTE) wrongVote else wrongGuess
}

/**
 * Picks a caption, plus an image when the player has dropped any into assets/memes/
 * (see docs/memes.md). Images are bundled in the APK, never downloaded.
 */
class MemePicker(private val assets: AssetManager, private val random: Random = Random.Default) {
    private val images: List<String> by lazy {
        (assets.list(DIR) ?: emptyArray())
            .filter { name -> IMAGE_EXTENSIONS.any { name.endsWith(it, ignoreCase = true) } }
            .map { "$DIR/$it" }
    }

    fun pick(kind: ReactionKind): MemeReaction =
        MemeReaction(kind, MemeCaptions.forKind(kind).random(random), images.randomOrNull(random))

    companion object {
        const val DIR = "memes"
        private val IMAGE_EXTENSIONS = listOf(".jpg", ".jpeg", ".png", ".webp")
    }
}
