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
    fun retryReplacesLocalPokemonWithDownloadedCatalog() {
        var catalogRequests = 0
        val downloadedCatalog = listOf(
            Pokemon(1, "Bulbasaur", listOf("Grass", "Poison")),
            Pokemon(649, "Genesect", listOf("Bug", "Steel"))
        )

        composeRule.setContent {
            PokedexTheme {
                PokedexApp(loadCatalog = {
                    catalogRequests++
                    if (catalogRequests == 1) {
                        throw IOException("Simulated catalog download failure")
                    }
                    downloadedCatalog
                })
            }
        }

        composeRule.onNodeWithText("Retry").assertIsDisplayed()
        composeRule.onNodeWithText("7 of 7 Pokémon").assertIsDisplayed()

        composeRule.onNodeWithText("Retry").performClick()

        composeRule.onNodeWithText("2 of 2 Pokémon").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").assertDoesNotExist()
        composeRule.onNode(hasSetTextAction()).performTextReplacement("#649")
        composeRule.onNodeWithText("#649 Genesect").assertIsDisplayed()

        composeRule.runOnIdle {
            assertEquals(2, catalogRequests)
        }
    }
}