package com.imposter.party.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.imposter.party.data.settings.AppSettings
import com.imposter.party.ui.cards.CardsScreen
import com.imposter.party.ui.components.BottomNav
import com.imposter.party.ui.components.NavTab
import com.imposter.party.ui.discussion.DiscussionScreen
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.unit.dp
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.feedback.Sfx
import com.imposter.party.ui.feedback.rememberFeedback
import com.imposter.party.ui.finalguess.FinalGuessScreen
import com.imposter.party.ui.game.GameViewModel
import com.imposter.party.ui.home.HomeScreen
import com.imposter.party.ui.memes.MemeDialog
import com.imposter.party.ui.results.ResultsScreen
import com.imposter.party.ui.scoreboard.ScoreboardScreen
import com.imposter.party.ui.settings.SettingsScreen
import com.imposter.party.ui.setup.SetupScreen
import com.imposter.party.ui.voting.VotingScreen
import com.imposter.party.ui.words.WordsScreen

private val TabRoutes = mapOf(
    Routes.HOME to NavTab.HOME,
    Routes.WORDS to NavTab.WORDS,
    Routes.SCOREBOARD to NavTab.SCORES,
    Routes.SETTINGS to NavTab.SETTINGS,
)

@Composable
fun ImposterNavHost(settings: AppSettings, navController: NavHostController = rememberNavController()) {
    val game: GameViewModel = viewModel(factory = GameViewModel.Factory)
    val session by game.session.collectAsStateWithLifecycle()
    val savedGame by game.savedGame.collectAsStateWithLifecycle()
    val reaction by game.reaction.collectAsStateWithLifecycle()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    var confirmQuit by remember { mutableStateOf(false) }
    val feedback = rememberFeedback(settings.soundEnabled, settings.hapticsEnabled)

    // Play screens follow the game phase; the back stack keeps only Home beneath them.
    val playRoute = session?.phase?.let(Routes::forPhase)
    LaunchedEffect(playRoute) {
        if (playRoute != null && navController.currentDestination?.route != playRoute) {
            navController.navigate(playRoute) {
                popUpTo(Routes.HOME)
                launchSingleTop = true
            }
        }
    }

    if (confirmQuit) {
        AlertDialog(
            onDismissRequest = { confirmQuit = false },
            title = { Text("Leave this game?") },
            text = { Text("The round in progress will be lost.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmQuit = false
                    game.abandonGame()
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }) { Text("Leave game") }
            },
            dismissButton = { TextButton(onClick = { confirmQuit = false }) { Text("Keep playing") } },
        )
    }

    fun goHome() {
        navController.popBackStack(Routes.HOME, inclusive = false)
    }

    fun openTab(tab: NavTab) {
        val target = TabRoutes.entries.first { it.value == tab }.key
        if (target == Routes.HOME) goHome() else navController.navigate(target) {
            popUpTo(Routes.HOME)
            launchSingleTop = true
        }
    }

    fun deal(players: List<String>, gameSettings: com.imposter.party.domain.models.GameSettings) {
        game.startGame(players, gameSettings) { started -> if (started) feedback.play(Sfx.START) else navController.navigate(Routes.SETUP) }
    }

    // Slide + fade forward, reversed on back; none at all with Reduce motion on.
    val still = settings.reducedMotion
    val enter: EnterTransition = if (still) EnterTransition.None else fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 8 }
    val exit: ExitTransition = if (still) ExitTransition.None else fadeOut(tween(140)) + slideOutHorizontally(tween(260)) { -it / 12 }
    val popEnter: EnterTransition = if (still) EnterTransition.None else fadeIn(tween(220)) + slideInHorizontally(tween(260)) { -it / 8 }
    val popExit: ExitTransition = if (still) ExitTransition.None else fadeOut(tween(140)) + slideOutHorizontally(tween(260)) { it / 12 }

    val tabIn: EnterTransition = if (still) EnterTransition.None else fadeIn(tween(180))
    val tabOut: ExitTransition = if (still) ExitTransition.None else fadeOut(tween(120))

    CompositionLocalProvider(LocalFeedback provides feedback) {
        reaction?.let { MemeDialog(it, onDismiss = game::dismissReaction) }
        // Phones use the full width. Tablets and unfolded foldables get a centred phone-width column.
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                // Tab to tab: a plain cross-fade under the fixed nav bar. Everything else slides.
                enterTransition = { if (isTabSwitch()) tabIn else enter },
                exitTransition = { if (isTabSwitch()) tabOut else exit },
                popEnterTransition = { if (isTabSwitch()) tabIn else popEnter },
                popExitTransition = { if (isTabSwitch()) tabOut else popExit },
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        savedGame = savedGame,
                        onResume = game::resumeSavedGame,
                        onDiscard = game::discardSavedGame,
                        onStartGame = { players, imposters -> deal(players, settings.defaultGame.copy(imposterCount = imposters)) },
                        onEditSetup = { navController.navigate(Routes.SETUP) },
                        onOpenVault = { openTab(NavTab.WORDS) },
                        onScores = { openTab(NavTab.SCORES) },
                    )
                }
                composable(Routes.SETUP) { SetupScreen(onBack = ::goHome, onDeal = ::deal) }
                composable(Routes.CARDS) { CardsScreen(game = game) }
                composable(Routes.DISCUSSION) { DiscussionScreen(game = game) }
                composable(Routes.VOTING) { VotingScreen(game = game) }
                composable(Routes.FINAL_GUESS) { FinalGuessScreen(game = game) }
                composable(Routes.RESULTS) {
                    ResultsScreen(
                        game = game,
                        onPlayAgain = { finished -> deal(finished.players.map { it.name }, finished.settings) },
                        onHome = {
                            game.abandonGame()
                            goHome()
                        },
                    )
                }
                composable(Routes.SCOREBOARD) { ScoreboardScreen() }
                composable(Routes.WORDS) { WordsScreen() }
                composable(Routes.SETTINGS) {
                    SettingsScreen(onReset = {
                        game.discardSavedGame()
                        goHome()
                    })
                }
            }

            // Back during a game asks first; leaving keeps nothing (issue #4). Declared after the
            // NavHost so this callback outranks the NavHost's own back handling.
            BackHandler(enabled = session != null && route in Routes.PLAY) { confirmQuit = true }

            // The bar slides up and down as a whole instead of popping in and out, and keeps
            // showing its last tab while it leaves.
            val tab = TabRoutes[route]
            var lastTab by remember { mutableStateOf(NavTab.HOME) }
            if (tab != null) lastTab = tab
            AnimatedVisibility(
                visible = tab != null,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = if (still) EnterTransition.None else slideInVertically(tween(260)) { it } + fadeIn(tween(200)),
                exit = if (still) ExitTransition.None else slideOutVertically(tween(200)) { it } + fadeOut(tween(160)),
            ) {
                BottomNav(current = lastTab, onTab = ::openTab, onPlay = { navController.navigate(Routes.SETUP) })
            }
        }
        }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean =
    initialState.destination.route in TabRoutes && targetState.destination.route in TabRoutes
