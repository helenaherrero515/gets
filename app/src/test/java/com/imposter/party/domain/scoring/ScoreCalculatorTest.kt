package com.imposter.party.domain.scoring

import com.imposter.party.domain.game.FinalGuessAttempt
import com.imposter.party.domain.game.VoteOutcome
import com.imposter.party.domain.game.VotingRound
import com.imposter.party.domain.models.PlayerAssignment
import com.imposter.party.domain.models.Role
import com.imposter.party.domain.models.Team
import com.imposter.party.domain.models.Vote
import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreCalculatorTest {
    // c1..c3 civilians, i1 and i2 imposters.
    private val assignments = listOf(
        "c1" to Role.CIVILIAN, "c2" to Role.CIVILIAN, "c3" to Role.CIVILIAN,
        "i1" to Role.IMPOSTER, "i2" to Role.IMPOSTER,
    ).associate { (id, role) -> id to PlayerAssignment(id, role, "w") }

    private fun eliminated(n: Int, target: String, vararg votes: Pair<String, String>) =
        VotingRound(n, votes.map { Vote(it.first, it.second) }, VoteOutcome.Eliminated(target, emptyMap()))

    @Test fun `civilian win - correct voters get 2 per imposter round, all civilians get 3`() {
        val rounds = listOf(
            eliminated(1, "i1", "c1" to "i1", "c2" to "i1", "c3" to "i2", "i1" to "c1", "i2" to "i1"),
            eliminated(2, "i2", "c1" to "i2", "c2" to "c3", "c3" to "i2", "i2" to "c1"),
        )
        val points = ScoreCalculator.calculate(assignments, rounds, Team.CIVILIANS, emptyList())
        assertEquals(mapOf("c1" to 7, "c2" to 5, "c3" to 5, "i1" to 0, "i2" to 0), points)
    }

    @Test fun `imposter votes for a fellow imposter earn nothing`() {
        val rounds = listOf(eliminated(1, "i1", "i2" to "i1", "c1" to "i1"))
        val points = ScoreCalculator.calculate(assignments, rounds, Team.IMPOSTERS, emptyList())
        assertEquals(5, points["i2"])
        assertEquals(2, points["c1"])
    }

    @Test fun `eliminating a civilian earns no vote points`() {
        val rounds = listOf(eliminated(1, "c3", "c1" to "c3", "c2" to "c3"))
        val points = ScoreCalculator.calculate(assignments, rounds, Team.IMPOSTERS, emptyList())
        assertEquals(mapOf("c1" to 0, "c2" to 0, "c3" to 0, "i1" to 5, "i2" to 5), points)
    }

    @Test fun `tied rounds award nothing`() {
        val tie = VotingRound(1, listOf(Vote("c1", "i1"), Vote("c2", "i2")), VoteOutcome.Tie(setOf("i1", "i2"), emptyMap()))
        val points = ScoreCalculator.calculate(assignments, listOf(tie), Team.CIVILIANS, emptyList())
        assertEquals(3, points["c1"])
    }

    @Test fun `correct final guess adds 2 to the guesser once`() {
        val guesses = listOf(FinalGuessAttempt("i1", "apple", correct = true))
        val points = ScoreCalculator.calculate(assignments, emptyList(), Team.IMPOSTERS, guesses)
        assertEquals(7, points["i1"])
        assertEquals(5, points["i2"])
    }
}
