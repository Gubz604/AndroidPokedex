package com.gurvir.pokedex

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.platform.app.InstrumentationRegistry
import com.gurvir.pokedex.ui.theme.PokedexTheme
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.CompletableDeferred
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class PokedexAppTest {

    @get: Rule
    val composeRule = createComposeRule()

    @Test
    fun retryLoadsPikachuAfterFailedDownload() {
        var hasFailedForSquirtle = false
        val finishSquirtleRetry = CompletableDeferred<Unit>()
        val requestedIds = mutableListOf<Int>()

        composeRule.setContent {
            PokedexTheme {
                PokedexApp(loadPokemon = { id ->
                    requestedIds.add(id)

                    if (id == 7) {
                        if (!hasFailedForSquirtle) {
                            hasFailedForSquirtle = true
                            throw IOException("Simulated failure while loading Squirtle")
                        }
                        finishSquirtleRetry.await()
                    }

                    when (id) {
                        4 -> Pokemon(4, "Charmander", listOf("Fire"))
                        7 -> Pokemon(7, "Squirtle", listOf("Water"))
                        25 -> Pokemon(25, "Pikachu", listOf("Electric"))
                        else -> error("Unexpected Pokemon ID in test: $id")
                    }
                })
            }
        }

        val search = composeRule.onNode(hasSetTextAction())

        composeRule.onNodeWithText("Retry").assertIsDisplayed()
        search.performTextReplacement("#004")
        composeRule.onNodeWithText("#004 Charmander").assertDoesNotExist()

        composeRule.runOnIdle {
            assertEquals(listOf(4, 7), requestedIds.toList())
        }
        composeRule.onNodeWithText("Retry").performClick()
        val retryProgress = InstrumentationRegistry.getInstrumentation()
            .targetContext
            .getString(R.string.pokemon_loading_progress, 1, 3)

        composeRule.onNodeWithText(retryProgress).assertIsDisplayed()
        finishSquirtleRetry.complete(Unit)
        composeRule.runOnIdle {
            assertEquals(listOf(4, 7, 7, 25), requestedIds.toList())
        }


        val charmanderRow = composeRule.onNodeWithText("#004 Charmander")
        charmanderRow.assertExists()
        charmanderRow.assertIsDisplayed()

        search.performTextReplacement("#007")
        composeRule.onNodeWithText("#007 Squirtle").assertIsDisplayed()

        search.performTextReplacement("#025")
        composeRule.onNodeWithText("#025 Pikachu").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").assertDoesNotExist()
    }
}