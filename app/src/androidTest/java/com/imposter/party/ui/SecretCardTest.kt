package com.imposter.party.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.imposter.party.domain.models.Role
import com.imposter.party.ui.components.SecretCard
import com.imposter.party.ui.theme.ImposterTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Civilian and imposter cards share one frame, so a card's size never gives a role away (plan §19.1).
 * Their faces differ in colour since docs/adr/0006-imposter-card-is-red.md.
 */
@RunWith(AndroidJUnit4::class)
class SecretCardTest {
    @get:Rule val rule = createComposeRule()

    @Test fun civilianAndImposterCardsHaveIdenticalBounds() {
        rule.setContent {
            ImposterTheme {
                Box(Modifier.width(390.dp)) {
                    SecretCard(Role.CIVILIAN, "Shawarma", Modifier.testTag("civilian"))
                }
                Box(Modifier.width(390.dp)) {
                    SecretCard(Role.IMPOSTER, "Call Center Agent", Modifier.testTag("imposter"))
                }
            }
        }
        rule.onNodeWithText("YOUR WORD").assertIsDisplayed()
        rule.onNodeWithText("YOU ARE THE").assertIsDisplayed()
        val civilian = rule.onNodeWithTag("civilian").getUnclippedBoundsInRoot()
        val imposter = rule.onNodeWithTag("imposter").getUnclippedBoundsInRoot()
        assertEquals(civilian.width, imposter.width)
        assertEquals(civilian.height, imposter.height)
    }

    @Test fun longWordsStayOnTheCard() {
        rule.setContent {
            ImposterTheme { SecretCard(Role.CIVILIAN, "Washing Machine", Modifier.testTag("card")) }
        }
        rule.onNodeWithText("Washing Machine").assertIsDisplayed()
        val card = rule.onNodeWithTag("card").getUnclippedBoundsInRoot()
        assertEquals(380f / 300f, card.height.value / card.width.value, 0.01f)
    }
}
