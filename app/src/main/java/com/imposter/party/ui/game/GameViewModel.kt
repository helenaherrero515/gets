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
import com.imposter.party.data.settings.SettingsRepository
import com.imposter.party.domain.game.GameEngine
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.game.GameSession
import com.imposter.party.domain.game.VoteOutcome
import com.imposter.party.domain.game.WordPairSelector
import com.imposter.party.domain.models.GameSettings
import com.imposter.party.domain.models.Player
import com.imposter.party.domain.models.Role
import com.imposter.party.ui.memes.MemePicker
import com.imposter.party.ui.memes.MemeReaction
import com.imposter.party.ui.memes.ReactionKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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
    private val settings: SettingsRepository,
    private val memes: MemePicker,
    private val random: Random = SecureRandom().asKotlinRandom(),
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private val _session = MutableStateFlow<GameSession?>(null)
    val session: StateFlow<GameSession?> = _session.asStateFlow()

    private val _reaction = MutableStateFlow<MemeReaction?>(null)

    /** Meme to show after a wrong vote or wrong final guess; null when none. */
    val reaction: StateFlow<MemeReaction?> = _reaction.asStateFlow()

    fun dismissReaction() {
        _reaction.value = null
    }

    private val _savedGame = MutableStateFlow<GameSession?>(null)

    /** A game interrupted by an accidental close, offered on Home as Resume / Discard (issue #4). */
    val savedGame: StateFlow<GameSession?> = _savedGame.asStateFlow()

    init {
        viewModelScope.launch { if (_session.value == null) _savedGame.value = activeGame.load() }
    }

    /** Continues the saved game. Revealed cards come back hidden, on the hand-off screen. */
    fun resumeSavedGame() {
        val saved = _savedGame.value ?: return
        _savedGame.value = null
        _session.value = saved
    }

    fun discardSavedGame() {
        _savedGame.value = null
        viewModelScope.launch { activeGame.clear() }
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
        val next = step(current)
        apply(next)
        wrongMove(current, next)?.let { kind ->
            viewModelScope.launch { if (settings.settings.first().memeReactions) _reaction.value = memes.pick(kind) }
        }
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

    /** A civilian was just voted out, or an imposter's final guess just missed. */
    private fun wrongMove(before: GameSession, after: GameSession): ReactionKind? {
        val phase = after.phase
        if (before.phase !is GamePhase.VoteReveal && phase is GamePhase.VoteReveal) {
            val out = phase.round.outcome as? VoteOutcome.Eliminated ?: return null
            if (after.assignments.getValue(out.playerId).role == Role.CIVILIAN) return ReactionKind.WRONG_VOTE
        }
        if (after.finalGuesses.size > before.finalGuesses.size && !after.finalGuesses.last().correct) {
            return ReactionKind.WRONG_GUESS
        }
        return null
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as ImposterApp).container
                GameViewModel(
                    container.wordRepository,
                    container.scoreRepository,
                    container.activeGameRepository,
                    container.settingsRepository,
                    container.memePicker,
                )
            }
        }
    }
}
