package com.imposter.party.ui.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.imposter.party.ImposterApp
import com.imposter.party.data.repository.WordRepository
import com.imposter.party.data.settings.SettingsRepository
import com.imposter.party.domain.game.SetupError
import com.imposter.party.domain.game.SetupValidator
import com.imposter.party.domain.game.WordPairSelector
import com.imposter.party.domain.models.Category
import com.imposter.party.domain.models.Difficulty
import com.imposter.party.domain.models.GameSettings
import com.imposter.party.domain.models.WordPair
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Which word source is picked on the setup screen. */
sealed interface WordSource {
    data object Random : WordSource
    data class InCategory(val categoryId: String) : WordSource
    data object MyWords : WordSource
}

data class SetupForm(
    val players: List<String> = emptyList(),
    val nameInput: String = "",
    /** Index of the chip being renamed, or null when the input adds a new player. */
    val editingIndex: Int? = null,
    val imposters: Int = 1,
    val source: WordSource = WordSource.Random,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val includeCustomWords: Boolean = true,
    val base: GameSettings = GameSettings(),
)

data class SetupUiState(
    val form: SetupForm,
    val categories: List<Category>,
    val errors: List<SetupError>,
    val maxImposters: Int,
    val matchingPairs: Int,
    val inputError: String?,
) {
    val canStart get() = errors.isEmpty() && matchingPairs > 0
}

class SetupViewModel(
    private val words: WordRepository,
    private val settings: SettingsRepository,
) : ViewModel() {

    private val form = MutableStateFlow(SetupForm())
    private val pairs = MutableStateFlow<List<WordPair>>(emptyList())

    init {
        viewModelScope.launch {
            val defaults = settings.settings.first().defaultGame
            val last = settings.lastPlayers()
            form.value = SetupForm(
                players = last,
                imposters = defaults.imposterCount,
                difficulty = defaults.difficulty,
                includeCustomWords = defaults.includeCustomWords,
                base = defaults,
            ).clampImposters()
            pairs.value = words.allPairs()
            // Remember the crew as it's edited, so Home's player rail and quick start keep it.
            form.map { it.players }.distinctUntilChanged().drop(1).collect { settings.setLastPlayers(it) }
        }
    }

    val state: StateFlow<SetupUiState> = combine(form, words.observeCategories(), pairs) { f, cats, all ->
        val settings = f.toSettings()
        SetupUiState(
            form = f,
            categories = cats,
            errors = SetupValidator.validate(f.players, settings),
            maxImposters = SetupValidator.maxImposters(f.players.size.coerceAtLeast(SetupValidator.MIN_PLAYERS)),
            matchingPairs = WordPairSelector.eligible(all, settings).size,
            inputError = f.inputError(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SetupUiState(SetupForm(), emptyList(), emptyList(), 1, 0, null))

    fun onNameInput(text: String) = form.update { it.copy(nameInput = text.take(MAX_NAME)) }

    /** Adds the typed name, or saves the rename of the chip being edited. */
    fun submitName() = form.update { f ->
        val name = f.nameInput.trim()
        if (f.inputError() != null || name.isEmpty()) return@update f
        val players = f.editingIndex?.let { i -> f.players.toMutableList().also { it[i] = name } } ?: (f.players + name)
        f.copy(players = players, nameInput = "", editingIndex = null).clampImposters()
    }

    fun startEditing(index: Int) = form.update { it.copy(editingIndex = index, nameInput = it.players[index]) }

    fun cancelEditing() = form.update { it.copy(editingIndex = null, nameInput = "") }

    fun removePlayer(index: Int) = form.update { f ->
        f.copy(players = f.players.filterIndexed { i, _ -> i != index }, editingIndex = null, nameInput = if (f.editingIndex != null) "" else f.nameInput)
            .clampImposters()
    }

    fun changeImposters(delta: Int) = form.update { f ->
        val max = SetupValidator.maxImposters(f.players.size.coerceAtLeast(SetupValidator.MIN_PLAYERS))
        f.copy(imposters = (f.imposters + delta).coerceIn(1, max))
    }

    fun selectSource(source: WordSource) = form.update { it.copy(source = source) }
    fun selectDifficulty(difficulty: Difficulty) = form.update { it.copy(difficulty = difficulty) }
    fun setIncludeCustomWords(on: Boolean) = form.update { it.copy(includeCustomWords = on) }

    /** Players and settings for [com.imposter.party.ui.game.GameViewModel.startGame]; remembers the list. */
    fun confirm(): Pair<List<String>, GameSettings>? {
        val s = state.value
        if (!s.canStart) return null
        val f = s.form
        viewModelScope.launch { settings.setLastPlayers(f.players) }
        return f.players to f.toSettings()
    }

    private fun SetupForm.toSettings() = base.copy(
        imposterCount = imposters,
        categoryId = (source as? WordSource.InCategory)?.categoryId,
        customOnly = source == WordSource.MyWords,
        difficulty = difficulty,
        includeCustomWords = includeCustomWords || source == WordSource.MyWords,
    )

    private fun SetupForm.clampImposters(): SetupForm {
        val max = SetupValidator.maxImposters(players.size.coerceAtLeast(SetupValidator.MIN_PLAYERS))
        return copy(imposters = imposters.coerceIn(1, max))
    }

    private fun SetupForm.inputError(): String? {
        val name = nameInput.trim()
        if (name.isEmpty()) return null
        val clash = players.withIndex().any { (i, p) -> i != editingIndex && p.trim().equals(name, ignoreCase = true) }
        return when {
            clash -> "$name is already playing"
            editingIndex == null && players.size >= SetupValidator.MAX_PLAYERS -> "20 players max"
            else -> null
        }
    }

    companion object {
        const val MAX_NAME = 16

        val Factory = viewModelFactory {
            initializer {
                val c = (this[APPLICATION_KEY] as ImposterApp).container
                SetupViewModel(c.wordRepository, c.settingsRepository)
            }
        }
    }
}
