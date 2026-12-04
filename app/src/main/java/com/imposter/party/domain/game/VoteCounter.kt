package com.imposter.party.domain.game

import com.imposter.party.domain.models.Vote
import kotlinx.serialization.Serializable

@Serializable
sealed interface VoteOutcome {
    val tally: Map<String, Int>

    @Serializable
    data class Eliminated(val playerId: String, override val tally: Map<String, Int>) : VoteOutcome

    @Serializable
    data class Tie(val playerIds: Set<String>, override val tally: Map<String, Int>) : VoteOutcome
}

object VoteCounter {
    fun tally(votes: List<Vote>): Map<String, Int> = votes.groupingBy { it.targetPlayerId }.eachCount()

    /** Strict plurality eliminates; any tie for most votes eliminates nobody. */
    fun outcome(votes: List<Vote>): VoteOutcome {
        require(votes.isNotEmpty()) { "no votes" }
        val tally = tally(votes)
        val top = tally.values.max()
        val leaders = tally.filterValues { it == top }.keys
        return if (leaders.size == 1) VoteOutcome.Eliminated(leaders.single(), tally)
        else VoteOutcome.Tie(leaders, tally)
    }
}
