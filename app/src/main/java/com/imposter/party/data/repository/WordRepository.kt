package com.imposter.party.data.repository

import com.imposter.party.data.database.CategoryEntity
import com.imposter.party.data.database.WordDao
import com.imposter.party.data.database.toDomain
import com.imposter.party.data.database.toEntity
import com.imposter.party.domain.models.Category
import com.imposter.party.domain.models.Difficulty
import com.imposter.party.domain.models.WordPair
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

sealed interface WordPairError {
    data object MissingWord : WordPairError
    data object SameWords : WordPairError
    data object Duplicate : WordPairError
}

class WordRepository(private val dao: WordDao) {

    fun observeCategories(): Flow<List<Category>> = dao.observeCategories().map { list -> list.map { it.toDomain() } }

    fun observePairs(categoryId: String): Flow<List<WordPair>> =
        dao.observePairs(categoryId).map { list -> list.map { it.toDomain() } }

    suspend fun allPairs(): List<WordPair> = dao.allPairs().map { it.toDomain() }

    fun observeAllPairs(): Flow<List<WordPair>> = dao.observeAllPairs().map { list -> list.map { it.toDomain() } }

    fun observePairCount(): Flow<Int> = dao.observePairCount()

    fun observeCategoryCount(): Flow<Int> = dao.observeCategoryCount()

    /** True if another category (built-in or custom) already has this name. */
    suspend fun categoryNameTaken(name: String, excludeId: String = ""): Boolean =
        dao.countCategoriesNamed(name.trim(), excludeId) > 0

    /** Creates (id = null) or edits a custom pair. Returns an error instead of saving invalid input. */
    suspend fun saveCustomPair(
        id: String?,
        mainWord: String,
        clueWord: String,
        categoryId: String,
        difficulty: Difficulty,
    ): WordPairError? {
        val main = mainWord.trim()
        val clue = clueWord.trim()
        if (main.isEmpty() || clue.isEmpty()) return WordPairError.MissingWord
        if (main.equals(clue, ignoreCase = true)) return WordPairError.SameWords
        val pairId = id ?: "custom-${UUID.randomUUID()}"
        if (dao.countDuplicates(categoryId, main, clue, excludeId = pairId) > 0) return WordPairError.Duplicate
        val pair = WordPair(pairId, main, clue, categoryId, difficulty, isCustom = true)
        dao.upsertPairs(listOf(pair.toEntity()))
        return null
    }

    suspend fun deleteCustomPair(id: String) = dao.deleteCustomPair(id)

    suspend fun createCategory(name: String): String {
        val id = "custom-${UUID.randomUUID()}"
        dao.upsertCategories(listOf(CategoryEntity(id, name.trim(), isCustom = true)))
        return id
    }

    suspend fun renameCategory(id: String, name: String) = dao.renameCustomCategory(id, name.trim())

    /** Deletes a custom category and (by cascade) its pairs. Built-in categories are untouched. */
    suspend fun deleteCategory(id: String) = dao.deleteCustomCategory(id)
}
