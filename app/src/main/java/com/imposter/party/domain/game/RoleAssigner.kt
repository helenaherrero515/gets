package com.imposter.party.domain.game

import com.imposter.party.domain.models.Player
import com.imposter.party.domain.models.PlayerAssignment
import com.imposter.party.domain.models.Role
import com.imposter.party.domain.models.WordPair
import kotlin.random.Random

object RoleAssigner {
    /** Exactly [imposterCount] distinct imposters; every player gets one assignment. Keyed by player id. */
    fun assign(
        players: List<Player>,
        pair: WordPair,
        imposterCount: Int,
        random: Random,
    ): Map<String, PlayerAssignment> {
        require(imposterCount in 1 until players.size) { "imposterCount out of range" }
        require(players.map { it.id }.toSet().size == players.size) { "duplicate player ids" }
        val imposterIds = players.shuffled(random).take(imposterCount).map { it.id }.toSet()
        return players.associate { player ->
            val role = if (player.id in imposterIds) Role.IMPOSTER else Role.CIVILIAN
            val word = if (role == Role.IMPOSTER) pair.imposterWord else pair.mainWord
            player.id to PlayerAssignment(player.id, role, word)
        }
    }
}
