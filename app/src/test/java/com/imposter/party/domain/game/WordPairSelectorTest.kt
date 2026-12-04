package com.imposter.party.domain.game

import com.imposter.party.domain.applePair
import com.imposter.party.domain.models.Difficulty
import com.imposter.party.domain.models.GameSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class WordPairSelectorTest {
    private val easyFood = applePair.copy(id = "a", difficulty = Difficulty.EASY)
    private val normalFood = applePair.copy(id = "b")
    private val customFood = applePair.copy(id = "c", isCustom = true)
    private val animals = applePair.copy(id = "d", categoryId = "animals")
    private val all = listOf(easyFood, normalFood, customFood, animals)

    @Test fun `filters by category difficulty and custom toggle`() {
        val settings = GameSettings(categoryId = "food", difficulty = Difficulty.NORMAL, includeCustomWords = false)
        assertEquals(listOf(normalFood), WordPairSelector.eligible(all, settings))
    }

    @Test fun `falls back to all difficulties when none match`() {
        val settings = GameSettings(categoryId = "animals", difficulty = Difficulty.HARD)
        assertEquals(listOf(animals), WordPairSelector.eligible(all, settings))
    }

    @Test fun `my words uses only custom pairs from any category`() {
        assertEquals(listOf(customFood), WordPairSelector.eligible(all, GameSettings(customOnly = true, includeCustomWords = false)))
    }

    @Test fun `random category uses every category`() {
        assertEquals(3, WordPairSelector.eligible(all, GameSettings(categoryId = null)).size)
    }

    @Test fun `avoids recent pairs when alternatives exist`() {
        repeat(50) { seed ->
            val pick = WordPairSelector.select(listOf(easyFood, normalFood), setOf("a"), Random(seed))
            assertEquals(normalFood, pick)
        }
    }

    @Test fun `still picks when every candidate is recent, null when empty`() {
        assertEquals(easyFood, WordPairSelector.select(listOf(easyFood), setOf("a"), Random(1)))
        assertNull(WordPairSelector.select(emptyList(), emptySet(), Random(1)))
    }
}
