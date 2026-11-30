package com.gurvir.pokedex

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.gurvir.pokedex.ui.theme.PokedexTheme
import org.junit.Rule
import org.junit.Test

class PokedexHomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tappingAnotherPokemonCollapsesThePreviousRow() {
        val bulbasaur = Pokemon(1, "Bulbasaur", listOf("Grass", "Poison"))
        val ivysaur = Pokemon(2, "Ivysaur", listOf("Grass", "Poison"))
        val pikachu = Pokemon(25, "Pikachu", listOf("Electric"))

        composeRule.setContent {
            PokedexTheme {
                PokedexHomeScreen(pokemonList = listOf(bulbasaur, ivysaur, pikachu))
            }
        }

        composeRule.onNodeWithText("Type: Grass / Poison").assertDoesNotExist()
        composeRule.onNodeWithText("#001 Bulbasaur").performClick()
        composeRule.onNodeWithText("Type: Grass / Poison").assertIsDisplayed()

        composeRule.onNodeWithText("#025 Pikachu").performClick()
        composeRule.onNodeWithText("Type: Electric").assertIsDisplayed()
        composeRule.onNodeWithText("Type: Grass / Poison").assertDoesNotExist()
    }
}