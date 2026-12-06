package com.gurvir.pokedex

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.gurvir.pokedex.ui.theme.PokedexTheme
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class PokedexAppTest {

    @get: Rule
    val composeRule = createComposeRule()

    @Test
    fun retryLoadsPikachuAfterFailedDownload() {
        var attempts = 0

        composeRule.setContent {
            PokedexTheme {
                PokedexApp(loadPokemon = { id ->
                    attempts++
                    if (attempts == 1) {
                        throw IOException("Simulated offline request")
                    }
                    Pokemon(id = id, name = "Pikachu", types = listOf("Electric"))
                })
            }
        }

        composeRule.onRoot().assertExists()
        composeRule.onNodeWithText("Retry").performClick()
        composeRule.onNodeWithText("#025 Pikachu").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").assertDoesNotExist()
    }
}