package com.imposter.party.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.Lifecycle
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.imposter.party.ImposterApp
import com.imposter.party.MainActivity
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** End-to-end flows through the real app (issue #18, docs/testing.md#ui). */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class GameFlowTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private val players = listOf("Ana", "Ben", "Cy")

    @Before fun resetData() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as ImposterApp
        runBlocking { app.container.resetAllData() }
        // The activity started before the reset; restart it so every screen reads the clean state.
        rule.activityRule.scenario.recreate()
        // Let the opening animation finish so taps reach the app, not the intro's tap-to-skip.
        rule.waitUntil(10_000) { rule.onAllNodes(androidx.compose.ui.test.hasContentDescription("GETS. Tap to skip")).fetchSemanticsNodes().isEmpty() }
    }

    private fun AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>.waitForText(text: String, substring: Boolean = false) =
        waitUntilAtLeastOneExists(hasText(text, substring = substring), timeoutMillis = 10_000)

    private fun openSetupAndAddPlayers(names: List<String>) {
        rule.waitForText("Edit setup")
        rule.onNodeWithText("Edit setup").performClick()
        rule.waitForText("Game setup")
        names.forEach { n ->
            rule.onNodeWithContentDescription("New player name").performTextInput(n)
            rule.onNodeWithContentDescription("New player name").performImeAction()
        }
        Espresso.closeSoftKeyboard()
    }

    private fun dealAndViewAllCards() {
        rule.onNodeWithText("Deal the cards").performClick()
        players.forEach { name ->
            rule.waitForText("I'm $name, show me")
            rule.onNodeWithText("I'm $name, show me").performClick()
            rule.waitForText("Keep it secret,")
            rule.onNodeWithText("Hide &", substring = true).performClick()
        }
        rule.waitForText("Start voting")
    }

    private fun vote(voter: String, target: String) {
        rule.waitForText("I'm $voter, let me vote")
        rule.onNodeWithText("I'm $voter, let me vote").performClick()
        rule.onNodeWithText(target).performClick()
        rule.onNodeWithText("Lock in vote for $target").performClick()
    }

    @Test fun homeTabsNavigate() {
        rule.waitForText("Start game")
        rule.onNodeWithText("Words").performClick()
        rule.waitForText("Word vault")
        rule.onNodeWithText("Scores").performClick()
        rule.waitForText("No scores yet")
        rule.onNodeWithText("Settings").performClick()
        rule.waitForText("Reset all local data")
        rule.onNodeWithText("Home").performClick()
        rule.waitForText("Start game")
    }

    @Test fun setupValidatesPlayerCount() {
        openSetupAndAddPlayers(listOf("Ana", "Ben"))
        rule.onNodeWithText("Add at least 3 players").assertIsDisplayed()
        rule.onNodeWithText("Deal the cards").assertIsNotEnabled()
        rule.onNodeWithContentDescription("New player name").performTextInput("ana")
        rule.waitForText("is already playing", substring = true)
        rule.onNodeWithContentDescription("New player name").performTextInput("x")
        rule.onNodeWithContentDescription("New player name").performImeAction()
        rule.onNodeWithText("Deal the cards").assertIsEnabled()
    }

    @Test fun cardHidesWhenAppGoesToBackground() {
        openSetupAndAddPlayers(players)
        rule.onNodeWithText("Deal the cards").performClick()
        rule.waitForText("I'm Ana, show me")
        rule.onNodeWithText("I'm Ana, show me").performClick()
        rule.waitForText("Keep it secret,")
        rule.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        rule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        rule.waitForText("Pass the phone to")
        rule.onNodeWithContentDescription("Tap to reveal your word").assertIsDisplayed()
    }

    @Test fun fullGameWithTieRevoteAndResults() {
        openSetupAndAddPlayers(players)
        dealAndViewAllCards()

        // Timer controls.
        rule.onNodeWithText("30s").performClick()
        rule.onNodeWithContentDescription("Start timer").performClick()
        rule.onNodeWithContentDescription("Pause timer").performClick()
        rule.onNodeWithContentDescription("Reset timer").performClick()

        // Round 1: a three-way tie.
        rule.onNodeWithText("Start voting").performClick()
        vote("Ana", "Ben")
        vote("Ben", "Cy")
        vote("Cy", "Ana")
        rule.waitForText("It's a tie!")
        rule.onNodeWithText("Discuss again").performClick()
        rule.waitForText("Round 2 · Clues")

        // Round 2 (speaking order rotates: Ben, Cy, Ana): Ben is voted out.
        rule.onNodeWithText("Start voting").performClick()
        vote("Ben", "Ana")
        vote("Cy", "Ben")
        vote("Ana", "Ben")
        rule.waitForText("Ben is out")
        // Voting out a civilian pops the "MALI!" card: close it like a player would.
        rule.waitForIdle()
        if (rule.onAllNodesExist("Sige na nga")) rule.onNodeWithText("Sige na nga").performClick()
        rule.onNodeWithText("Continue").performClick()

        // Ben was either the imposter (final guess) or a civilian (imposters reach parity and win).
        rule.waitUntil(10_000) {
            rule.onAllNodesExist("Lock in my guess") || rule.onAllNodesExist("Play again")
        }
        if (rule.onAllNodesExist("Lock in my guess")) {
            rule.onNodeWithContentDescription("Your guess").performTextInput("definitely wrong")
            rule.onNodeWithText("Lock in my guess").performClick()
            rule.waitForText("MALI!")
            rule.onNodeWithText("Sige na nga").performClick()
        }
        rule.waitForText("Play again")
        rule.waitForText("IMPOSTER CLUE")
        rule.onNodeWithText("Home").performClick()

        // The game shows up on the scoreboard and can be cleared.
        rule.waitForText("Start game")
        rule.onNodeWithText("Scores").performClick()
        rule.waitForText("Recent games")
        // The button starts under the floating nav bar: scroll the list up first.
        rule.onRoot().performTouchInput { swipeUp() }
        rule.waitForIdle()
        rule.onNodeWithText("Clear scores & history").performClick()
        rule.onNodeWithText("Clear").performClick()
        rule.waitForText("No scores yet")
    }

    @Test fun backDuringGameAsksBeforeLeaving() {
        openSetupAndAddPlayers(players)
        rule.onNodeWithText("Deal the cards").performClick()
        rule.waitForText("I'm Ana, show me")
        Espresso.pressBack()
        rule.waitForText("Leave this game?")
        rule.onNodeWithText("Keep playing").performClick()
        rule.onNodeWithText("I'm Ana, show me").assertIsDisplayed()
        Espresso.pressBack()
        rule.onNodeWithText("Leave game").performClick()
        rule.waitForText("Start game")
    }

    private fun AndroidComposeTestRule<*, *>.onAllNodesExist(text: String) =
        onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
}
