package com.imposter.party.domain.game

import com.imposter.party.domain.applePair
import com.imposter.party.domain.models.GameSettings
import com.imposter.party.domain.models.Role
import com.imposter.party.domain.models.Team
import com.imposter.party.domain.players
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    private fun newGame(n: Int = 5, settings: GameSettings = GameSettings(), seed: Int = 7) =
        GameEngine.createGameSession("g1", players(n), settings, applePair, Random(seed))

    /** Skip card distribution. */
    private fun GameSession.throughCards(): GameSession {
        var s = this
        while (s.phase is GamePhase.CardDistribution) s = GameEngine.hideCard(GameEngine.revealCard(s))
        return s
    }

    /** Everyone votes for [target]; [target] votes for [targetVote]. */
    private fun GameSession.everyoneVotes(target: String, targetVote: String): GameSession {
        var s = GameEngine.startVoting(this)
        while (s.phase is GamePhase.Voting) {
            val voter = GameEngine.currentVoter(s)!!
            s = GameEngine.submitVote(s, if (voter.id == target) targetVote else target)
        }
        return s
    }

    private fun GameSession.idsWith(role: Role) = assignments.values.filter { it.role == role }.map { it.playerId }

    @Test fun `assigns every player once with the right words for 3 to 20 players`() {
        for (n in 3..20) {
            val max = SetupValidator.maxImposters(n)
            val s = newGame(n, GameSettings(imposterCount = max), seed = n)
            assertEquals(n, s.assignments.size)
            assertEquals(max, s.idsWith(Role.IMPOSTER).size)
            s.assignments.values.forEach {
                val expected = if (it.role == Role.IMPOSTER) "Orchard" else "Apple"
                assertEquals(expected, it.assignedWord)
            }
        }
    }

    @Test fun `every imposter gets the same clue and only the role, not the other imposters`() {
        val s = newGame(20, GameSettings(imposterCount = 9), seed = 3)
        val imposters = s.assignments.values.filter { it.role == Role.IMPOSTER }
        assertEquals(9, imposters.size)
        assertEquals(setOf("Orchard"), imposters.map { it.assignedWord }.toSet())
        // An assignment holds only its own player's role and word.
        imposters.forEach { assertEquals(Role.IMPOSTER, it.role) }
    }

    @Test fun `card is hidden before the next player and only visible while revealed`() {
        var s = newGame()
        assertNull(GameEngine.revealedAssignment(s))
        s = GameEngine.revealCard(s)
        assertEquals("p1", GameEngine.revealedAssignment(s)!!.playerId)
        s = GameEngine.hideCard(s)
        assertEquals(GamePhase.CardDistribution(1, isRevealed = false), s.phase)
        assertNull(GameEngine.revealedAssignment(s))
    }

    @Test fun `backgrounding re-hides the current card without advancing`() {
        val s = GameEngine.hideCurrentCard(GameEngine.revealCard(newGame()))
        assertEquals(GamePhase.CardDistribution(0, isRevealed = false), s.phase)
    }

    @Test fun `last card leads to discussion round 1`() {
        assertEquals(GamePhase.Discussion(1), newGame().throughCards().phase)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `self vote is rejected`() {
        val s = GameEngine.startVoting(newGame().throughCards())
        GameEngine.submitVote(s, GameEngine.currentVoter(s)!!.id)
    }

    @Test fun `tie eliminates nobody and returns to discussion`() {
        // 4 players, round 1 order p1..p4: p1->p2, p2->p1, p3->p1, p4->p2 => 2-2 tie.
        var s = GameEngine.startVoting(newGame(4).throughCards())
        listOf("p2", "p1", "p1", "p2").forEach { s = GameEngine.submitVote(s, it) }
        val reveal = s.phase as GamePhase.VoteReveal
        assertTrue(reveal.round.outcome is VoteOutcome.Tie)
        assertTrue(s.eliminatedPlayerIds.isEmpty())
        assertEquals(GamePhase.Discussion(2), GameEngine.continueAfterReveal(s).phase)
    }

    @Test fun `civilians win when the only imposter is voted out and guesses wrong`() {
        val s0 = newGame().throughCards()
        val imposter = s0.idsWith(Role.IMPOSTER).single()
        val someone = s0.idsWith(Role.CIVILIAN).first()
        var s = GameEngine.continueAfterReveal(s0.everyoneVotes(imposter, someone))
        assertEquals(GamePhase.FinalGuess(imposter, 1), s.phase)
        s = GameEngine.submitFinalGuess(s, "banana")
        val result = (s.phase as GamePhase.Finished).result
        assertEquals(Team.CIVILIANS, result.winner)
    }

    @Test fun `correct final guess wins for imposters, ignoring case and whitespace`() {
        val s0 = newGame().throughCards()
        val imposter = s0.idsWith(Role.IMPOSTER).single()
        val someone = s0.idsWith(Role.CIVILIAN).first()
        val s = GameEngine.submitFinalGuess(GameEngine.continueAfterReveal(s0.everyoneVotes(imposter, someone)), "  aPPle ")
        assertEquals(Team.IMPOSTERS, (s.phase as GamePhase.Finished).result.winner)
    }

    @Test fun `without final guess, civilians win immediately`() {
        val s0 = newGame(settings = GameSettings(finalGuessEnabled = false)).throughCards()
        val imposter = s0.idsWith(Role.IMPOSTER).single()
        val s = GameEngine.continueAfterReveal(s0.everyoneVotes(imposter, s0.idsWith(Role.CIVILIAN).first()))
        assertEquals(Team.CIVILIANS, (s.phase as GamePhase.Finished).result.winner)
    }

    @Test fun `with two imposters a wrong final guess keeps the game going, then civilians win`() {
        val s0 = newGame(7, GameSettings(imposterCount = 2)).throughCards()
        val (first, second) = s0.idsWith(Role.IMPOSTER)
        val civilian = s0.idsWith(Role.CIVILIAN).first()

        var s = GameEngine.continueAfterReveal(s0.everyoneVotes(first, civilian))
        assertEquals(GamePhase.FinalGuess(first, 1), s.phase)
        s = GameEngine.submitFinalGuess(s, "orchard") // the clue, not the main word
        assertEquals(GamePhase.Discussion(2), s.phase)
        assertFalse(s.finalGuesses.single().correct)

        s = GameEngine.continueAfterReveal(s.everyoneVotes(second, civilian))
        s = GameEngine.submitFinalGuess(s, "pear")
        val result = (s.phase as GamePhase.Finished).result
        assertEquals(Team.CIVILIANS, result.winner)
        assertEquals(listOf(first, second), result.eliminatedPlayerIds)
    }

    @Test fun `a correct guess by the second imposter wins and earns the bonus`() {
        val s0 = newGame(7, GameSettings(imposterCount = 2)).throughCards()
        val (first, second) = s0.idsWith(Role.IMPOSTER)
        val civilian = s0.idsWith(Role.CIVILIAN).first()
        var s = GameEngine.submitFinalGuess(GameEngine.continueAfterReveal(s0.everyoneVotes(first, civilian)), "nope")
        s = GameEngine.submitFinalGuess(GameEngine.continueAfterReveal(s.everyoneVotes(second, civilian)), " APPLE  ")
        val result = (s.phase as GamePhase.Finished).result
        assertEquals(Team.IMPOSTERS, result.winner)
        assertEquals(5 + 2, result.pointsEarned[second])
        assertEquals(5, result.pointsEarned[first])
    }

    @Test fun `imposters win at parity`() {
        // 3 players, 1 imposter: eliminating a civilian leaves 1 v 1.
        val s0 = newGame(3).throughCards()
        val civilians = s0.idsWith(Role.CIVILIAN)
        val s = GameEngine.continueAfterReveal(s0.everyoneVotes(civilians[0], civilians[1]))
        assertEquals(Team.IMPOSTERS, (s.phase as GamePhase.Finished).result.winner)
    }

    @Test fun `game continues after a civilian is eliminated when imposters are outnumbered`() {
        val s0 = newGame(5).throughCards()
        val civilians = s0.idsWith(Role.CIVILIAN)
        val s = GameEngine.continueAfterReveal(s0.everyoneVotes(civilians[0], civilians[1]))
        assertEquals(GamePhase.Discussion(2), s.phase)
        assertFalse(s.activePlayers.any { it.id == civilians[0] })
        // Eliminated players no longer vote or receive votes.
        val voting = GameEngine.startVoting(s)
        assertEquals(4, GameEngine.speakingOrder(voting, 2).size)
    }

    @Test fun `speaking order rotates each round`() {
        val s = newGame(4).throughCards()
        assertEquals(listOf("p1", "p2", "p3", "p4"), GameEngine.speakingOrder(s, 1).map { it.id })
        assertEquals(listOf("p2", "p3", "p4", "p1"), GameEngine.speakingOrder(s, 2).map { it.id })
    }

    @Test fun `toString does not leak words`() {
        val text = newGame().toString()
        assertFalse(text.contains("Apple"))
        assertFalse(text.contains("Orchard"))
    }
}
