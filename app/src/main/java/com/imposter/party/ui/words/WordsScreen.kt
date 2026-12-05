package com.imposter.party.ui.words

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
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
import com.imposter.party.ui.components.CategoryStyle
import com.imposter.party.ui.components.ChoiceChip
import com.imposter.party.ui.components.CircleIconButton
import com.imposter.party.ui.components.FittedWord
import com.imposter.party.ui.components.Hero
import com.imposter.party.ui.components.HeroTitle
import com.imposter.party.ui.components.ImposterDialog
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.InfoPill
import com.imposter.party.ui.components.PillTextField
import com.imposter.party.ui.components.SegmentedControl
import com.imposter.party.ui.components.bleed
import com.imposter.party.ui.components.categoryStyle
import com.imposter.party.ui.components.dealIn
import com.imposter.party.ui.components.fadingEdges
import com.imposter.party.ui.components.pressScale
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Danger
import com.imposter.party.ui.theme.Dashed
import com.imposter.party.ui.theme.LocalReducedMotion
import com.imposter.party.ui.theme.Motion
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.Pink
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.Warning
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class WordsViewModel(private val words: WordRepository) : ViewModel() {
    val categories = words.observeCategories().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val pairs = words.observeAllPairs().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun savePair(id: String?, main: String, clue: String, categoryId: String, difficulty: Difficulty, done: (WordPairError?) -> Unit) =
        viewModelScope.launch { done(words.saveCustomPair(id, main, clue, categoryId, difficulty)) }

    fun deletePair(id: String) = viewModelScope.launch { words.deleteCustomPair(id) }

    /** Creates (id = null) or renames a custom category. [done] gets an error message, or null and the category's id. */
    fun saveCategory(id: String?, name: String, done: (error: String?, savedId: String?) -> Unit) = viewModelScope.launch {
        val trimmed = name.trim()
        when {
            trimmed.isEmpty() -> done("Give the category a name", null)
            words.categoryNameTaken(trimmed, id ?: "") -> done("There's already a category called $trimmed", null)
            id == null -> done(null, words.createCategory(trimmed))
            else -> { words.renameCategory(id, trimmed); done(null, id) }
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

private val TileShape = RoundedCornerShape(28.dp)
private val PocketShape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 20.dp, bottomEnd = 20.dp)

/** Folder proportions, as fractions of the folder's height. */
private const val TAB = 0.1f
private const val POCKET_TOP = 0.44f
private const val PAPER_TOP = 0.22f
private const val PAPER_HEIGHT = 0.62f
private const val PAPER_RISE = 0.2f

/**
 * Word Vault (issue #13): a grid of square category tiles, each with its sticker art. Opening one
 * flies its art up into a coloured header and deals the word pairs in as folders; a pair's clue is on
 * a paper tucked inside, which slides up when the folder is tapped. Built-in pairs are read-only.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun WordsScreen(vm: WordsViewModel = viewModel(factory = WordsViewModel.Factory)) {
    val categories by vm.categories.collectAsStateWithLifecycle()
    val pairs by vm.pairs.collectAsStateWithLifecycle()
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    val open = openId?.let { id -> categories.firstOrNull { it.id == id } }
    var editing by remember { mutableStateOf<Editing?>(null) }
    // The grid is dealt in the first time only; coming back from a category it is simply there,
    // scrolled where it was, so the art can fly home to its tile.
    var dealt by rememberSaveable { mutableStateOf(false) }
    val gridScroll = rememberScrollState()
    val reduced = LocalReducedMotion.current

    BackHandler(enabled = open != null) { openId = null }

    SharedTransitionLayout(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = open,
            contentKey = { it?.id },
            transitionSpec = {
                val opening = targetState != null
                if (reduced) {
                    fadeIn(tween(Motion.SHORT)) togetherWith fadeOut(tween(Motion.PRESS))
                } else {
                    (fadeIn(tween(Motion.MEDIUM, delayMillis = 40, easing = Motion.EaseOut)) +
                        scaleIn(tween(Motion.LONG, easing = Motion.EaseOut), initialScale = if (opening) 0.92f else 1.04f)) togetherWith
                        (fadeOut(tween(Motion.SHORT)) + scaleOut(tween(Motion.MEDIUM, easing = Motion.EaseOut), targetScale = if (opening) 1.04f else 0.94f))
                }
            },
            label = "vault",
        ) { category ->
            if (category == null) {
                VaultGrid(
                    categories = categories,
                    pairs = pairs,
                    scroll = gridScroll,
                    animatedScope = this,
                    dealIn = !dealt,
                    onOpen = { openId = it.id },
                    onNewCategory = { editing = Editing.NewCategory() },
                )
                LaunchedEffect(Unit) { dealt = true }
            } else {
                CategoryPage(
                    category = category,
                    pairs = pairs,
                    animatedScope = this,
                    onBack = { openId = null },
                    onAdd = { editing = Editing.Pair(null, category.id) },
                    onEdit = { editing = Editing.Pair(it, it.categoryId) },
                    onRename = { editing = Editing.RenameCategory(category) },
                    onDelete = { editing = Editing.DeleteCategory(category) },
                )
            }
        }
    }

    when (val e = editing) {
        is Editing.Pair -> PairDialog(e, categories, vm) { editing = null }
        is Editing.NewCategory -> CategoryDialog(null, vm, onSaved = { id -> editing = null; openId = id }, onDismiss = { editing = null })
        is Editing.RenameCategory -> CategoryDialog(e.category, vm, onSaved = { editing = null }, onDismiss = { editing = null })
        is Editing.DeleteCategory -> ImposterDialog(
            title = "Delete ${e.category.name}?",
            text = "The category and every word pair in it will be removed from this phone.",
            confirmLabel = "Delete",
            onConfirm = { vm.deleteCategory(e.category.id); openId = null; editing = null },
            dismissLabel = "Keep",
            onDismiss = { editing = null },
            destructive = true,
        )
        null -> Unit
    }
}

// ---- The grid of categories ----

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SharedTransitionScope.VaultGrid(
    categories: List<Category>,
    pairs: List<WordPair>,
    scroll: ScrollState,
    animatedScope: AnimatedVisibilityScope,
    dealIn: Boolean,
    onOpen: (Category) -> Unit,
    onNewCategory: () -> Unit,
) {
    val animateIn = remember { dealIn }
    val counts = remember(pairs) { pairs.groupingBy { it.categoryId }.eachCount() }
    val bob = rememberBob()
    Column(
        // Scrolled content fades out under the status bar; the nav bar has its own fade at the bottom.
        Modifier.fillMaxSize()
            .fadingEdges(scroll, top = 16.dp, bottom = 0.dp, topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
            .verticalScroll(scroll)
            .padding(start = 20.dp, end = 20.dp, bottom = BottomNavHeight + 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        HeroTitle("Word vault", Pink, SusMood.WINK)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            InfoPill(ImposterIcons.Vault, "${pairs.size} pairs", Orange)
            InfoPill(ImposterIcons.Grid, "${categories.size}", Primary)
        }
        val tiles: List<Category?> = categories + null
        tiles.chunked(2).forEachIndexed { row, chunk ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                chunk.forEachIndexed { col, c ->
                    val i = row * 2 + col
                    key(c?.id ?: "new") {
                        val m = Modifier.weight(1f).dealIn(i, animateIn)
                        if (c == null) NewCategoryTile(onNewCategory, m)
                        else CategoryTile(c, counts[c.id] ?: 0, i, bob, animatedScope, { onOpen(c) }, m)
                    }
                }
                if (chunk.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** A slow 0→1 loop for idle bobbing, read only in graphicsLayer. Null with Reduce motion. */
@Composable
private fun rememberBob(): State<Float>? {
    if (LocalReducedMotion.current) return null
    return rememberInfiniteTransition(label = "bob").animateFloat(0f, 1f, infiniteRepeatable(tween(3400, easing = LinearEasing)), label = "bobPhase")
}

/** Gentle float and sway for sticker art; [offset] keeps neighbours out of step. */
private fun Modifier.bobbing(bob: State<Float>?, offset: Float, amount: Float = 1f): Modifier = graphicsLayer {
    val phase = ((bob?.value ?: 0f) + offset) * 2f * PI.toFloat()
    translationY = sin(phase) * 2.5.dp.toPx() * amount
    rotationZ = sin(phase + 1.3f) * 3.5f * amount
}

/**
 * Square tile in the category's colour: its art floating on a soft halo, the name in the
 * category's ink, the pair count as a badge, and a pressable bottom edge like the buttons.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SharedTransitionScope.CategoryTile(
    category: Category,
    count: Int,
    index: Int,
    bob: State<Float>?,
    animatedScope: AnimatedVisibilityScope,
    onOpen: () -> Unit,
    modifier: Modifier,
) {
    val style = remember(category.id) { categoryStyle(category) }
    val feedback = LocalFeedback.current
    val reduced = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 1f else 0f, Motion.press(), label = "tilePress")
    Box(
        modifier
            .aspectRatio(1f)
            .graphicsLayer {
                if (!reduced) {
                    val s = 1f - 0.04f * press
                    scaleX = s; scaleY = s
                }
            }
            .clip(TileShape)
            .background(style.fill)
            .drawBehind { tileDecor(index) }
            .drawWithContent {
                drawContent()
                val h = (6f - 3f * press).dp.toPx()
                drawRect(style.edge, Offset(0f, size.height - h), Size(size.width, h))
            }
            .clearAndSetSemantics {
                contentDescription = "${category.name}, $count ${if (count == 1) "pair" else "pairs"}"
                role = Role.Button
            }
            .clickable(interaction, ripple(color = style.ink), role = Role.Button) { feedback.select(); onOpen() }
            .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 14.dp),
    ) {
        Image(
            style.art,
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp)
                .sharedElement(rememberSharedContentState("vault-art-${category.id}"), animatedScope)
                .fillMaxWidth(0.56f)
                .aspectRatio(1f)
                .bobbing(bob, index * 0.137f),
        )
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
            FittedWord(category.name, MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp), minSize = 12.sp, color = style.ink)
        }
        Text(
            "$count",
            style = MaterialTheme.typography.labelLarge,
            color = style.ink,
            modifier = Modifier.align(Alignment.TopEnd).clip(CircleShape).background(Color.White).padding(horizontal = 9.dp, vertical = 2.dp),
        )
        if (category.isCustom) {
            Box(
                Modifier.align(Alignment.TopStart).size(28.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center,
            ) { Icon(ImposterIcons.Star, contentDescription = null, tint = Pink, modifier = Modifier.size(16.dp)) }
        }
    }
}

/** Highlight, a halo behind the art and a couple of confetti bits that move around per tile. */
private fun DrawScope.tileDecor(index: Int) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(0f to Color.White.copy(alpha = 0.22f), 0.6f to Color.Transparent))
    drawCircle(Color.White.copy(alpha = 0.24f), radius = w * 0.33f, center = Offset(w * 0.5f, h * 0.4f))
    val white = Color.White.copy(alpha = 0.6f)
    val (ring, dot) = when (index % 3) {
        0 -> Offset(w * 0.14f, h * 0.18f) to Offset(w * 0.87f, h * 0.56f)
        1 -> Offset(w * 0.12f, h * 0.56f) to Offset(w * 0.88f, h * 0.4f)
        else -> Offset(w * 0.86f, h * 0.58f) to Offset(w * 0.13f, h * 0.3f)
    }
    drawCircle(white, 4.5.dp.toPx(), ring, style = Stroke(2.dp.toPx()))
    drawCircle(white, 3.dp.toPx(), dot)
}

