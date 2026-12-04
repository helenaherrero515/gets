package com.imposter.party.data.words

import android.content.res.AssetManager
import androidx.room.withTransaction
import com.imposter.party.data.database.CategoryEntity
import com.imposter.party.data.database.ImposterDatabase
import com.imposter.party.data.database.WordPairEntity
import com.imposter.party.data.settings.SettingsRepository
import com.imposter.party.domain.models.Difficulty
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class BundledWords(val version: Int, val categories: List<BundledCategory>, val pairs: List<BundledPair>)

@Serializable
data class BundledCategory(val id: String, val name: String)

@Serializable
data class BundledPair(
    val id: String,
    val mainWord: String,
    val imposterWord: String,
    val categoryId: String,
    val difficulty: Difficulty,
    val tags: List<String> = emptyList(),
)

/**
 * Loads assets/word_pairs.json into Room on first launch or when its version increases.
 * Replaces built-in rows only; custom words and categories are never touched. See docs/adr/0004.
 */
class WordSeeder(
    private val assets: AssetManager,
    private val db: ImposterDatabase,
    private val settings: SettingsRepository,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val bundled = assets.open(ASSET).bufferedReader().use { json.decodeFromString(BundledWords.serializer(), it.readText()) }
        if (bundled.version <= settings.seededWordsVersion()) return@withContext

        val dao = db.wordDao()
        db.withTransaction {
            dao.deleteBuiltInPairs()
            dao.upsertCategories(bundled.categories.map { CategoryEntity(it.id, it.name, isCustom = false) })
            dao.upsertPairs(
                bundled.pairs.map {
                    WordPairEntity(it.id, it.mainWord, it.imposterWord, it.categoryId, it.difficulty, it.tags, isCustom = false)
                },
            )
            dao.deleteEmptyBuiltInCategories()
        }
        settings.setSeededWordsVersion(bundled.version)
    }

    companion object {
        const val ASSET = "word_pairs.json"
    }
}
