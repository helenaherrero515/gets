package com.imposter.party.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.imposter.party.data.settings.AppSettings
import com.imposter.party.ui.cards.CardsScreen
import com.imposter.party.ui.discussion.DiscussionScreen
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

@Composable
fun ImposterNavHost(settings: AppSettings, navController: NavHostController = rememberNavController()) {
    val game: GameViewModel = viewModel(factory = GameViewModel.Factory)
    val session by game.session.collectAsStateWithLifecycle()
    val savedGame by game.savedGame.collectAsStateWithLifecycle()
    val reaction by game.reaction.collectAsStateWithLifecycle()
    val backStack by navController.currentBackStackEntryAsState()
    var confirmQuit by remember { mutableStateOf(false) }

    reaction?.let { MemeDialog(it, onDismiss = game::dismissReaction) }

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

    // Back during a game asks first; leaving keeps nothing (issue #4).
    BackHandler(enabled = session != null && backStack?.destination?.route in Routes.PLAY) { confirmQuit = true }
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

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                savedGame = savedGame,
                onResume = game::resumeSavedGame,
                onDiscard = game::discardSavedGame,
                onPlay = { navController.navigate(Routes.SETUP) },
                onCustomWords = { navController.navigate(Routes.WORDS) },
                onScoreboard = { navController.navigate(Routes.SCOREBOARD) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.SETUP) {
            SetupScreen(
                onBack = ::goHome,
                onDeal = { players, gameSettings -> game.startGame(players, gameSettings) {} },
            )
        }
        composable(Routes.CARDS) { CardsScreen(game = game) }
        composable(Routes.DISCUSSION) { DiscussionScreen(game = game, hapticsEnabled = settings.hapticsEnabled) }
        composable(Routes.VOTING) { VotingScreen(game = game) }
        composable(Routes.FINAL_GUESS) { FinalGuessScreen(game = game) }
        composable(Routes.RESULTS) {
            ResultsScreen(
                game = game,
                onPlayAgain = {
                    game.abandonGame()
                    navController.navigate(Routes.SETUP) { popUpTo(Routes.HOME) }
                },
                onHome = {
                    game.abandonGame()
                    goHome()
                },
            )
        }
        composable(Routes.SCOREBOARD) { ScoreboardScreen(onBack = ::goHome) }
        composable(Routes.WORDS) { WordsScreen(onBack = ::goHome) }
        composable(Routes.SETTINGS) { SettingsScreen(onBack = ::goHome) }
    }
}
