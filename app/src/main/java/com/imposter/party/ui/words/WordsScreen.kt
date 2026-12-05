package com.imposter.party.ui.words

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import com.imposter.party.ui.components.fadingEdges
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import com.imposter.party.ui.components.ImposterDialog
import com.imposter.party.ui.components.PillTextField
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.Motion
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.imposter.party.ImposterApp
import com.imposter.party.data.repository.WordPairError
import com.imposter.party.data.repository.WordRepository
import com.imposter.party.domain.models.Category
import com.imposter.party.domain.models.Difficulty
import com.imposter.party.domain.models.WordPair
import com.imposter.party.ui.components.BottomNavHeight
import com.imposter.party.ui.components.ChoiceChip
import com.imposter.party.ui.components.CircleIconButton
import com.imposter.party.ui.components.IconChip
import com.imposter.party.ui.components.HeroTitle
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.components.InfoPill
import com.imposter.party.ui.components.enterStagger
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.SecondaryButton
import com.imposter.party.ui.components.SegmentedControl
import com.imposter.party.ui.theme.Border
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Danger
import com.imposter.party.ui.theme.NavInactive
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.Pink
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.SurfaceRaised
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.Warning
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WordsViewModel(private val words: WordRepository) : ViewModel() {
    val categories = words.observeCategories().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val pairs = words.observeAllPairs().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun savePair(id: String?, main: String, clue: String, categoryId: String, difficulty: Difficulty, done: (WordPairError?) -> Unit) =
        viewModelScope.launch { done(words.saveCustomPair(id, main, clue, categoryId, difficulty)) }

    fun deletePair(id: String) = viewModelScope.launch { words.deleteCustomPair(id) }

    /** Creates (id = null) or renames a custom category. Returns an error message, or null when saved. */
    fun saveCategory(id: String?, name: String, done: (String?) -> Unit) = viewModelScope.launch {
        val trimmed = name.trim()
        when {
            trimmed.isEmpty() -> done("Give the category a name")
            words.categoryNameTaken(trimmed, id ?: "") -> done("There's already a category called $trimmed")
            id == null -> { words.createCategory(trimmed); done(null) }
            else -> { words.renameCategory(id, trimmed); done(null) }
        }
    }

    fun deleteCategory(id: String) = viewModelScope.launch { words.deleteCategory(id) }

    companion object {
        val Factory = viewModelFactory {
            initializer { WordsViewModel((this[APPLICATION_KEY] as ImposterApp).container.wordRepository) }
        }
    }
}

private sealed interface Editing {
    data class Pair(val pair: WordPair?, val categoryId: String) : Editing
    data class NewCategory(val unused: Unit = Unit) : Editing
    data class RenameCategory(val category: Category) : Editing
    data class DeleteCategory(val category: Category) : Editing
}