@Composable
private fun NewCategoryTile(onClick: () -> Unit, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val feedback = LocalFeedback.current
    Column(
        modifier
            .aspectRatio(1f)
            .pressScale(interaction, 0.95f)
            .clip(TileShape)
            .background(Card)
            .dashedOutline(Dashed, 28.dp)
            .clickable(interaction, ripple(), role = Role.Button) { feedback.tap(); onClick() }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
    ) {
        Box(Modifier.size(56.dp).clip(CircleShape).background(Primary), contentAlignment = Alignment.Center) {
            Icon(ImposterIcons.Plus, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
        }
        Text("New category", style = MaterialTheme.typography.titleSmall, color = TextMuted, textAlign = TextAlign.Center)
    }
}

private fun Modifier.dashedOutline(color: Color, radius: Dp): Modifier = drawBehind {
    val stroke = 2.5.dp.toPx()
    drawRoundRect(
        color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(radius.toPx() - stroke / 2),
        style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 7.dp.toPx())), cap = StrokeCap.Round),
    )
}

// ---- One category ----

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SharedTransitionScope.CategoryPage(
    category: Category,
    pairs: List<WordPair>,
    animatedScope: AnimatedVisibilityScope,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (WordPair) -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    val style = remember(category.id) { categoryStyle(category) }
    val inCategory = remember(pairs, category.id) {
        pairs.filter { it.categoryId == category.id }.sortedWith(compareBy({ !it.isCustom }, { it.mainWord.lowercase() }))
    }
    var peeked by remember { mutableStateOf(setOf<String>()) }
    val scroll = rememberScrollState()
    Column(
        Modifier.fillMaxSize()
            .fadingEdges(scroll, top = 16.dp, bottom = 0.dp, topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
            .verticalScroll(scroll)
            .padding(start = 20.dp, end = 20.dp, bottom = BottomNavHeight + 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CategoryHero(category, style, inCategory.size, inCategory.count { it.isCustom }, animatedScope, onBack, onRename, onDelete)
        val folders: List<WordPair?> = listOf(null) + inCategory
        folders.chunked(2).forEachIndexed { row, chunk ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                chunk.forEachIndexed { col, p ->
                    val i = row * 2 + col
                    key(p?.id ?: "add") {
                        val m = Modifier.weight(1f).dealIn(i)
                        if (p == null) {
                            AddPairFolder(style, onAdd, m)
                        } else {
                            WordFolder(
                                pair = p,
                                style = style,
                                shown = p.id in peeked,
                                onToggle = { peeked = if (p.id in peeked) peeked - p.id else peeked + p.id },
                                onEdit = if (p.isCustom) ({ onEdit(p) }) else null,
                                modifier = m,
                            )
                        }
                    }
                }
                if (chunk.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        if (inCategory.isEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Sus(mood = SusMood.WINK, size = 64.dp)
                Text("Empty folder! Add a word and its clue.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
        }
    }
}

/** The category's own hero: its colour with sunburst and clouds, the art landing from its tile. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SharedTransitionScope.CategoryHero(
    category: Category,
    style: CategoryStyle,
    count: Int,
    mine: Int,
    animatedScope: AnimatedVisibilityScope,
    onBack: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    val bob = rememberBob()
    Hero(style.fill, Modifier.bleed(20.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CircleIconButton(ImposterIcons.Back, "Back to the vault", onBack, container = Color.White)
            Spacer(Modifier.weight(1f))
            if (category.isCustom) {
                CircleIconButton(ImposterIcons.Edit, "Rename ${category.name}", onRename, container = Color.White)
                CircleIconButton(ImposterIcons.Trash, "Delete ${category.name}", onDelete, container = Color.White, tint = Danger)
            }
        }
        Image(
            style.art,
            contentDescription = null,
            modifier = Modifier
                .sharedElement(rememberSharedContentState("vault-art-${category.id}"), animatedScope)
                .size(124.dp)
                .bobbing(bob, 0f, amount = 1.4f),
        )
        Text(category.name, style = MaterialTheme.typography.headlineMedium, color = style.ink, textAlign = TextAlign.Center)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeroChip(ImposterIcons.Vault, if (count == 1) "1 pair" else "$count pairs", style.ink)
            if (mine > 0) HeroChip(ImposterIcons.Star, "$mine yours", style.ink)
        }
    }
}

@Composable
private fun HeroChip(icon: ImageVector, text: String, ink: Color) {
    Row(
        Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.6f)).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, color = ink)
    }
}

// ---- Folders ----

/**
 * One word pair as a folder: the main word on the front pocket, the clue on a paper tucked inside
 * with its text blacked out. Tapping pulls the paper up and the clue fades in as the marker bars
 * fade away; tapping again tucks it back. The clue is hidden from TalkBack until it's shown.
 */
@Composable
private fun WordFolder(
    pair: WordPair,
    style: CategoryStyle,
    shown: Boolean,
    onToggle: () -> Unit,
    onEdit: (() -> Unit)?,
    modifier: Modifier,
) {
    val reduced = LocalReducedMotion.current
    val feedback = LocalFeedback.current
    val lift by animateFloatAsState(
        if (shown) 1f else 0f,
        when {
            reduced -> snap()
            shown -> spring(dampingRatio = 0.5f, stiffness = 420f)
            else -> spring(dampingRatio = 0.85f, stiffness = 700f)
        },
        label = "paper",
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 1f else 0f, Motion.press(), label = "folderPress")
    Box(
        modifier
            .aspectRatio(1.08f)
            .graphicsLayer {
                if (!reduced) {
                    val s = 1f - 0.035f * press
                    scaleX = s; scaleY = s
                }
            }
            .semantics { stateDescription = if (shown) "Clue showing" else "Clue hidden" }
            .clickable(interaction, indication = null, role = Role.Button, onClickLabel = if (shown) "Hide clue" else "Show clue") {
                feedback.select()
                onToggle()
            },
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawPath(folderPath(tabH = size.height * TAB, tabW = size.width * 0.42f, r = 20.dp.toPx()), style.edge)
        }
        // The paper, tucked inside. The clue is only composed once the folder is opened; until then
        // the paper shows marker bars, which fade as it rises.
        Box(
            Modifier
                .matchParentSize()
                .paperBounds()
                .graphicsLayer { translationY = -lift * size.height * (PAPER_RISE / PAPER_HEIGHT) }
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .drawBehind { ruledPaper() }
                .padding(start = 12.dp, end = 10.dp, top = 9.dp),
        ) {
            Column(
                Modifier.fillMaxWidth().graphicsLayer { alpha = (1f - lift * 2f).coerceIn(0f, 1f) },
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(Modifier.fillMaxWidth(0.78f).height(11.dp).clip(CircleShape).background(TextPrimary.copy(alpha = 0.85f)))
                Box(Modifier.fillMaxWidth(0.5f).height(11.dp).clip(CircleShape).background(TextPrimary.copy(alpha = 0.85f)))
            }
            if (shown) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = ((lift - 0.25f) / 0.6f).coerceIn(0f, 1f) }
                        .clearAndSetSemantics { contentDescription = "Clue: ${pair.clueWord}" },
                ) {
                    Box(Modifier.padding(end = 18.dp)) {
                        FittedWord(pair.clueWord, MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp), minSize = 11.sp, color = Warning, centered = false)
                    }
                    Icon(ImposterIcons.Mask, contentDescription = null, tint = Warning.copy(alpha = 0.7f), modifier = Modifier.align(Alignment.TopEnd).size(16.dp))
                }
            }
        }
        // The front pocket.
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(1f - POCKET_TOP)
                .clip(PocketShape)
                .background(Brush.verticalGradient(listOf(lerp(style.fill, Color.White, 0.16f), style.fill)))
                .drawWithContent {
                    drawContent()
                    pocketTrim(style.edge, press)
                }
                .padding(start = 12.dp, end = 8.dp, top = 16.dp, bottom = 12.dp),
        ) {
            DifficultyStars(pair.difficulty, Modifier.align(Alignment.TopStart))
            Row(Modifier.align(Alignment.BottomStart).fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Box(Modifier.weight(1f)) {
                    FittedWord(pair.mainWord, MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp), minSize = 12.sp, color = style.ink, centered = false)
                }
                if (onEdit != null) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.9f))
                            .clickable(role = Role.Button) { feedback.tap(); onEdit() }
                            .semantics { contentDescription = "Edit ${pair.mainWord}" },
                        contentAlignment = Alignment.Center,
                    ) { Icon(ImposterIcons.Edit, contentDescription = null, tint = style.ink, modifier = Modifier.size(18.dp)) }
                }
            }
        }
        // The category's sticker slapped across the pocket's lip, tilted a little differently per folder.
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(1f - POCKET_TOP)) {
            Image(
                style.art,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-10).dp, y = (-15).dp)
                    .size(34.dp)
                    .graphicsLayer { rotationZ = if (pair.id.hashCode() % 2 == 0) 12f else -10f },
            )
        }
    }
}

