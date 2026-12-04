package com.imposter.party.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.imposter.party.AppContainer
import com.imposter.party.BuildConfig
import com.imposter.party.ImposterApp
import com.imposter.party.data.settings.AppSettings
import com.imposter.party.domain.game.SetupValidator
import com.imposter.party.domain.models.Difficulty
import com.imposter.party.domain.models.GameSettings
import com.imposter.party.ui.components.BottomNavHeight
import com.imposter.party.ui.components.CircleIconButton
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.SecondaryButton
import com.imposter.party.ui.components.SegmentedControl
import com.imposter.party.ui.theme.Border
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Danger
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.SurfaceRaised
import com.imposter.party.ui.theme.TextMuted
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val container: AppContainer) : ViewModel() {
    val settings = container.settingsRepository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun update(transform: (AppSettings) -> AppSettings) = viewModelScope.launch { container.settingsRepository.update(transform) }
    fun updateGame(transform: (GameSettings) -> GameSettings) = update { it.copy(defaultGame = transform(it.defaultGame)) }
    fun resetAll(done: () -> Unit) = viewModelScope.launch { container.resetAllData(); done() }

    companion object {
        val Factory = viewModelFactory {
            initializer { SettingsViewModel((this[APPLICATION_KEY] as ImposterApp).container) }
        }
    }
}

/** Settings (issue #14). No mockup; built from the design system. */
@Composable
fun SettingsScreen(onReset: () -> Unit, vm: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val g = s.defaultGame
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = BottomNavHeight + 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        Group("Feel") {
            Toggle("Sound", "Gentle tones when the timer ends and votes lock in", s.soundEnabled) { on -> vm.update { it.copy(soundEnabled = on) } }
            Toggle("Haptics", "A buzz on reveal and when the timer ends", s.hapticsEnabled) { on -> vm.update { it.copy(hapticsEnabled = on) } }
            Toggle("Reduce motion", "Skip card and screen animations", s.reducedMotion) { on -> vm.update { it.copy(reducedMotion = on) } }
            Toggle("Meme reactions", "\"MALI!\" when a civilian is voted out or a guess misses", s.memeReactions) { on -> vm.update { it.copy(memeReactions = on) } }
        }

        Group("New game defaults") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Imposters", style = MaterialTheme.typography.titleSmall)
                    Text("Capped by player count when you deal", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                CircleIconButton(ImposterIcons.Minus, "Fewer imposters", { vm.updateGame { it.copy(imposterCount = (it.imposterCount - 1).coerceAtLeast(1)) } }, container = SurfaceRaised, enabled = g.imposterCount > 1)
                Text("${g.imposterCount}", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(horizontal = 14.dp))
                val max = SetupValidator.maxImposters(SetupValidator.MAX_PLAYERS)
                CircleIconButton(ImposterIcons.Plus, "More imposters", { vm.updateGame { it.copy(imposterCount = (it.imposterCount + 1).coerceAtMost(max)) } }, container = Primary, enabled = g.imposterCount < max)
            }
            Label("Difficulty")
            SegmentedControl(listOf("Easy", "Normal", "Hard"), Difficulty.entries.indexOf(g.difficulty), { i -> vm.updateGame { it.copy(difficulty = Difficulty.entries[i]) } })
            Label("Clue timer")
            val timers = GameSettings.TIMER_OPTIONS
            SegmentedControl(listOf("Off", "30s", "45s", "60s", "90s"), timers.indexOf(g.timerSeconds).coerceAtLeast(0), { i -> vm.updateGame { it.copy(timerSeconds = timers[i]) } })
            Toggle("Include my words", "Mix your custom pairs into normal categories", g.includeCustomWords) { on -> vm.updateGame { it.copy(includeCustomWords = on) } }
            Toggle("Score tracking", "Add points to the scoreboard after each game", g.scoreTracking) { on -> vm.updateGame { it.copy(scoreTracking = on) } }
            Toggle("Final imposter guess", "A caught imposter gets one guess at the word", g.finalGuessEnabled) { on -> vm.updateGame { it.copy(finalGuessEnabled = on) } }
        }

        Group("Data") {
            Text(
                "Everything stays on this phone: no account, no internet. Reset removes scores, history, your words and categories, a saved game and these settings.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
            )
            SecondaryButton("Reset all local data", { confirmReset = true }, leadingIcon = ImposterIcons.Trash, height = 56.dp)
        }

        Group("About") {
            Text("Imposter ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleSmall)
            Text(
                "Works fully offline. Nunito font © The Nunito Project Authors, SIL Open Font License 1.1.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
            )
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset all local data?") },
            text = { Text("Scores, history, your custom words and categories, any saved game and all settings will be deleted. Built-in words stay. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    vm.resetAll(onReset)
                }) { Text("Reset", color = Danger) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Keep") } },
        )
    }
}

@Composable
private fun Group(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Card).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) { content() }
    }
}

@Composable
private fun Label(text: String) = Text(text, style = MaterialTheme.typography.titleSmall)

@Composable
private fun Toggle(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).widthIn(max = 260.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(checkedTrackColor = Primary, uncheckedTrackColor = SurfaceRaised, uncheckedBorderColor = Border),
        )
    }
}
