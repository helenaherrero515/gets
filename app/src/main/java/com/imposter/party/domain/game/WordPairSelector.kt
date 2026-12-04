package com.imposter.party.domain.game

import com.imposter.party.domain.models.GameSettings
import com.imposter.party.domain.models.WordPair
import kotlin.random.Random

object WordPairSelector {
    /** How many recent games' pairs to avoid when alternatives exist. */
    const val RECENT_WINDOW = 10

    /**
     * Pairs eligible for [settings]: category (or all if Random), custom toggle, and difficulty —
     * falling back to every difficulty when none match.
     */
    fun eligible(all: List<WordPair>, settings: GameSettings): List<WordPair> {
        val pool = all.filter { pair ->
            if (settings.customOnly) return@filter pair.isCustom
            (settings.categoryId == null || pair.categoryId == settings.categoryId) &&
                (settings.includeCustomWords || !pair.isCustom)
        }
        val byDifficulty = pool.filter { it.difficulty == settings.difficulty }
        return byDifficulty.ifEmpty { pool }
    }

    /** Picks a pair from [candidates], avoiding [recentPairIds] when another option remains. Null if none. */
    fun select(candidates: List<WordPair>, recentPairIds: Collection<String>, random: Random): WordPair? {
        if (candidates.isEmpty()) return null
        val fresh = candidates.filter { it.id !in recentPairIds }
        return fresh.ifEmpty { candidates }.random(random)
    }
}
