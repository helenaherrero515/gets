package com.imposter.party.navigation

import com.imposter.party.domain.game.GamePhase

object Routes {
    const val HOME = "home"
    const val SETUP = "setup"
    const val CARDS = "cards"
    const val DISCUSSION = "discussion"
    const val VOTING = "voting"
    const val FINAL_GUESS = "final-guess"
    const val RESULTS = "results"
    const val SCOREBOARD = "scoreboard"
    const val WORDS = "words"
    const val SETTINGS = "settings"

    /** Routes that belong to a game in progress (back asks before abandoning). */
    val PLAY = setOf(CARDS, DISCUSSION, VOTING, FINAL_GUESS)

    /** Play screen that shows [phase]; the NavHost follows the session's phase. */
    fun forPhase(phase: GamePhase): String = when (phase) {
        is GamePhase.CardDistribution -> CARDS
        is GamePhase.Discussion -> DISCUSSION
        is GamePhase.Voting, is GamePhase.VoteReveal -> VOTING
        is GamePhase.FinalGuess -> FINAL_GUESS
        is GamePhase.Finished -> RESULTS
    }
}
