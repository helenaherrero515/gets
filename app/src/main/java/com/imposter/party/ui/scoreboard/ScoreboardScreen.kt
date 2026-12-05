package com.imposter.party.ui.scoreboard

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import com.imposter.party.ui.components.fadingEdges
import androidx.compose.foundation.background
import com.imposter.party.ui.components.ImposterDialog
import com.imposter.party.ui.components.enterStagger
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.imposter.party.ui.components.IconChip
import com.imposter.party.ui.components.HeroTitle
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.InfoPill
import com.imposter.party.ui.components.SectionHeader
import com.imposter.party.ui.components.PlayerAvatar
import com.imposter.party.ui.components.SecondaryButton
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.Pink
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.Success
import com.imposter.party.ui.theme.TextMuted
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

    val scroll = rememberScrollState()
    Column(
        // Scrolled content fades out under the status bar; the nav bar has its own fade at the bottom.
        Modifier.fillMaxSize().fadingEdges(scroll, top = 16.dp, bottom = 0.dp, topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()).verticalScroll(scroll)
            .padding(start = 20.dp, end = 20.dp, bottom = BottomNavHeight + 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HeroTitle("Scores", Orange, SusMood.HAPPY)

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
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                        InfoPill(ImposterIcons.Star, "${leader.totalPoints} pts", Orange)
                        InfoPill(ImposterIcons.PlayFilled, "${history.size}", Primary)
                    }
                } else {
                    Text("No scores yet", style = MaterialTheme.typography.titleLarge)
                    Text("Play a game first.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                }
            }
        }

        if (board.isNotEmpty()) {
            SectionHeader("Rankings", ImposterIcons.Crown, Orange)
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Card).padding(vertical = 6.dp)) {
                board.forEachIndexed { i, p ->
                    Row(
                        Modifier.enterStagger(i).fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (i == 0) Icon(ImposterIcons.Crown, contentDescription = "First", tint = Warning, modifier = Modifier.size(22.dp))
                        else Text("${i + 1}", style = MaterialTheme.typography.titleMedium, color = TextMuted, modifier = Modifier.width(22.dp))
                        PlayerAvatar(p.displayName, i)
                        Column(Modifier.weight(1f)) {
                            Text(p.displayName, style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                InfoPill(ImposterIcons.PlayFilled, "${p.gamesPlayed}", Primary)
                                InfoPill(ImposterIcons.Users, "${p.civilianWins}", Pink)
                                InfoPill(ImposterIcons.Mask, "${p.imposterWins}", Orange)
                            }
                        }
                        Text("${p.totalPoints}", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }

        if (history.isNotEmpty()) {
            SectionHeader("Recent games", ImposterIcons.Flag, Pink)
            history.take(30).forEachIndexed { i, h ->
                Row(
                    Modifier.enterStagger(board.size + i).fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Card)
                        .clickable(role = Role.Button, onClickLabel = "Show game details") { open = h }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("${h.mainWord} / ${h.clueWord}", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                            val civ = h.winner == "CIVILIANS"
                            InfoPill(if (civ) ImposterIcons.Users else ImposterIcons.Mask, if (civ) "Civilians" else "Imposters", if (civ) Pink else Orange)
                            InfoPill(ImposterIcons.Users, "${h.playerCount}", Primary)
                            InfoPill(ImposterIcons.Flag, DateFormat.getDateInstance(DateFormat.SHORT).format(Date(h.playedAt)), Primary)
                        }
                    }
                    Icon(ImposterIcons.Chevron, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
                }
            }
            SecondaryButton("Clear scores & history", { confirmClear = true }, leadingIcon = ImposterIcons.Trash)
        }
    }

    if (confirmClear) {
        ImposterDialog(
            title = "Clear scores and history?",
            text = "Every player's points and all past games will be deleted from this phone. This can't be undone.",
            confirmLabel = "Clear",
            onConfirm = { vm.clearAll(); confirmClear = false },
            dismissLabel = "Keep",
            onDismiss = { confirmClear = false },
            destructive = true,
        )
    }

    open?.let { entry ->
        val s = vm.detail(entry)
        val civ = entry.winner == "CIVILIANS"
        ImposterDialog(
            title = "${entry.mainWord} / ${entry.clueWord}",
            text = if (civ) "Civilians won" else "Imposters won",
            mood = SusMood.HAPPY,
            confirmLabel = "Close",
            onConfirm = { open = null },
            onDismiss = { open = null },
        ) {
            val result = (s?.phase as? GamePhase.Finished)?.result
            s?.players?.forEachIndexed { i, p ->
                val imposter = s.assignments[p.id]?.role == PlayerRole.IMPOSTER
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlayerAvatar(p.name, i, size = 32.dp)
                    Text(p.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    if (imposter) InfoPill(ImposterIcons.Mask, "imposter", Warning)
                    Text("+${result?.pointsEarned?.get(p.id) ?: 0}", style = MaterialTheme.typography.titleSmall, color = Success)
                }
            }
        }
    }
}
