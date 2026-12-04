package com.imposter.party.domain.game

import com.imposter.party.domain.models.GameSettings

sealed interface SetupError {
    data class TooFewPlayers(val min: Int) : SetupError
    data class TooManyPlayers(val max: Int) : SetupError
    data object BlankName : SetupError
    data class DuplicateName(val name: String) : SetupError
    data class InvalidImposterCount(val max: Int) : SetupError
    data class InvalidTimer(val seconds: Int) : SetupError
}

object SetupValidator {
    const val MIN_PLAYERS = 3
    const val MAX_PLAYERS = 20

    /** Imposters must be strictly fewer than civilians at the start. */
    fun maxImposters(playerCount: Int): Int = ((playerCount - 1) / 2).coerceAtLeast(1)

    fun validate(playerNames: List<String>, settings: GameSettings): List<SetupError> = buildList {
        val count = playerNames.size
        if (count < MIN_PLAYERS) add(SetupError.TooFewPlayers(MIN_PLAYERS))
        if (count > MAX_PLAYERS) add(SetupError.TooManyPlayers(MAX_PLAYERS))

        val trimmed = playerNames.map { it.trim() }
        if (trimmed.any { it.isEmpty() }) add(SetupError.BlankName)
        trimmed.filter { it.isNotEmpty() }
            .groupBy { it.lowercase() }
            .values
            .filter { it.size > 1 }
            .forEach { add(SetupError.DuplicateName(it.first())) }

        if (count >= MIN_PLAYERS) {
            val max = maxImposters(count)
            if (settings.imposterCount !in 1..max) add(SetupError.InvalidImposterCount(max))
        }
        settings.timerSeconds?.let { if (it !in GameSettings.TIMER_OPTIONS) add(SetupError.InvalidTimer(it)) }
    }
}
