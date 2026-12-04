package com.imposter.party.domain.game

import com.imposter.party.domain.models.GameSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupValidatorTest {
    private fun names(n: Int) = (1..n).map { "P$it" }

    @Test fun `rejects fewer than 3 and more than 20 players`() {
        assertTrue(SetupValidator.validate(names(2), GameSettings()).any { it is SetupError.TooFewPlayers })
        assertTrue(SetupValidator.validate(names(21), GameSettings()).any { it is SetupError.TooManyPlayers })
        assertEquals(emptyList<SetupError>(), SetupValidator.validate(names(3), GameSettings()))
        assertEquals(emptyList<SetupError>(), SetupValidator.validate(names(20), GameSettings()))
    }

    @Test fun `rejects blank and case-insensitive duplicate names`() {
        val errors = SetupValidator.validate(listOf("Ana", " ana ", "  ", "Ben"), GameSettings())
        assertTrue(errors.contains(SetupError.BlankName))
        assertTrue(errors.any { it is SetupError.DuplicateName })
    }

    @Test fun `imposter cap keeps imposters strictly fewer than civilians`() {
        for (n in 3..20) {
            val max = SetupValidator.maxImposters(n)
            assertTrue("n=$n fewer imposters than civilians", max < n - max)
            assertTrue("n=$n one more would reach parity", max + 1 >= n - (max + 1))
        }
        assertTrue(SetupValidator.validate(names(4), GameSettings(imposterCount = 2)).isNotEmpty())
        assertTrue(SetupValidator.validate(names(5), GameSettings(imposterCount = 2)).isEmpty())
        assertTrue(SetupValidator.validate(names(5), GameSettings(imposterCount = 0)).isNotEmpty())
    }

    @Test fun `rejects timer values outside the options`() {
        assertTrue(SetupValidator.validate(names(5), GameSettings(timerSeconds = 20)).isNotEmpty())
        assertTrue(SetupValidator.validate(names(5), GameSettings(timerSeconds = 60)).isEmpty())
    }
}
