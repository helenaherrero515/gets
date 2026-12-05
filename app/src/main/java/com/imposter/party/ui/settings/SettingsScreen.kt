package com.imposter.party.ui.settings

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import com.imposter.party.ui.components.fadingEdges
import androidx.compose.foundation.background
import com.imposter.party.ui.components.ImposterDialog
import com.imposter.party.ui.components.RollingNumber
import com.imposter.party.ui.components.enterStagger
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.imposter.party.ui.components.IconChip
import com.imposter.party.ui.components.InfoPill
import com.imposter.party.ui.components.SectionHeader
import com.imposter.party.ui.components.HeroTitle
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Lavender
import com.imposter.party.ui.components.SecondaryButton
import com.imposter.party.ui.components.SegmentedControl
import com.imposter.party.ui.theme.Border
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.Pink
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

    val scroll = rememberScrollState()
    Column(
        // Scrolled content fades out under the status bar; the nav bar has its own fade at the bottom.
        Modifier.fillMaxSize().fadingEdges(scroll, top = 16.dp, bottom = 0.dp, topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()).verticalScroll(scroll)
            .padding(start = 20.dp, end = 20.dp, bottom = BottomNavHeight + 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HeroTitle("Settings", Lavender, SusMood.SUS)

        Group(Modifier.enterStagger(0), "Feel", ImposterIcons.Sparkle, Pink) {
            Toggle(ImposterIcons.Volume, Primary, "Sound", "Cute blips and pops", s.soundEnabled) { on -> vm.update { it.copy(soundEnabled = on) } }
            Toggle(ImposterIcons.Vibrate, Orange, "Haptics", "Buzz on reveal and timer", s.hapticsEnabled) { on -> vm.update { it.copy(hapticsEnabled = on) } }
            Toggle(ImposterIcons.Waves, Primary, "Reduce motion", "Fewer animations", s.reducedMotion) { on -> vm.update { it.copy(reducedMotion = on) } }
            Toggle(ImposterIcons.Smile, Pink, "Meme reactions", "\"MALI!\" on wrong calls", s.memeReactions) { on -> vm.update { it.copy(memeReactions = on) } }
        }

        Group(Modifier.enterStagger(1), "New game defaults", ImposterIcons.PlayFilled, Primary) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconChip(ImposterIcons.Mask, Primary, 36.dp)
                Text("Imposters", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f).padding(start = 12.dp))
                CircleIconButton(ImposterIcons.Minus, "Fewer imposters", { vm.updateGame { it.copy(imposterCount = (it.imposterCount - 1).coerceAtLeast(1)) } }, container = SurfaceRaised, enabled = g.imposterCount > 1)
                RollingNumber(g.imposterCount, MaterialTheme.typography.headlineSmall, Modifier.padding(horizontal = 14.dp))
                val max = SetupValidator.maxImposters(SetupValidator.MAX_PLAYERS)
                CircleIconButton(ImposterIcons.Plus, "More imposters", { vm.updateGame { it.copy(imposterCount = (it.imposterCount + 1).coerceAtMost(max)) } }, container = Primary, enabled = g.imposterCount < max)
            }
            Label("Difficulty", ImposterIcons.Gauge, Orange)
            SegmentedControl(listOf("Easy", "Normal", "Hard"), Difficulty.entries.indexOf(g.difficulty), { i -> vm.updateGame { it.copy(difficulty = Difficulty.entries[i]) } })
            Label("Clue timer", ImposterIcons.Timer, Primary)
            val timers = GameSettings.TIMER_OPTIONS
            SegmentedControl(listOf("Off", "30s", "45s", "60s", "90s"), timers.indexOf(g.timerSeconds).coerceAtLeast(0), { i -> vm.updateGame { it.copy(timerSeconds = timers[i]) } })
            Toggle(ImposterIcons.Star, Pink, "Mix in my words", "Custom pairs in every category", g.includeCustomWords) { on -> vm.updateGame { it.copy(includeCustomWords = on) } }
            Toggle(ImposterIcons.Crown, Orange, "Score tracking", "Points on the scoreboard", g.scoreTracking) { on -> vm.updateGame { it.copy(scoreTracking = on) } }
            Toggle(ImposterIcons.Flag, Primary, "Final guess", "Caught imposter guesses once", g.finalGuessEnabled) { on -> vm.updateGame { it.copy(finalGuessEnabled = on) } }
        }

        Group(Modifier.enterStagger(2), "Data", ImposterIcons.Database, Orange) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                InfoPill(ImposterIcons.Phone, "On this phone", Primary)
                InfoPill(ImposterIcons.Shield, "No internet", Pink)
            }
            SecondaryButton("Reset all local data", { confirmReset = true }, leadingIcon = ImposterIcons.Trash, height = 56.dp)
        }

        Group(Modifier.enterStagger(3), "About", ImposterIcons.Info, Primary) {
            Text("GETS ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleSmall)
            Text(
                "Nunito font © The Nunito Project Authors (OFL 1.1)",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
            )
        }
    }

    if (confirmReset) {
        ImposterDialog(
            title = "Reset all local data?",
            text = "Scores, history, your custom words and categories, any saved game and all settings will be deleted. Built-in words stay. This can't be undone.",
            confirmLabel = "Reset",
            onConfirm = {
                confirmReset = false
                vm.resetAll(onReset)
            },
            dismissLabel = "Keep",
            onDismiss = { confirmReset = false },
            destructive = true,
        )
    }}

@Composable
private fun Group(modifier: Modifier, title: String, icon: ImageVector, tint: Color, content: @Composable () -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title, icon, tint)
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Card).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) { content() }
    }
}

@Composable
private fun Label(text: String, icon: ImageVector, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconChip(icon, tint, 36.dp)
        Text(text, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun Toggle(icon: ImageVector, tint: Color, title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IconChip(icon, tint, 36.dp)
        Column(Modifier.weight(1f).widthIn(max = 240.dp)) {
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
