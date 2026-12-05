package com.imposter.party.ui.setup

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.imposter.party.ui.components.PillTextField
import com.imposter.party.ui.components.RollingNumber
import com.imposter.party.ui.components.fadingEdges
import com.imposter.party.ui.components.popIn
import com.imposter.party.ui.theme.Motion
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.imposter.party.domain.game.SetupError
import com.imposter.party.domain.models.Difficulty
import com.imposter.party.domain.models.GameSettings
import com.imposter.party.ui.components.ChoiceChip
import com.imposter.party.ui.components.CircleIconButton
import com.imposter.party.ui.components.IconChip
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.InfoPill
import com.imposter.party.ui.components.SectionHeader
import com.imposter.party.ui.components.PlayerAvatar
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.SegmentedControl
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.Border
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Danger
import com.imposter.party.ui.theme.NavInactive
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.Pink
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.SurfaceRaised
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.Track

/** Game setup (issues #2, #3). Mockup: docs/design/mockups/Setup.dc.html. */
@Composable
fun SetupScreen(
    onBack: () -> Unit,
    onDeal: (players: List<String>, settings: GameSettings) -> Unit,
    vm: SetupViewModel = viewModel(factory = SetupViewModel.Factory),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val form = state.form

    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        val scroll = rememberScrollState()
        Column(
            Modifier.weight(1f).fadingEdges(scroll).verticalScroll(scroll).padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircleIconButton(ImposterIcons.Back, "Back", onBack)
                Text("Game setup", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                Sus(mood = SusMood.SUS, size = 44.dp)
            }

            Players(state, vm)
            ImposterStepper(form.imposters, form.players.size, state.maxImposters, vm::changeImposters)
            WordSourcePicker(state, vm)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader("Difficulty", ImposterIcons.Gauge, Primary)
                val levels = Difficulty.entries
                SegmentedControl(
                    options = listOf("Easy", "Normal", "Hard"),
                    selectedIndex = levels.indexOf(form.difficulty),
                    onSelect = { vm.selectDifficulty(levels[it]) },
                )
            }
        }

        Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val reason = blockingReason(state)
            AnimatedVisibility(
                visible = reason != null,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                enter = fadeIn(tween(Motion.SHORT)) + expandVertically(tween(Motion.SHORT, easing = Motion.EaseOut)),
                exit = fadeOut(tween(Motion.PRESS)) + shrinkVertically(tween(Motion.SHORT, easing = Motion.EaseOut)),
            ) {
                // Keeps showing the last reason while it leaves.
                var last by remember { mutableStateOf("") }
                if (reason != null) last = reason
                Text(last, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            PrimaryButton(
                "Deal the cards",
                onClick = { vm.confirm()?.let { (players, settings) -> onDeal(players, settings) } },
                enabled = state.canStart,
                trailingIcon = ImposterIcons.ArrowRight,
            )
        }
    }
}

