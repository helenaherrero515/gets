package com.imposter.party.domain.game

import com.imposter.party.domain.models.PlayerAssignment
import com.imposter.party.domain.models.Role
import com.imposter.party.domain.models.Team

object WinChecker {
    /** Winner given the currently active players, or null if the game continues. */
    fun winner(assignments: Map<String, PlayerAssignment>, activePlayerIds: Collection<String>): Team? {
        val active = activePlayerIds.mapNotNull { assignments[it] }
        val imposters = active.count { it.role == Role.IMPOSTER }
        val civilians = active.size - imposters
        return when {
            imposters == 0 -> Team.CIVILIANS
            imposters >= civilians -> Team.IMPOSTERS
            else -> null
        }
    }
}
