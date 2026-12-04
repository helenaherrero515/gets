package com.imposter.party.domain.models

import kotlinx.serialization.Serializable

/** Configuration chosen on the setup screens. Rules for each field: docs/game-rules.md#setup. */
@Serializable
data class GameSettings(
    val imposterCount: Int = 1,
    /** null = Random (all categories). */
    val categoryId: String? = null,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val includeCustomWords: Boolean = true,
    /** "My words": only custom pairs, from any category. */
    val customOnly: Boolean = false,
    /** null = timer off. */
    val timerSeconds: Int? = null,
    val scoreTracking: Boolean = true,
    val finalGuessEnabled: Boolean = true,
) {
    companion object {
        val TIMER_OPTIONS: List<Int?> = listOf(null, 30, 45, 60, 90)
    }
}
