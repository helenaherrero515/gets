package com.imposter.party.domain.game

import com.imposter.party.domain.models.GameSettings
import com.imposter.party.domain.models.Player
import com.imposter.party.domain.models.PlayerAssignment
import com.imposter.party.domain.models.Team
import com.imposter.party.domain.models.Vote
import com.imposter.party.domain.models.WordPair
import kotlinx.serialization.Serializable

@Serializable
data class VotingRound(val number: Int, val votes: List<Vote>, val outcome: VoteOutcome)

@Serializable
data class FinalGuessAttempt(val imposterId: String, val guess: String, val correct: Boolean)

@Serializable
data class GameResult(
    val winner: Team,
    val eliminatedPlayerIds: List<String>,
    val finalGuesses: List<FinalGuessAttempt>,
    val pointsEarned: Map<String, Int>,
)

@Serializable
sealed interface GamePhase {
    @Serializable
    data class CardDistribution(val currentIndex: Int, val isRevealed: Boolean) : GamePhase

    @Serializable
    data class Discussion(val round: Int) : GamePhase

    @Serializable
    data class Voting(val round: Int, val votes: List<Vote>) : GamePhase

    @Serializable
    data class VoteReveal(val round: VotingRound) : GamePhase

    @Serializable
    data class FinalGuess(val imposterId: String, val round: Int) : GamePhase

    @Serializable
    data class Finished(val result: GameResult) : GamePhase
}

/**
 * The whole state of a game in progress. Immutable; advanced only through [GameEngine].
 * Contains secret words — never log it (toString is redacted).
 */
@Serializable
data class GameSession(
    val id: String,
    /** Setup order; used for card distribution so the shuffle never leaks. */
    val players: List<Player>,
    val settings: GameSettings,
    val wordPair: WordPair,
    val assignments: Map<String, PlayerAssignment>,
    val eliminatedPlayerIds: List<String> = emptyList(),
    val rounds: List<VotingRound> = emptyList(),
    val finalGuesses: List<FinalGuessAttempt> = emptyList(),
    val phase: GamePhase,
) {
    val activePlayers: List<Player> get() = players.filter { it.id !in eliminatedPlayerIds }

    override fun toString(): String =
        "GameSession(id=$id, players=${players.size}, phase=${phase::class.simpleName}, <secrets redacted>)"
}
