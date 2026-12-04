package com.imposter.party.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.imposter.party.ImposterApp
import com.imposter.party.data.database.PlayerProfileEntity
import com.imposter.party.data.repository.ScoreRepository
import com.imposter.party.data.repository.WordRepository
import com.imposter.party.data.settings.SettingsRepository
import com.imposter.party.domain.game.SetupValidator
import com.imposter.party.domain.models.Category
import com.imposter.party.domain.models.GameSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val players: List<String> = emptyList(),
    val defaults: GameSettings = GameSettings(),
    val categories: List<Category> = emptyList(),
    val pairCount: Int = 0,
    val leader: PlayerProfileEntity? = null,
    val gamesPlayed: Int = 0,
) {
    /** The next round can start straight from Home when the remembered crew is a valid game. */
    val canQuickStart: Boolean
        get() = SetupValidator.validate(players, defaults.copy(imposterCount = imposters)).isEmpty()

    val imposters: Int
        get() = defaults.imposterCount.coerceIn(1, SetupValidator.maxImposters(players.size.coerceAtLeast(SetupValidator.MIN_PLAYERS)))
}

class HomeViewModel(words: WordRepository, scores: ScoreRepository, settings: SettingsRepository) : ViewModel() {
    val state: StateFlow<HomeUiState> = combine(
        settings.lastPlayersFlow,
        settings.settings,
        words.observeCategories(),
        words.observePairCount(),
        combine(scores.observeLeaderboard(), scores.observeHistory()) { board, history -> board to history.size },
    ) { players, appSettings, categories, pairs, (board, games) ->
        HomeUiState(players, appSettings.defaultGame, categories, pairs, board.firstOrNull { it.totalPoints > 0 }, games)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val c = (this[APPLICATION_KEY] as ImposterApp).container
                HomeViewModel(c.wordRepository, c.scoreRepository, c.settingsRepository)
            }
        }
    }
}