/** Places the paper inside its folder: 8% in from each side, from [PAPER_TOP] down, [PAPER_HEIGHT] tall. */
private fun Modifier.paperBounds(): Modifier = layout { measurable, constraints ->
    val w = constraints.maxWidth
    val h = constraints.maxHeight
    val inset = (w * 0.08f).roundToInt()
    val placeable = measurable.measure(Constraints.fixed(w - 2 * inset, (h * PAPER_HEIGHT).roundToInt()))
    layout(w, h) { placeable.place(inset, (h * PAPER_TOP).roundToInt()) }
}

/** The folder's back: a rounded panel with a tab on the top left that curves down into it. */
private fun DrawScope.folderPath(tabH: Float, tabW: Float, r: Float): Path = Path().apply {
    val w = size.width
    val h = size.height
    val tr = r * 0.6f
    val slope = tabH * 1.2f
    moveTo(0f, h - r)
    lineTo(0f, tr)
    quadraticTo(0f, 0f, tr, 0f)
    lineTo(tabW - slope * 0.4f, 0f)
    cubicTo(tabW + slope * 0.2f, 0f, tabW + slope * 0.4f, tabH, tabW + slope, tabH)
    lineTo(w - r, tabH)
    quadraticTo(w, tabH, w, tabH + r)
    lineTo(w, h - r)
    quadraticTo(w, h, w - r, h)
    lineTo(r, h)
    quadraticTo(0f, h, 0f, h - r)
    close()
}

