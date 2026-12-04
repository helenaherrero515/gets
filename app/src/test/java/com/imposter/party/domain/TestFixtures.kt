package com.imposter.party.domain

import com.imposter.party.domain.models.Difficulty
import com.imposter.party.domain.models.Player
import com.imposter.party.domain.models.WordPair

fun players(count: Int): List<Player> = (1..count).map { Player(id = "p$it", name = "Player $it") }

val applePair = WordPair(
    id = "food-001",
    mainWord = "Apple",
    imposterWord = "Orange",
    categoryId = "food",
    difficulty = Difficulty.NORMAL,
)
