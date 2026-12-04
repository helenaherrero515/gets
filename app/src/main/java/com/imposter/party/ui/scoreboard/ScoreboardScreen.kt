package com.imposter.party.ui.scoreboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.imposter.party.ImposterApp
import com.imposter.party.data.database.GameHistoryEntity
import com.imposter.party.data.repository.ScoreRepository
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.models.Role as PlayerRole
import com.imposter.party.ui.components.BottomNavHeight
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.PlayerAvatar
import com.imposter.party.ui.components.SecondaryButton
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Success
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextSecondary
import com.imposter.party.ui.theme.Warning
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

class ScoreboardViewModel(private val scores: ScoreRepository) : ViewModel() {
    val leaderboard = scores.observeLeaderboard().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val history = scores.observeHistory().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun detail(entry: GameHistoryEntity) = scores.decodeSession(entry)
    fun clearAll() = viewModelScope.launch { scores.clearScoresAndHistory() }

    companion object {
        val Factory = viewModelFactory {
            initializer { ScoreboardViewModel((this[APPLICATION_KEY] as ImposterApp).container.scoreRepository) }
        }
    }
}

/** Scoreboard and history (issue #12). No mockup; reuses the Home leader card and Results avatars. */
@Composable
fun ScoreboardScreen(vm: ScoreboardViewModel = viewModel(factory = ScoreboardViewModel.Factory)) {
    val board by vm.leaderboard.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    var confirmClear by remember { mutableStateOf(false) }
    var open by remember { mutableStateOf<GameHistoryEntity?>(null) }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = BottomNavHeight + 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Scores", style = MaterialTheme.typography.headlineMedium)

        val leader = board.firstOrNull()
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Card).padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Sus(mood = SusMood.HAPPY, size = 60.dp)
            Column {
                if (leader != null) {
                    Text("${leader.displayName} leads", style = MaterialTheme.typography.titleLarge)
                    Text("${leader.totalPoints} pts · ${history.size} games played", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                } else {
                    Text("No scores yet", style = MaterialTheme.typography.titleLarge)
                    Text("Finish a game to start the leaderboard.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                }
            }
        }

        if (board.isNotEmpty()) {
            Text("Rankings", style = MaterialTheme.typography.titleMedium)
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Card).padding(vertical = 6.dp)) {
                board.forEachIndexed { i, p ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("${i + 1}", style = MaterialTheme.typography.titleMedium, color = if (i == 0) Warning else TextMuted, modifier = Modifier.width(22.dp))
                        PlayerAvatar(p.displayName, i)
                        Column(Modifier.weight(1f)) {
                            Text(p.displayName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${p.gamesPlayed} played · ${p.civilianWins} civilian · ${p.imposterWins} imposter wins",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                            )
                        }
                        Text("${p.totalPoints}", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }

        if (history.isNotEmpty()) {
            Text("Recent games", style = MaterialTheme.typography.titleMedium)
            history.take(30).forEach { h ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Card)
                        .clickable(role = Role.Button, onClickLabel = "Show game details") { open = h }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("${h.mainWord} / ${h.clueWord}", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${if (h.winner == "CIVILIANS") "Civilians" else "Imposters"} won · ${h.playerCount} players · " +
                                DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(h.playedAt)),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )
                    }
                    Icon(ImposterIcons.Chevron, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
                }
            }
            SecondaryButton("Clear scores & history", { confirmClear = true }, leadingIcon = ImposterIcons.Trash)
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear scores and history?") },
            text = { Text("Every player's points and all past games will be deleted from this phone. This can't be undone.") },
            confirmButton = { TextButton(onClick = { vm.clearAll(); confirmClear = false }) { Text("Clear") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Keep") } },
        )
    }

    open?.let { entry ->
        val s = vm.detail(entry)
        AlertDialog(
            onDismissRequest = { open = null },
            title = { Text("${entry.mainWord} / ${entry.clueWord}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val result = (s?.phase as? GamePhase.Finished)?.result
                    Text(if (entry.winner == "CIVILIANS") "Civilians won" else "Imposters won", color = if (entry.winner == "CIVILIANS") Success else Warning)
                    s?.players?.forEach { p ->
                        val imposter = s.assignments[p.id]?.role == PlayerRole.IMPOSTER
                        Text(
                            "${p.name}${if (imposter) " · imposter" else ""}  +${result?.pointsEarned?.get(p.id) ?: 0}",
                            color = if (imposter) Warning else TextSecondary,
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { open = null }) { Text("Close") } },
        )
    }
}
