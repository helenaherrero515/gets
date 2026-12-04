package com.imposter.party.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.imposter.party.ImposterApp
import com.imposter.party.data.repository.ActiveGameRepository
import com.imposter.party.data.repository.ScoreRepository
import com.imposter.party.data.repository.WordRepository
import com.imposter.party.domain.game.GameEngine
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.game.GameSession
import com.imposter.party.domain.game.WordPairSelector
import com.imposter.party.domain.models.GameSettings
import com.imposter.party.domain.models.Player
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.security.SecureRandom
import java.util.UUID
import kotlin.random.Random
import kotlin.random.asKotlinRandom

/**
 * Holds the game in progress for every play screen. Thin by design: each action is one
 * [GameEngine] call, then the new session is persisted (docs/architecture.md#data-flow).
 */
class GameViewModel(
    private val words: WordRepository,
    private val scores: ScoreRepository,
    private val activeGame: ActiveGameRepository,
    private val random: Random = SecureRandom().asKotlinRandom(),
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private val _session = MutableStateFlow<GameSession?>(null)
    val session: StateFlow<GameSession?> = _session.asStateFlow()

    /** Restores a game interrupted by an accidental close. Revealed cards come back hidden. */
    fun resumeSavedGame() = viewModelScope.launch {
        if (_session.value == null) _session.value = activeGame.load()
    }

    /** Returns false (and starts nothing) if no word pair matches [settings]. */
    fun startGame(playerNames: List<String>, settings: GameSettings, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        val candidates = WordPairSelector.eligible(words.allPairs(), settings)
        val pair = WordPairSelector.select(candidates, scores.recentPairIds(), random)
        if (pair == null) {
            onResult(false)
            return@launch
        }
        val players = playerNames.mapIndexed { i, name -> Player(id = "p${i + 1}", name = name.trim()) }
        apply(GameEngine.createGameSession(UUID.randomUUID().toString(), players, settings, pair, random))
        onResult(true)
    }

    fun revealCard() = transition(GameEngine::revealCard)
    fun hideCard() = transition(GameEngine::hideCard)
    fun hideCurrentCard() = transition(GameEngine::hideCurrentCard)
    fun startVoting() = transition(GameEngine::startVoting)
    fun submitVote(targetPlayerId: String) = transition { GameEngine.submitVote(it, targetPlayerId) }
    fun continueAfterReveal() = transition(GameEngine::continueAfterReveal)
    fun submitFinalGuess(guess: String) = transition { GameEngine.submitFinalGuess(it, guess) }

    fun abandonGame() {
        _session.value = null
        viewModelScope.launch { activeGame.clear() }
    }

    private fun transition(step: (GameSession) -> GameSession) {
        val current = _session.value ?: return
        apply(step(current))
    }

    private fun apply(next: GameSession) {
        _session.value = next
        viewModelScope.launch {
            if (next.phase is GamePhase.Finished) {
                scores.recordGame(next, playedAt = clock())
                activeGame.clear()
            } else {
                activeGame.save(next, now = clock())
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as ImposterApp).container
                GameViewModel(container.wordRepository, container.scoreRepository, container.activeGameRepository)
            }
        }
    }
}
