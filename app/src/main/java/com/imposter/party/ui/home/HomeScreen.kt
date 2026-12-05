package com.imposter.party.ui.home

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import com.imposter.party.ui.components.fadingEdges
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ripple
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import com.imposter.party.domain.game.SetupValidator
import com.imposter.party.ui.components.CapHint
import com.imposter.party.ui.components.CircleIconButton
import com.imposter.party.ui.components.CrewTokens
import com.imposter.party.ui.components.RollingNumber
import com.imposter.party.ui.components.imposterCapHint
import com.imposter.party.ui.components.nudge
import com.imposter.party.ui.theme.LocalReducedMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.imposter.party.ui.components.pressScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.domain.game.GameSession
import com.imposter.party.domain.models.Difficulty
import com.imposter.party.ui.components.BottomNavHeight
import com.imposter.party.ui.components.Hero
import com.imposter.party.ui.components.StatTile
import com.imposter.party.ui.components.InfoPill
import com.imposter.party.ui.components.SectionHeader
import com.imposter.party.ui.components.enterStagger
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.imposter.party.ui.components.ImposterIcons
import com.imposter.party.ui.components.PlayerAvatar
import com.imposter.party.ui.components.PrimaryButton
import com.imposter.party.ui.components.SecondaryButton
import com.imposter.party.ui.mascot.Sus
import com.imposter.party.ui.mascot.SusMood
import com.imposter.party.ui.theme.Accent
import com.imposter.party.ui.theme.Border
import com.imposter.party.ui.theme.Card
import com.imposter.party.ui.theme.Dashed
import com.imposter.party.ui.theme.MascotBody
import com.imposter.party.ui.theme.NavInactive
import com.imposter.party.ui.theme.Orange
import com.imposter.party.ui.theme.Panel
import com.imposter.party.ui.theme.Pink
import com.imposter.party.ui.theme.Primary
import com.imposter.party.ui.theme.Success
import com.imposter.party.ui.theme.TextMuted
import com.imposter.party.ui.theme.TextPrimary
import com.imposter.party.ui.theme.TextSecondary
import com.imposter.party.ui.theme.Track
import com.imposter.party.ui.theme.Warning

/**
 * Home. An illustrated hero (sunburst, clouds, big Sus, the imposter count and two stat tiles) over
 * a short list of cards. Layout reference: docs/design/mockups/Main.dc.html; style: design-system.md.
 * The bottom nav is drawn by the NavHost.
 */