private val PaperLine = Color(0xFFDCE6FA)
private val PaperMargin = Color(0xFFFFC2D6)

private fun DrawScope.ruledPaper() {
    val step = 10.dp.toPx()
    var y = 22.dp.toPx()
    while (y < size.height) {
        drawLine(PaperLine, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        y += step
    }
    drawLine(PaperMargin, Offset(6.dp.toPx(), 0f), Offset(6.dp.toPx(), size.height), 1.dp.toPx())
}

/** Glossy lip, a stitched seam and the pressable bottom edge on the front pocket. */
private fun DrawScope.pocketTrim(edge: Color, press: Float) {
    drawLine(Color.White.copy(alpha = 0.35f), Offset(14.dp.toPx(), 1.5.dp.toPx()), Offset(size.width - 14.dp.toPx(), 1.5.dp.toPx()), 2.5.dp.toPx(), cap = StrokeCap.Round)
    drawLine(
        Color.White.copy(alpha = 0.6f),
        Offset(12.dp.toPx(), 8.dp.toPx()),
        Offset(size.width - 12.dp.toPx(), 8.dp.toPx()),
        2.dp.toPx(),
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
    )
    val h = (5f - 2.5f * press).dp.toPx()
    drawRect(edge, Offset(0f, size.height - h), Size(size.width, h))
}

/** One to three stars instead of the words Easy / Normal / Hard. */
@Composable
private fun DifficultyStars(d: Difficulty, modifier: Modifier = Modifier) {
    val n = Difficulty.entries.indexOf(d) + 1
    Canvas(modifier.size(width = 48.dp, height = 14.dp).semantics { contentDescription = d.label() }) {
        val r = size.height / 2
        val gap = 3.dp.toPx()
        repeat(3) { i ->
            val c = Offset(r + i * (2 * r + gap), size.height / 2)
            drawPath(starPath(c, r, r * 0.5f), if (i < n) Color.White else Color.White.copy(alpha = 0.38f))
        }
    }
}

private fun starPath(c: Offset, outer: Float, inner: Float) = Path().apply {
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outer else inner
        val a = i * PI.toFloat() / 5f - PI.toFloat() / 2f
        val x = c.x + r * cos(a)
        val y = c.y + r * sin(a)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** The first folder: an empty dashed one in the category's pastel. */
@Composable
private fun AddPairFolder(style: CategoryStyle, onClick: () -> Unit, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val feedback = LocalFeedback.current
    Box(
        modifier
            .aspectRatio(1.08f)
            .pressScale(interaction, 0.95f)
            .clearAndSetSemantics { contentDescription = "Add word pair"; role = Role.Button }
            .clickable(interaction, indication = null, role = Role.Button) { feedback.tap(); onClick() },
    ) {
        Canvas(Modifier.matchParentSize()) {
            val stroke = 2.5.dp.toPx()
            val path = folderPath(tabH = size.height * TAB, tabW = size.width * 0.42f, r = 20.dp.toPx())
            drawPath(path, style.soft)
            drawPath(
                path,
                style.edge,
                style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9.dp.toPx(), 6.dp.toPx())), cap = StrokeCap.Round),
            )
        }
        Column(
            Modifier.align(Alignment.Center).padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier.size(52.dp).clip(CircleShape).background(style.fill).drawWithContent {
                    drawContent()
                    val h = 4.dp.toPx()
                    drawRect(style.edge, Offset(0f, size.height - h), Size(size.width, h))
                },
                contentAlignment = Alignment.Center,
            ) { Icon(ImposterIcons.Plus, contentDescription = null, tint = style.ink, modifier = Modifier.size(26.dp)) }
            Text("Add pair", style = MaterialTheme.typography.titleSmall, color = style.ink)
        }
    }
}

