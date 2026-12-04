package com.imposter.party

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.imposter.party.data.database.ImposterDatabase
import com.imposter.party.data.repository.ActiveGameRepository
import com.imposter.party.data.repository.ScoreRepository
import com.imposter.party.data.repository.WordRepository
import com.imposter.party.data.settings.SettingsRepository
import com.imposter.party.data.words.WordSeeder
import com.imposter.party.ui.memes.MemePicker

/** Manual dependency graph (docs/adr/0002). One instance, owned by [ImposterApp]. */
class AppContainer(context: Context) {
    private val database = ImposterDatabase.create(context)

    val settingsRepository = SettingsRepository(context)
    val wordRepository = WordRepository(database.wordDao())
    val scoreRepository = ScoreRepository(database)
    val activeGameRepository = ActiveGameRepository(database.activeGameDao())
    val wordSeeder = WordSeeder(context.assets, database, settingsRepository)
    val memePicker = MemePicker(context.assets)

    /**
     * Settings → Reset all local data: scores, history, custom words and categories, the saved game
     * and settings. Built-in words are seeded again, so the app works straight away.
     */
    suspend fun resetAllData() = withContext(Dispatchers.IO) {
        database.clearAllTables()
        settingsRepository.reset()
        wordSeeder.ensureSeeded()
    }
}