@Composable
fun HomeScreen(
    savedGame: GameSession?,
    onResume: () -> Unit,
    onDiscard: () -> Unit,
    onStartGame: (players: List<String>, imposters: Int) -> Unit,
    onEditSetup: () -> Unit,
    onOpenVault: () -> Unit,
    onScores: () -> Unit,
    vm: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val d = state.defaults

    val scroll = rememberScrollState()
    // Scrolled content fades out under the status bar; the nav bar has its own fade at the bottom.
    Column(Modifier.fillMaxSize().fadingEdges(scroll, top = 16.dp, bottom = 0.dp, topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()).verticalScroll(scroll).padding(bottom = BottomNavHeight + 24.dp)) {
        Hero(Pink) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("GETS", style = MaterialTheme.typography.displaySmall, color = TextPrimary, modifier = Modifier.weight(1f))
                Row(
                    Modifier.clip(CircleShape).background(Color.White).clickable(role = Role.Button, onClick = onScores)
                        .semantics { contentDescription = "${state.gamesPlayed} games played. Open scores" }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(ImposterIcons.Trophy, contentDescription = null, tint = Warning, modifier = Modifier.size(22.dp))
                    Text("${state.gamesPlayed}", style = MaterialTheme.typography.titleLarge, color = Warning)
                }
            }
            // Sus on a little stage.
            Box(Modifier.size(width = 220.dp, height = 150.dp), contentAlignment = Alignment.BottomCenter) {
                Canvas(Modifier.fillMaxSize()) {
                    drawOval(Color.White.copy(alpha = 0.55f), topLeft = Offset(size.width * 0.08f, size.height * 0.72f), size = Size(size.width * 0.84f, size.height * 0.26f))
                    drawOval(Orange, topLeft = Offset(size.width * 0.2f, size.height * 0.76f), size = Size(size.width * 0.6f, size.height * 0.16f))
                }
                Sus(mood = SusMood.SUS, size = 136.dp, modifier = Modifier.padding(bottom = 10.dp))
            }
            ImposterPicker(state.imposters, state.players.size, state.maxImposters, vm::changeImposters)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    ImposterIcons.Gauge,
                    when (d.difficulty) { Difficulty.EASY -> "Easy"; Difficulty.NORMAL -> "Normal"; Difficulty.HARD -> "Hard" },
                    "Level",
                    Modifier.weight(1f),
                )
                StatTile(ImposterIcons.Timer, d.timerSeconds?.let { "${it}s" } ?: "Off", "Timer", Modifier.weight(1f))
            }
        }

        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // A game cut short comes first, and owns the only primary button on the screen.
            savedGame?.let { ResumeCard(it, onResume, onDiscard, Modifier.enterStagger(0)) }
            Row(Modifier.enterStagger(if (savedGame != null) 1 else 0), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val start = { if (state.canQuickStart) onStartGame(state.players, state.imposters) else onEditSetup() }
                if (savedGame == null) {
                    PrimaryButton("Start game", onClick = start, modifier = Modifier.weight(1.2f), height = 60.dp, leadingIcon = ImposterIcons.PlayFilled)
                } else {
                    SecondaryButton("Start game", onClick = start, modifier = Modifier.weight(1.2f), leadingIcon = ImposterIcons.PlayFilled)
                }
                SecondaryButton("Edit setup", onEditSetup, modifier = Modifier.weight(1f))
            }
            PlayerRail(state.players, onEditSetup, Modifier.enterStagger(1))
            Box(Modifier.enterStagger(2)) { VaultCard(state.pairCount, state.categories.size, onOpenVault) }
            state.leader?.let { leader ->
                Row(
                    Modifier.enterStagger(3).fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Card)
                        .clickable(role = Role.Button, onClick = onScores).padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Sus(mood = SusMood.HAPPY, size = 60.dp)
                    Column(Modifier.weight(1f)) {
                        Text("${leader.displayName} leads", style = MaterialTheme.typography.titleLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                            InfoPill(ImposterIcons.Star, "${leader.totalPoints} pts", Orange)
                            InfoPill(ImposterIcons.Mask, "${leader.imposterWins}", Primary)
                        }
                    }
                    Icon(ImposterIcons.Chevron, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

/**
 * The hero's imposter count as a stepper: − and + around the big number, the crew below as tokens
 * with the imposters in red. At the cap, + gives a nudge and says how many players the next
 * imposter needs, instead of sitting there disabled.
 */
@Composable
private fun ImposterPicker(imposters: Int, players: Int, max: Int, onChange: (Int) -> Unit) {
    val shake = remember { Animatable(0f) }
    var hint by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val reduced = LocalReducedMotion.current
    val capped = imposters >= max
    LaunchedEffect(hint) {
        if (hint) {
            delay(2600)
            hint = false
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            CircleIconButton(ImposterIcons.Minus, "Fewer imposters", { onChange(-1) }, container = Color.White, size = 52.dp, enabled = imposters > 1)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RollingNumber(imposters, MaterialTheme.typography.displayLarge.copy(fontSize = 72.sp, lineHeight = 72.sp))
                Text(
                    if (imposters == 1) "imposter" else "imposters",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 10.dp),
                )
            }
            CircleIconButton(
                ImposterIcons.Plus,
                if (capped) "More imposters. ${imposterCapHint(imposters)}" else "More imposters",
                {
                    if (!capped) {
                        onChange(+1)
                    } else {
                        hint = true
                        if (!reduced) scope.launch { nudge(shake) }
                    }
                },
                modifier = Modifier.graphicsLayer { translationX = shake.value.dp.toPx() },
                container = Color.White,
                tint = if (capped) TextMuted else TextPrimary,
                size = 52.dp,
            )
        }
        CrewTokens(players.coerceAtLeast(SetupValidator.MIN_PLAYERS), imposters, onHero = true)
        CapHint(hint && capped, imposters)
    }
}