private fun Difficulty.label() = when (this) {
    Difficulty.EASY -> "Easy"
    Difficulty.NORMAL -> "Normal"
    Difficulty.HARD -> "Hard"
}

// ---- Dialogs ----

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
    val feedback = LocalFeedback.current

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
            categories.forEach { c -> ChoiceChip(c.name, c.id == categoryId, { categoryId = c.id }, art = categoryStyle(c).art) }
        }
        SegmentedControl(listOf("Easy", "Normal", "Hard"), Difficulty.entries.indexOf(difficulty), { difficulty = Difficulty.entries[it] })
        error?.let { Text(it, color = Danger, style = MaterialTheme.typography.bodySmall) }
        e.pair?.let { pair ->
            Row(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { feedback.tap(); vm.deletePair(pair.id); onDone() }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(ImposterIcons.Trash, contentDescription = null, tint = Danger, modifier = Modifier.size(18.dp))
                Text("Delete this pair", style = MaterialTheme.typography.labelLarge, color = Danger)
            }
        }
    }
}

@Composable
private fun CategoryDialog(category: Category?, vm: WordsViewModel, onSaved: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(category?.name ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    ImposterDialog(
        title = if (category == null) "New category" else "Rename category",
        mood = SusMood.WINK,
        confirmLabel = "Save",
        onConfirm = { vm.saveCategory(category?.id, name) { err, id -> if (err == null && id != null) onSaved(id) else error = err } },
        dismissLabel = "Cancel",
        onDismiss = onDismiss,
    ) {
        Field(name, { name = it; error = null }, "Category name")
        error?.let { Text(it, color = Danger, style = MaterialTheme.typography.bodySmall) }
    }
}
