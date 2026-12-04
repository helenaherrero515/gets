package com.imposter.party.data.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.imposter.party.domain.models.Difficulty

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val isCustom: Boolean,
)

@Entity(
    tableName = "word_pairs",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("categoryId")],
)
data class WordPairEntity(
    @PrimaryKey val id: String,
    val mainWord: String,
    val imposterWord: String,
    val categoryId: String,
    val difficulty: Difficulty,
    val tags: List<String>,
    val isCustom: Boolean,
)

/** Leaderboard row. Players are matched across games by case-insensitive name. */
@Entity(tableName = "player_profiles")
data class PlayerProfileEntity(
    @PrimaryKey val nameKey: String,
    val displayName: String,
    val totalPoints: Int = 0,
    val civilianWins: Int = 0,
    val imposterWins: Int = 0,
    val gamesPlayed: Int = 0,
)

@Entity(tableName = "game_history", indices = [Index("playedAt")])
data class GameHistoryEntity(
    @PrimaryKey val gameId: String,
    val playedAt: Long,
    val winner: String,
    val wordPairId: String,
    val mainWord: String,
    val imposterWord: String,
    val playerCount: Int,
    val imposterCount: Int,
    /** JSON of the finished GameSession, for the history detail view. */
    val sessionJson: String,
)

/** Single-row snapshot of the game in progress, for recovery after an accidental close. */
@Entity(tableName = "active_game")
data class ActiveGameEntity(
    @PrimaryKey val slot: Int = 0,
    val sessionJson: String,
    val updatedAt: Long,
)