/** The remembered crew on the inset track, with a dashed add button that opens setup. */
@Composable
private fun PlayerRail(players: List<String>, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(CircleShape).background(Track).horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (players.isEmpty()) {
            Text("Add your crew", style = MaterialTheme.typography.labelLarge, color = TextMuted, modifier = Modifier.padding(start = 10.dp))
        }
        players.forEachIndexed { i, name ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(52.dp)) {
                PlayerAvatar(name, i, size = 46.dp)
                Text(name, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(52.dp)) {
            Box(
                Modifier.size(46.dp).clip(CircleShape).border(2.dp, Dashed, CircleShape)
                    .clickable(role = Role.Button, onClickLabel = "Add player", onClick = onAdd),
                contentAlignment = Alignment.Center,
            ) {
                Icon(ImposterIcons.Plus, contentDescription = "Add player", tint = TextMuted, modifier = Modifier.size(20.dp))
            }
            Text("Add", style = MaterialTheme.typography.labelSmall, color = NavInactive)
        }
    }
}

@Composable
private fun VaultCard(pairs: Int, categories: Int, onOpen: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(28.dp)).background(Card)) {
        Box(Modifier.width(140.dp).fillMaxSize().background(Panel), contentAlignment = Alignment.Center) {
            MiniCard("Apple", Pink, Color(0xFF3B0A24), -14f, Modifier.offset(x = (-22).dp, y = (-4).dp))
            MiniCard("Orchard", Orange, Color(0xFF3A1A00), 12f, Modifier.offset(x = 22.dp, y = (-8).dp))
            MiniCard("?", MascotBody, Color.White, -3f, Modifier.offset(y = 10.dp).border(4.dp, Panel, RoundedCornerShape(12.dp)), big = true)
        }
        Column(Modifier.padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.Center) {
            Text("Word vault", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                InfoPill(ImposterIcons.Vault, "$pairs", Orange)
                InfoPill(ImposterIcons.Grid, "$categories", Primary)
            }
            Spacer(Modifier.height(8.dp))
            val interaction = remember { MutableInteractionSource() }
            Box(
                Modifier.pressScale(interaction, 0.95f).clip(CircleShape).background(Primary)
                    .clickable(interaction, ripple(), role = Role.Button, onClick = onOpen).padding(horizontal = 20.dp, vertical = 10.dp),
            ) { Text("Open vault", style = MaterialTheme.typography.titleSmall, color = Color.White) }
        }
    }
}

@Composable
private fun MiniCard(text: String, fill: Color, ink: Color, angle: Float, modifier: Modifier = Modifier, big: Boolean = false) {
    Box(
        modifier.rotate(angle).size(width = 62.dp, height = 84.dp).clip(RoundedCornerShape(12.dp)).background(fill),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = if (big) MaterialTheme.typography.displaySmall else MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = ink)
    }
}

/** A game interrupted by an accidental close (issue #4). */
@Composable
private fun ResumeCard(saved: GameSession, onResume: () -> Unit, onDiscard: () -> Unit, modifier: Modifier = Modifier) {
    val where = when (val p = saved.phase) {
        is GamePhase.CardDistribution -> "Card ${p.currentIndex + 1}/${saved.players.size}"
        is GamePhase.Discussion -> "Round ${p.round}"
        is GamePhase.Voting -> "Round ${p.round} vote"
        is GamePhase.VoteReveal -> "Round ${p.round.number}"
        is GamePhase.FinalGuess -> "Final guess"
        is GamePhase.Finished -> "Finished"
    }
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Card).border(2.dp, Accent, RoundedCornerShape(28.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Sus(mood = SusMood.SHOCK, size = 52.dp)
            Column {
                Text("Game in progress", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                    InfoPill(ImposterIcons.Users, "${saved.players.size}", Pink)
                    InfoPill(ImposterIcons.Flag, where, Primary)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton("Resume", onResume, modifier = Modifier.weight(1.2f), height = 56.dp)
            SecondaryButton("Discard", onDiscard, modifier = Modifier.weight(1f), height = 56.dp)
        }
    }
}
