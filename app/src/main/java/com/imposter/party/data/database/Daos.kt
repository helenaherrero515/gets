package com.imposter.party.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM categories ORDER BY isCustom, name COLLATE NOCASE")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM word_pairs WHERE categoryId = :categoryId ORDER BY mainWord COLLATE NOCASE")
    fun observePairs(categoryId: String): Flow<List<WordPairEntity>>

    @Query("SELECT * FROM word_pairs")
    suspend fun allPairs(): List<WordPairEntity>

    @Query("SELECT * FROM word_pairs ORDER BY mainWord COLLATE NOCASE")
    fun observeAllPairs(): Flow<List<WordPairEntity>>

    @Query("SELECT COUNT(*) FROM word_pairs")
    fun observePairCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM categories")
    fun observeCategoryCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM categories WHERE lower(name) = lower(:name) AND id != :excludeId")
    suspend fun countCategoriesNamed(name: String, excludeId: String): Int

    @Query(
        "SELECT COUNT(*) FROM word_pairs WHERE categoryId = :categoryId AND id != :excludeId " +
            "AND lower(mainWord) = lower(:mainWord) AND lower(clueWord) = lower(:clueWord)",
    )
    suspend fun countDuplicates(categoryId: String, mainWord: String, clueWord: String, excludeId: String): Int

    @Upsert suspend fun upsertCategories(categories: List<CategoryEntity>)
    @Upsert suspend fun upsertPairs(pairs: List<WordPairEntity>)

    @Query("UPDATE categories SET name = :name WHERE id = :id AND isCustom = 1")
    suspend fun renameCustomCategory(id: String, name: String)

    @Query("DELETE FROM categories WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomCategory(id: String)

    @Query("DELETE FROM word_pairs WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomPair(id: String)

    @Query("DELETE FROM word_pairs WHERE isCustom = 0")
    suspend fun deleteBuiltInPairs()

    /** Built-in categories that no longer hold any pairs (custom pairs may live in built-in categories). */
    @Query("DELETE FROM categories WHERE isCustom = 0 AND id NOT IN (SELECT DISTINCT categoryId FROM word_pairs)")
    suspend fun deleteEmptyBuiltInCategories()
}

@Dao
interface ScoreDao {
    @Query("SELECT * FROM player_profiles ORDER BY totalPoints DESC, displayName COLLATE NOCASE")
    fun observeLeaderboard(): Flow<List<PlayerProfileEntity>>

    @Query("SELECT * FROM game_history ORDER BY playedAt DESC")
    fun observeHistory(): Flow<List<GameHistoryEntity>>

    @Query("SELECT wordPairId FROM game_history ORDER BY playedAt DESC LIMIT :limit")
    suspend fun recentPairIds(limit: Int): List<String>

    @Query("SELECT * FROM player_profiles WHERE nameKey IN (:keys)")
    suspend fun profiles(keys: List<String>): List<PlayerProfileEntity>

    @Upsert suspend fun upsertProfiles(profiles: List<PlayerProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: GameHistoryEntity)

    @Query("DELETE FROM player_profiles") suspend fun clearProfiles()
    @Query("DELETE FROM game_history") suspend fun clearHistory()
}

@Dao
interface ActiveGameDao {
    @Query("SELECT * FROM active_game WHERE slot = 0")
    suspend fun get(): ActiveGameEntity?

    @Upsert suspend fun put(entity: ActiveGameEntity)

    @Query("DELETE FROM active_game") suspend fun clear()
}
