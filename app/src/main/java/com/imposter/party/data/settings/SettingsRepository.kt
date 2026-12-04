package com.imposter.party.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.imposter.party.domain.models.Difficulty
import com.imposter.party.domain.models.GameSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class AppSettings(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    /** Show a meme when the group votes out a civilian or an imposter's final guess misses. */
    val memeReactions: Boolean = true,
    /** Defaults pre-filled on the setup screens. */
    val defaultGame: GameSettings = GameSettings(),
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(context: Context) {
    private val store = context.dataStore

    private object Keys {
        val SOUND = booleanPreferencesKey("sound")
        val HAPTICS = booleanPreferencesKey("haptics")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val MEME_REACTIONS = booleanPreferencesKey("meme_reactions")
        val IMPOSTERS = intPreferencesKey("default_imposters")
        val DIFFICULTY = stringPreferencesKey("default_difficulty")
        val INCLUDE_CUSTOM = booleanPreferencesKey("default_include_custom")
        val TIMER = intPreferencesKey("default_timer_seconds") // 0 = off
        val SCORE_TRACKING = booleanPreferencesKey("default_score_tracking")
        val FINAL_GUESS = booleanPreferencesKey("default_final_guess")
        val SEEDED_WORDS_VERSION = intPreferencesKey("seeded_words_version")
        val LAST_PLAYERS = stringPreferencesKey("last_players") // newline-separated
    }

    val settings: Flow<AppSettings> = store.data.map { it.toAppSettings() }

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        store.edit { p ->
            val next = transform(p.toAppSettings())
            p[Keys.SOUND] = next.soundEnabled
            p[Keys.HAPTICS] = next.hapticsEnabled
            p[Keys.REDUCED_MOTION] = next.reducedMotion
            p[Keys.MEME_REACTIONS] = next.memeReactions
            p[Keys.IMPOSTERS] = next.defaultGame.imposterCount
            p[Keys.DIFFICULTY] = next.defaultGame.difficulty.name
            p[Keys.INCLUDE_CUSTOM] = next.defaultGame.includeCustomWords
            p[Keys.TIMER] = next.defaultGame.timerSeconds ?: 0
            p[Keys.SCORE_TRACKING] = next.defaultGame.scoreTracking
            p[Keys.FINAL_GUESS] = next.defaultGame.finalGuessEnabled
        }
    }

    private fun Preferences.toAppSettings(): AppSettings {
        val d = GameSettings()
        return AppSettings(
            soundEnabled = this[Keys.SOUND] ?: true,
            hapticsEnabled = this[Keys.HAPTICS] ?: true,
            reducedMotion = this[Keys.REDUCED_MOTION] ?: false,
            memeReactions = this[Keys.MEME_REACTIONS] ?: true,
            defaultGame = GameSettings(
                imposterCount = this[Keys.IMPOSTERS] ?: d.imposterCount,
                difficulty = this[Keys.DIFFICULTY]?.let { runCatching { Difficulty.valueOf(it) }.getOrNull() } ?: d.difficulty,
                includeCustomWords = this[Keys.INCLUDE_CUSTOM] ?: d.includeCustomWords,
                timerSeconds = this[Keys.TIMER]?.takeIf { it > 0 },
                scoreTracking = this[Keys.SCORE_TRACKING] ?: d.scoreTracking,
                finalGuessEnabled = this[Keys.FINAL_GUESS] ?: d.finalGuessEnabled,
            ),
        )
    }

    val lastPlayersFlow: Flow<List<String>> = store.data.map { p ->
        p[Keys.LAST_PLAYERS]?.split('\n')?.filter { it.isNotBlank() } ?: emptyList()
    }

    /** Player names from the last game, so setup starts where the group left off. */
    suspend fun lastPlayers(): List<String> =
        store.data.first()[Keys.LAST_PLAYERS]?.split('\n')?.filter { it.isNotBlank() } ?: emptyList()

    suspend fun setLastPlayers(names: List<String>) {
        store.edit { it[Keys.LAST_PLAYERS] = names.joinToString("\n") { n -> n.replace('\n', ' ') } }
    }

    suspend fun seededWordsVersion(): Int = store.data.first()[Keys.SEEDED_WORDS_VERSION] ?: 0

    suspend fun setSeededWordsVersion(version: Int) {
        store.edit { it[Keys.SEEDED_WORDS_VERSION] = version }
    }

    suspend fun reset() {
        store.edit { it.clear() }
    }
}
