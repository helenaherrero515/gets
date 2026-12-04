package com.imposter.party.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.imposter.party.ui.cards.CardsScreen
import com.imposter.party.ui.categories.CategoriesScreen
import com.imposter.party.ui.discussion.DiscussionScreen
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
fun ImposterNavHost(navController: NavHostController = rememberNavController()) {
    val game: GameViewModel = viewModel(factory = GameViewModel.Factory)
    val session by game.session.collectAsStateWithLifecycle()
    val reaction by game.reaction.collectAsStateWithLifecycle()

    reaction?.let { MemeDialog(it, onDismiss = game::dismissReaction) }

    LaunchedEffect(Unit) { game.resumeSavedGame() }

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

    fun goHome() {
        navController.popBackStack(Routes.HOME, inclusive = false)
    }

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onPlay = { navController.navigate(Routes.SETUP) },
                onCustomWords = { navController.navigate(Routes.WORDS) },
                onCategories = { navController.navigate(Routes.CATEGORIES) },
                onScoreboard = { navController.navigate(Routes.SCOREBOARD) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.SETUP) { SetupScreen(onNext = { navController.navigate(Routes.CATEGORIES) }, onBack = ::goHome) }
        composable(Routes.CATEGORIES) { CategoriesScreen(game = game, onBack = { navController.popBackStack() }) }
        composable(Routes.CARDS) { CardsScreen(game = game) }
        composable(Routes.DISCUSSION) { DiscussionScreen(game = game) }
        composable(Routes.VOTING) { VotingScreen(game = game) }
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
