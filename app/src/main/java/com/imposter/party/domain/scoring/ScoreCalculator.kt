package com.imposter.party.domain.scoring

import com.imposter.party.domain.game.FinalGuessAttempt
import com.imposter.party.domain.game.VoteOutcome
import com.imposter.party.domain.game.VotingRound
import com.imposter.party.domain.models.PlayerAssignment
import com.imposter.party.domain.models.Role
import com.imposter.party.domain.models.Team

/** Point values: docs/game-rules.md#scoring. */
object ScoringRules {
    const val CIVILIAN_CORRECT_VOTE = 2
    const val CIVILIAN_TEAM_WIN = 3
    const val IMPOSTER_TEAM_WIN = 5
    const val IMPOSTER_CORRECT_GUESS = 2
}

object ScoreCalculator {
    /** Points per player id for one finished game. Every player appears, possibly with 0. */
    fun calculate(
        assignments: Map<String, PlayerAssignment>,
        rounds: List<VotingRound>,
        winner: Team,
        finalGuesses: List<FinalGuessAttempt>,
    ): Map<String, Int> {
        val points = assignments.keys.associateWith { 0 }.toMutableMap()
        fun award(playerId: String, amount: Int) { points[playerId] = points.getValue(playerId) + amount }
        fun roleOf(id: String) = assignments.getValue(id).role

        // Each round eliminates at most one player, so a voter can earn this at most once per round.
        for (round in rounds) {
            val outcome = round.outcome as? VoteOutcome.Eliminated ?: continue
            if (roleOf(outcome.playerId) != Role.IMPOSTER) continue
            round.votes
                .filter { it.targetPlayerId == outcome.playerId && roleOf(it.voterId) == Role.CIVILIAN }
                .map { it.voterId }
                .distinct()
                .forEach { award(it, ScoringRules.CIVILIAN_CORRECT_VOTE) }
        }

        val winningRole = if (winner == Team.CIVILIANS) Role.CIVILIAN else Role.IMPOSTER
        val teamPoints = if (winner == Team.CIVILIANS) ScoringRules.CIVILIAN_TEAM_WIN else ScoringRules.IMPOSTER_TEAM_WIN
        assignments.values.filter { it.role == winningRole }.forEach { award(it.playerId, teamPoints) }

        finalGuesses.filter { it.correct }.map { it.imposterId }.distinct()
            .forEach { award(it, ScoringRules.IMPOSTER_CORRECT_GUESS) }

        return points
    }
}
