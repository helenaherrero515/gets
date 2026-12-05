package com.imposter.party.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.imposter.party.data.settings.AppSettings
import com.imposter.party.domain.game.GamePhase
import com.imposter.party.ui.cards.CardsScreen
import com.imposter.party.ui.components.BottomNav
import com.imposter.party.ui.components.ImposterDialog
import com.imposter.party.ui.components.NavTab
import com.imposter.party.ui.discussion.DiscussionScreen
import com.imposter.party.ui.feedback.LocalFeedback
import com.imposter.party.ui.feedback.Sfx
import com.imposter.party.ui.feedback.rememberFeedback
import com.imposter.party.ui.finalguess.FinalGuessScreen
import com.imposter.party.ui.game.GameViewModel
import com.imposter.party.ui.home.HomeScreen
import com.imposter.party.ui.memes.MemeDialog
import com.imposter.party.ui.memes.MemeReaction
import com.imposter.party.ui.memes.ReactionKind
import com.imposter.party.ui.results.ResultsScreen
import com.imposter.party.ui.scoreboard.ScoreboardScreen
import com.imposter.party.ui.settings.SettingsScreen
import com.imposter.party.ui.setup.SetupScreen
import com.imposter.party.ui.theme.Motion
import com.imposter.party.ui.voting.VERDICT_LANDS_MS
import com.imposter.party.ui.voting.VotingScreen
import com.imposter.party.ui.words.WordsScreen
import kotlinx.coroutines.delay

private val TabRoutes = mapOf(
    Routes.HOME to NavTab.HOME,
    Routes.WORDS to NavTab.WORDS,
    Routes.SCOREBOARD to NavTab.SCORES,
    Routes.SETTINGS to NavTab.SETTINGS,
)

/** Screens that are scenes of a game: moving between them is a scene change, not drilling down. */
private val SceneRoutes = Routes.PLAY + Routes.RESULTS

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
    val still = settings.reducedMotion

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

    // A wrong vote's "MALI!" card is the punchline to the vote reveal, so it waits for the verdict
    // to land. If the table has already tapped Continue by then, it's skipped.
    var shownReaction by remember { mutableStateOf<MemeReaction?>(null) }
    LaunchedEffect(reaction) {
        val r = reaction
        if (r == null) {
            shownReaction = null
            return@LaunchedEffect
        }
        if (r.kind == ReactionKind.WRONG_VOTE && !still) {
            delay(VERDICT_LANDS_MS + 450)
            if (game.session.value?.phase !is GamePhase.VoteReveal) {
                game.dismissReaction()
                return@LaunchedEffect
            }
        }
        shownReaction = r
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

    // Transitions (docs/design-system.md#motion). Entrances ease out; exits are quicker than entrances.
    // Reduce motion keeps the cross-fades, which help you follow what changed, and drops all movement.
    val fadeInOnly: EnterTransition = fadeIn(tween(Motion.SHORT, easing = Motion.EaseOut))
    val fadeOutOnly: ExitTransition = fadeOut(tween(Motion.PRESS))
    // Drilling in (Home → Setup) slides a little; going back reverses it.
    val enter = if (still) fadeInOnly else fadeIn(tween(Motion.MEDIUM, easing = Motion.EaseOut)) +
        slideInHorizontally(tween(Motion.MEDIUM + 40, easing = Motion.EaseOut)) { it / 10 }
    val exit = if (still) fadeOutOnly else fadeOut(tween(Motion.PRESS + 30)) +
        slideOutHorizontally(tween(Motion.MEDIUM, easing = Motion.EaseOut)) { -it / 14 }
    val popEnter = if (still) fadeInOnly else fadeIn(tween(Motion.MEDIUM, easing = Motion.EaseOut)) +
        slideInHorizontally(tween(Motion.MEDIUM + 40, easing = Motion.EaseOut)) { -it / 10 }
    val popExit = if (still) fadeOutOnly else fadeOut(tween(Motion.PRESS + 30)) +
        slideOutHorizontally(tween(Motion.MEDIUM, easing = Motion.EaseOut)) { it / 14 }
    // A new scene of the game (deal, discussion, vote, results): the old one fades away and the next
    // settles in from slightly smaller, a "fade through" rather than a slide.
    val sceneIn = if (still) fadeInOnly else fadeIn(tween(Motion.MEDIUM, delayMillis = 70, easing = Motion.EaseOut)) +
        scaleIn(tween(Motion.MEDIUM + 80, delayMillis = 70, easing = Motion.EaseOut), initialScale = 0.94f)
    val sceneOut = fadeOut(tween(Motion.PRESS))
    // Tab to tab: a quick cross-fade under the fixed nav bar.
    val tabIn = fadeIn(tween(Motion.SHORT, easing = Motion.EaseOut))
    val tabOut = fadeOut(tween(Motion.PRESS))

    CompositionLocalProvider(LocalFeedback provides feedback) {
        shownReaction?.let { MemeDialog(it, onDismiss = game::dismissReaction) }

        if (confirmQuit) {
            ImposterDialog(
                title = "Leave this game?",
                text = "The round in progress will be lost.",
                confirmLabel = "Leave game",
                onConfirm = {
                    confirmQuit = false
                    game.abandonGame()
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
                dismissLabel = "Keep playing",
                onDismiss = { confirmQuit = false },
                destructive = true,
            )
        }

        // Phones use the full width. Tablets and unfolded foldables get a centred phone-width column.
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    enterTransition = {
                        when {
                            isTabSwitch() -> tabIn
                            isSceneChange() -> sceneIn
                            else -> enter
                        }
                    },
                    exitTransition = {
                        when {
                            isTabSwitch() -> tabOut
                            isSceneChange() -> sceneOut
                            else -> exit
                        }
                    },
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
                    enter = if (still) fadeInOnly else slideInVertically(tween(Motion.MEDIUM + 60, easing = Motion.EaseDrawer)) { it } +
                        fadeIn(tween(Motion.SHORT)),
                    exit = if (still) fadeOutOnly else slideOutVertically(tween(Motion.SHORT, easing = Motion.EaseOut)) { it } +
                        fadeOut(tween(Motion.PRESS)),
                ) {
                    BottomNav(current = lastTab, onTab = ::openTab, onPlay = { navController.navigate(Routes.SETUP) })
                }
            }
        }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean =
    initialState.destination.route in TabRoutes && targetState.destination.route in TabRoutes

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isSceneChange(): Boolean =
    targetState.destination.route in SceneRoutes