/** Word Vault (issue #13). Built-in pairs are read-only; clue words stay hidden until tapped. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordsScreen(vm: WordsViewModel = viewModel(factory = WordsViewModel.Factory)) {
    val categories by vm.categories.collectAsStateWithLifecycle()
    val pairs by vm.pairs.collectAsStateWithLifecycle()
    var selectedId by remember { mutableStateOf<String?>(null) }
    val selected = categories.firstOrNull { it.id == selectedId } ?: categories.firstOrNull()
    var peeked by remember { mutableStateOf(setOf<String>()) }
    var editing by remember { mutableStateOf<Editing?>(null) }
    val reduced = LocalReducedMotion.current

    val scroll = rememberScrollState()
    Column(
        // Scrolled content fades out under the status bar; the nav bar has its own fade at the bottom.
        Modifier.fillMaxSize().fadingEdges(scroll, top = 16.dp, bottom = 0.dp, topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()).verticalScroll(scroll)
            .padding(start = 20.dp, end = 20.dp, bottom = BottomNavHeight + 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HeroTitle("Word vault", Pink, SusMood.WINK)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            InfoPill(ImposterIcons.Vault, "${pairs.size} pairs", Orange)
            InfoPill(ImposterIcons.Grid, "${categories.size}", Primary)
            InfoPill(ImposterIcons.Shield, "Offline", Pink)
        }

        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { c ->
                ChoiceChip(if (c.isCustom) "★ ${c.name}" else c.name, c.id == selected?.id, { selectedId = c.id })
            }
            ChoiceChip("+ New category", false, { editing = Editing.NewCategory() })
        }

        if (selected != null) {
            val inCategory = pairs.filter { it.categoryId == selected.id }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(selected.name, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                        InfoPill(ImposterIcons.Vault, "${inCategory.size}", Orange)
                        InfoPill(ImposterIcons.Star, "${inCategory.count { it.isCustom }} yours", Pink)
                    }
                }
                if (selected.isCustom) {
                    CircleIconButton(ImposterIcons.Edit, "Rename ${selected.name}", { editing = Editing.RenameCategory(selected) }, container = SurfaceRaised)
                    Box(Modifier.size(8.dp))
                    CircleIconButton(ImposterIcons.Trash, "Delete ${selected.name}", { editing = Editing.DeleteCategory(selected) }, container = SurfaceRaised, tint = Danger)
                }
            }
            PrimaryButton("Add word pair", { editing = Editing.Pair(null, selected.id) }, leadingIcon = ImposterIcons.Plus, height = 56.dp)

            if (inCategory.isEmpty()) {
                Text("Empty. Add a word and a clue.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                inCategory.sortedWith(compareBy({ !it.isCustom }, { it.mainWord.lowercase() })).forEachIndexed { i, p ->
                    val shown = p.id in peeked
                    Row(
                        Modifier.enterStagger(i.coerceAtMost(8)).fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Card)
                            .clickable(role = Role.Button, onClickLabel = if (shown) "Hide clue" else "Show clue") {
                                peeked = if (shown) peeked - p.id else peeked + p.id
                            }
                            .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(p.mainWord, style = MaterialTheme.typography.titleSmall)
                            AnimatedContent(
                                targetState = shown,
                                transitionSpec = {
                                    if (reduced) EnterTransition.None togetherWith ExitTransition.None
                                    else (fadeIn(tween(Motion.SHORT, easing = Motion.EaseOut)) +
                                        slideInVertically(tween(Motion.SHORT, easing = Motion.EaseOut)) { it / 2 }) togetherWith fadeOut(tween(Motion.PRESS))
                                },
                                label = "peek",
                            ) { peek ->
                                Text(
                                    if (peek) "Clue: ${p.clueWord}" else "Tap to peek",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (peek) Warning else NavInactive,
                                )
                            }
                        }
                        DifficultyDots(p.difficulty)
                        if (p.isCustom) {
                            CircleIconButton(ImposterIcons.Edit, "Edit ${p.mainWord}", { editing = Editing.Pair(p, p.categoryId) }, container = Card)
                            CircleIconButton(ImposterIcons.Trash, "Delete ${p.mainWord}", { vm.deletePair(p.id) }, container = Card, tint = Danger)
                        }
                    }
                }
            }
        }
    }

    when (val e = editing) {
        is Editing.Pair -> PairDialog(e, categories, vm) { editing = null }
        is Editing.NewCategory -> CategoryDialog(null, vm, onSaved = { editing = null }, onDismiss = { editing = null })
        is Editing.RenameCategory -> CategoryDialog(e.category, vm, onSaved = { editing = null }, onDismiss = { editing = null })
        is Editing.DeleteCategory -> ImposterDialog(
            title = "Delete ${e.category.name}?",
            text = "The category and every word pair in it will be removed from this phone.",
            confirmLabel = "Delete",
            onConfirm = { vm.deleteCategory(e.category.id); selectedId = null; editing = null },
            dismissLabel = "Keep",
            onDismiss = { editing = null },
            destructive = true,
        )
        null -> Unit
    }
}

/** One to three dots instead of the word Easy / Normal / Hard. */
@Composable
private fun DifficultyDots(d: Difficulty) {
    val n = Difficulty.entries.indexOf(d) + 1
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.semantics { contentDescription = d.label() },
    ) {
        repeat(3) { i -> Box(Modifier.size(7.dp).clip(CircleShape).background(if (i < n) Orange else Border)) }
    }
}

private fun Difficulty.label() = when (this) {
    Difficulty.EASY -> "Easy"
    Difficulty.NORMAL -> "Normal"
    Difficulty.HARD -> "Hard"
}

@Composable
private fun Field(value: String, onChange: (String) -> Unit, placeholder: String) {
    PillTextField(
        value = value,
        onValueChange = { onChange(it.take(30)) },
        placeholder = placeholder,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PairDialog(e: Editing.Pair, categories: List<Category>, vm: WordsViewModel, onDone: () -> Unit) {
    var main by remember { mutableStateOf(e.pair?.mainWord ?: "") }
    var clue by remember { mutableStateOf(e.pair?.clueWord ?: "") }
    var categoryId by remember { mutableStateOf(e.categoryId) }
    var difficulty by remember { mutableStateOf(e.pair?.difficulty ?: Difficulty.NORMAL) }
    var error by remember { mutableStateOf<String?>(null) }

    ImposterDialog(
        title = if (e.pair == null) "New word pair" else "Edit word pair",
        mood = null,
        confirmLabel = "Save",
        onConfirm = {
            vm.savePair(e.pair?.id, main, clue, categoryId, difficulty) { err ->
                error = when (err) {
                    null -> null.also { onDone() }
                    WordPairError.MissingWord -> "Fill in both words"
                    WordPairError.SameWords -> "The clue can't be the same as the word"
                    WordPairError.Duplicate -> "That pair is already in this category"
                }
            }
        },
        dismissLabel = "Cancel",
        onDismiss = onDone,
    ) {
        Field(main, { main = it; error = null }, "Main word (civilians)")
        Field(clue, { clue = it; error = null }, "Clue word (imposters)")
        Text("Example: Apple → Orchard", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            categories.forEach { c -> ChoiceChip(c.name, c.id == categoryId, { categoryId = c.id }) }
        }
        SegmentedControl(listOf("Easy", "Normal", "Hard"), Difficulty.entries.indexOf(difficulty), { difficulty = Difficulty.entries[it] })
        error?.let { Text(it, color = Danger, style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun CategoryDialog(category: Category?, vm: WordsViewModel, onSaved: () -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(category?.name ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    ImposterDialog(
        title = if (category == null) "New category" else "Rename category",
        mood = SusMood.WINK,
        confirmLabel = "Save",
        onConfirm = { vm.saveCategory(category?.id, name) { err -> if (err == null) onSaved() else error = err } },
        dismissLabel = "Cancel",
        onDismiss = onDismiss,
    ) {
        Field(name, { name = it; error = null }, "Category name")
        error?.let { Text(it, color = Danger, style = MaterialTheme.typography.bodySmall) }
    }
}