private fun blockingReason(state: SetupUiState): String? {
    state.errors.firstOrNull()?.let { e ->
        return when (e) {
            is SetupError.TooFewPlayers -> "Add at least ${e.min} players"
            is SetupError.TooManyPlayers -> "${e.max} players max"
            SetupError.BlankName -> "Every player needs a name"
            is SetupError.DuplicateName -> "Two players are called ${e.name}"
            is SetupError.InvalidImposterCount -> "Up to ${e.max} imposters for this many players"
            is SetupError.InvalidTimer -> "Pick a timer of 30, 45, 60 or 90 seconds"
        }
    }
    if (state.matchingPairs == 0) return "No words match. Pick another category or difficulty"
    return null
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = modifier)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Players(state: SetupUiState, vm: SetupViewModel) {
    val form = state.form
    // Names already there when the screen opened appear quietly; only new arrivals pop in.
    val initialPlayers = remember { form.players.toSet() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader("Players", ImposterIcons.Users, Pink) {
            Text("${form.players.size}/20", style = MaterialTheme.typography.titleSmall, color = TextMuted)
        }
        if (form.players.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                form.players.forEachIndexed { i, name ->
                    key(name) {
                        PlayerChip(
                            name = name,
                            index = i,
                            editing = form.editingIndex == i,
                            onEdit = { vm.startEditing(i) },
                            onRemove = { vm.removePlayer(i) },
                            modifier = if (name in initialPlayers) Modifier else Modifier.popIn(from = 0.6f),
                        )
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            val editing = form.editingIndex != null
            PillTextField(
                value = form.nameInput,
                onValueChange = vm::onNameInput,
                placeholder = if (editing) "Rename player" else "Add a player name",
                contentDescription = if (editing) "Rename player" else "New player name",
                isError = state.inputError != null,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { vm.submitName() }),
                modifier = Modifier.weight(1f),
            )
            if (editing) CircleIconButton(ImposterIcons.Close, "Cancel rename", vm::cancelEditing, container = SurfaceRaised, size = 52.dp)
            CircleIconButton(
                if (editing) ImposterIcons.Check else ImposterIcons.Plus,
                if (editing) "Save name" else "Add player",
                vm::submitName,
                container = SurfaceRaised,
                size = 52.dp,
                enabled = form.nameInput.isNotBlank() && state.inputError == null,
            )
        }
        AnimatedVisibility(
            visible = state.inputError != null,
            enter = fadeIn(tween(Motion.SHORT)) + expandVertically(tween(Motion.SHORT, easing = Motion.EaseOut)),
            exit = fadeOut(tween(Motion.PRESS)) + shrinkVertically(tween(Motion.SHORT, easing = Motion.EaseOut)),
        ) {
            var last by remember { mutableStateOf("") }
            state.inputError?.let { last = it }
            Text(last, style = MaterialTheme.typography.bodySmall, color = Danger)
        }
    }
}

@Composable
private fun PlayerChip(name: String, index: Int, editing: Boolean, onEdit: () -> Unit, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    val ring by animateColorAsState(if (editing) Accent else Card, Motion.fade(), label = "chipRing")
    Row(
        modifier
            .clip(CircleShape)
            .background(Card)
            .border(2.dp, ring, CircleShape)
            .padding(start = 5.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            Modifier.clip(CircleShape).clickable(role = Role.Button, onClickLabel = "Rename $name", onClick = onEdit),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PlayerAvatar(name, index, size = 32.dp)
            Text(name, style = MaterialTheme.typography.labelLarge, modifier = Modifier.widthIn(max = 140.dp), maxLines = 1)
        }
        CircleIconButton(ImposterIcons.Close, "Remove $name", onRemove, container = Card, tint = NavInactive, size = 44.dp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ImposterStepper(imposters: Int, players: Int, max: Int, onChange: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Card).padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconChip(ImposterIcons.Mask, Primary, 36.dp)
        Column(Modifier.weight(1f).padding(start = 2.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SectionTitle("Imposters")
            val civilians = (players - imposters).coerceAtLeast(0)
            // Wraps the second pill onto its own line at large font sizes instead of clipping it.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                InfoPill(ImposterIcons.Users, "$civilians", Pink)
                InfoPill(ImposterIcons.Flag, "max $max", Orange)
            }
        }
        CircleIconButton(ImposterIcons.Minus, "Fewer imposters", { onChange(-1) }, container = SurfaceRaised, enabled = imposters > 1)
        RollingNumber(imposters, MaterialTheme.typography.headlineLarge, Modifier.widthIn(min = 28.dp))
        CircleIconButton(ImposterIcons.Plus, "More imposters", { onChange(+1) }, container = Primary, enabled = imposters < max)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordSourcePicker(state: SetupUiState, vm: SetupViewModel) {
    val form = state.form
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader("Category", ImposterIcons.Grid, Orange) {
            InfoPill(ImposterIcons.Vault, "${state.matchingPairs}", Orange)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip("Random", form.source == WordSource.Random, { vm.selectSource(WordSource.Random) }, icon = ImposterIcons.Shuffle)
            state.categories.filter { !it.isCustom }.forEach { c ->
                val source = WordSource.InCategory(c.id)
                ChoiceChip(c.name, form.source == source, { vm.selectSource(source) })
            }
            state.categories.filter { it.isCustom }.forEach { c ->
                val source = WordSource.InCategory(c.id)
                ChoiceChip(c.name, form.source == source, { vm.selectSource(source) })
            }
            ChoiceChip("My words", form.source == WordSource.MyWords, { vm.selectSource(WordSource.MyWords) }, icon = ImposterIcons.Star)
        }
        if (form.source != WordSource.MyWords) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Track)
                    .clickable(role = Role.Switch) { vm.setIncludeCustomWords(!form.includeCustomWords) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconChip(ImposterIcons.Star, Pink, 28.dp)
                Spacer(Modifier.size(10.dp))
                Text("Mix in my words", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                Spacer(Modifier.size(8.dp))
                Switch(
                    checked = form.includeCustomWords,
                    onCheckedChange = null,
                    colors = SwitchDefaults.colors(checkedTrackColor = Primary, uncheckedTrackColor = SurfaceRaised, uncheckedBorderColor = Border),
                )
            }
        }
    }
}
