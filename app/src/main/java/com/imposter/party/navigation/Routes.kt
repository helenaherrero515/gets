package com.imposter.party.navigation

import com.imposter.party.domain.game.GamePhase

object Routes {
    const val HOME = "home"
    const val SETUP = "setup"
    const val CATEGORIES = "categories"
    const val CARDS = "cards"
    const val DISCUSSION = "discussion"
    const val VOTING = "voting"
    const val RESULTS = "results"
    const val SCOREBOARD = "scoreboard"
    const val WORDS = "words"
    const val SETTINGS = "settings"

    /** Play screen that shows [phase]; the NavHost follows the session's phase. */
    fun forPhase(phase: GamePhase): String = when (phase) {
        is GamePhase.CardDistribution -> CARDS
        is GamePhase.Discussion -> DISCUSSION
        is GamePhase.Voting, is GamePhase.VoteReveal -> VOTING
        is GamePhase.FinalGuess, is GamePhase.Finished -> RESULTS
    }
}
