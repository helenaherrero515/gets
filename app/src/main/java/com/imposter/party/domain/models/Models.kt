package com.imposter.party.domain.models

import kotlinx.serialization.Serializable

@Serializable
enum class Role { CIVILIAN, IMPOSTER }

@Serializable
enum class Team { CIVILIANS, IMPOSTERS }

@Serializable
enum class Difficulty { EASY, NORMAL, HARD }

@Serializable
data class Player(val id: String, val name: String)

@Serializable
data class Category(val id: String, val name: String, val isCustom: Boolean)

@Serializable
data class WordPair(
    val id: String,
    val mainWord: String,
    val imposterWord: String,
    val categoryId: String,
    val difficulty: Difficulty,
    val tags: List<String> = emptyList(),
    val isCustom: Boolean = false,
)

@Serializable
data class PlayerAssignment(val playerId: String, val role: Role, val assignedWord: String)

@Serializable
data class Vote(val voterId: String, val targetPlayerId: String)
