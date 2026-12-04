package com.imposter.party.domain.game

import com.imposter.party.domain.models.GameSettings
import com.imposter.party.domain.models.Player
import com.imposter.party.domain.models.PlayerAssignment
import com.imposter.party.domain.models.Role
import com.imposter.party.domain.models.Team
import com.imposter.party.domain.models.Vote
import com.imposter.party.domain.models.WordPair
import com.imposter.party.domain.scoring.ScoreCalculator
import kotlin.random.Random

/**
 * Pure state transitions for one game. Every function takes a session and returns the next one;
 * invalid calls throw [IllegalStateException] / [IllegalArgumentException]. Rules: docs/game-rules.md.
 */
object GameEngine {

    fun createGameSession(
        id: String,
        players: List<Player>,
        settings: GameSettings,
        wordPair: WordPair,
        random: Random,
    ): GameSession {
        val errors = SetupValidator.validate(players.map { it.name }, settings)
        require(errors.isEmpty()) { "invalid setup: $errors" }
        return GameSession(
            id = id,
            players = players,
            settings = settings,
            wordPair = wordPair,
            assignments = RoleAssigner.assign(players, wordPair, settings.imposterCount, random),
            phase = GamePhase.CardDistribution(currentIndex = 0, isRevealed = false),
        )
    }

    // ---- Card distribution ----

    /** Player whose turn it is to view their card, or null outside card distribution. */
    fun currentCardHolder(session: GameSession): Player? =
        (session.phase as? GamePhase.CardDistribution)?.let { session.players[it.currentIndex] }

    /** The current holder's assignment, only while their card is revealed. */
    fun revealedAssignment(session: GameSession): PlayerAssignment? {
        val phase = session.phase as? GamePhase.CardDistribution ?: return null
        if (!phase.isRevealed) return null
        return session.assignments.getValue(session.players[phase.currentIndex].id)
    }

    fun revealCard(session: GameSession): GameSession {
        val phase = session.phase.expect<GamePhase.CardDistribution>()
        return session.copy(phase = phase.copy(isRevealed = true))
    }

    /** Re-hide the current card without advancing (app backgrounded, screen locked). */
    fun hideCurrentCard(session: GameSession): GameSession {
        val phase = session.phase as? GamePhase.CardDistribution ?: return session
        return session.copy(phase = phase.copy(isRevealed = false))
    }

    /** Hide the card and pass to the next player; after the last card, discussion round 1 begins. */
    fun hideCard(session: GameSession): GameSession {
        val phase = session.phase.expect<GamePhase.CardDistribution>()
        check(phase.isRevealed) { "card was not revealed" }
        val next = phase.currentIndex + 1
        return if (next < session.players.size) {
            session.copy(phase = GamePhase.CardDistribution(currentIndex = next, isRevealed = false))
        } else {
            session.copy(phase = GamePhase.Discussion(round = 1))
        }
    }

    // ---- Discussion ----

    /** Active players rotated so each round starts with a different player. Also the voting order. */
    fun speakingOrder(session: GameSession, round: Int): List<Player> {
        val active = session.activePlayers
        if (active.isEmpty()) return active
        val shift = (round - 1).mod(active.size)
        return active.drop(shift) + active.take(shift)
    }

    fun startVoting(session: GameSession): GameSession {
        val phase = session.phase.expect<GamePhase.Discussion>()
        return session.copy(phase = GamePhase.Voting(phase.round, votes = emptyList()))
    }

    // ---- Voting ----

    fun currentVoter(session: GameSession): Player? {
        val phase = session.phase as? GamePhase.Voting ?: return null
        val voted = phase.votes.map { it.voterId }.toSet()
        return speakingOrder(session, phase.round).firstOrNull { it.id !in voted }
    }

    fun eligibleTargets(session: GameSession, voterId: String): List<Player> =
        session.activePlayers.filter { it.id != voterId }

    fun submitVote(session: GameSession, targetPlayerId: String): GameSession {
        val phase = session.phase.expect<GamePhase.Voting>()
        val voter = checkNotNull(currentVoter(session)) { "everyone has voted" }
        require(targetPlayerId != voter.id) { "self-vote not allowed" }
        require(session.activePlayers.any { it.id == targetPlayerId }) { "target is not an active player" }

        val votes = phase.votes + Vote(voter.id, targetPlayerId)
        if (votes.size < session.activePlayers.size) {
            return session.copy(phase = phase.copy(votes = votes))
        }
        val round = VotingRound(phase.round, votes, VoteCounter.outcome(votes))
        val eliminated = when (val outcome = round.outcome) {
            is VoteOutcome.Eliminated -> session.eliminatedPlayerIds + outcome.playerId
            is VoteOutcome.Tie -> session.eliminatedPlayerIds
        }
        return session.copy(
            rounds = session.rounds + round,
            eliminatedPlayerIds = eliminated,
            phase = GamePhase.VoteReveal(round),
        )
    }

    /** After the tally is shown: revote on tie, final guess, next round, or finish. */
    fun continueAfterReveal(session: GameSession): GameSession {
        val round = session.phase.expect<GamePhase.VoteReveal>().round
        val outcome = round.outcome
        if (outcome is VoteOutcome.Tie) {
            return session.copy(phase = GamePhase.Discussion(round.number + 1))
        }
        outcome as VoteOutcome.Eliminated
        val eliminatedRole = session.assignments.getValue(outcome.playerId).role
        if (eliminatedRole == Role.IMPOSTER && session.settings.finalGuessEnabled) {
            return session.copy(phase = GamePhase.FinalGuess(outcome.playerId, round.number))
        }
        return checkWinningCondition(session, nextRound = round.number + 1)
    }

    // ---- Final guess ----

    fun isCorrectGuess(guess: String, mainWord: String): Boolean =
        guess.trim().equals(mainWord.trim(), ignoreCase = true)

    fun submitFinalGuess(session: GameSession, guess: String): GameSession {
        val phase = session.phase.expect<GamePhase.FinalGuess>()
        val correct = isCorrectGuess(guess, session.wordPair.mainWord)
        val updated = session.copy(
            finalGuesses = session.finalGuesses + FinalGuessAttempt(phase.imposterId, guess.trim(), correct),
        )
        return if (correct) finish(updated, Team.IMPOSTERS)
        else checkWinningCondition(updated, nextRound = phase.round + 1)
    }

    // ---- End of game ----

    fun checkWinningCondition(session: GameSession, nextRound: Int): GameSession {
        val winner = WinChecker.winner(session.assignments, session.activePlayers.map { it.id })
        return if (winner != null) finish(session, winner)
        else session.copy(phase = GamePhase.Discussion(nextRound))
    }

    private fun finish(session: GameSession, winner: Team): GameSession {
        val result = GameResult(
            winner = winner,
            eliminatedPlayerIds = session.eliminatedPlayerIds,
            finalGuesses = session.finalGuesses,
            pointsEarned = ScoreCalculator.calculate(session.assignments, session.rounds, winner, session.finalGuesses),
        )
        return session.copy(phase = GamePhase.Finished(result))
    }

    private inline fun <reified T : GamePhase> GamePhase.expect(): T =
        this as? T ?: throw IllegalStateException("expected ${T::class.simpleName}, was ${this::class.simpleName}")
}
