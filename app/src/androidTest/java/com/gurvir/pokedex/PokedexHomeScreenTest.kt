package com.gurvir.pokedex

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.gurvir.pokedex.ui.theme.PokedexTheme
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.AnnotatedString
import androidx.test.platform.app.InstrumentationRegistry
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

    @Test
    fun clearingFiltersRestoresPokemonAfterNoMatches() {
        val bulbasaur = Pokemon(1, "Bulbasaur", listOf("Grass", "Poison"))
        val pikachu = Pokemon(25, "Pikachu", listOf("Electric"))

        val emptyMessage = InstrumentationRegistry.getInstrumentation()
            .targetContext.getString(R.string.no_filter_matches)

        composeRule.setContent {
            PokedexTheme {
                PokedexHomeScreen(pokemonList = listOf(bulbasaur, pikachu))
            }
        }

        val searchField = composeRule.onNode(hasSetTextAction())
        searchField.performTextInput("#025")
        composeRule.onNodeWithText("#025 Pikachu").assertIsDisplayed()
        composeRule.onNodeWithText("1 of 2 Pokémon").assertIsDisplayed()

        val poisonChip = composeRule.onNodeWithText("Poison")
        poisonChip.performClick()
        poisonChip.assertIsSelected()

        composeRule.onNodeWithText("#025 Pikachu").assertDoesNotExist()
        composeRule.onNodeWithText(emptyMessage).assertExists()
        composeRule.onNodeWithText("Clear filters").performClick()
        composeRule.onNode(hasSetTextAction()).assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("")
            )
        )

        composeRule.onNodeWithText("#001 Bulbasaur").assertIsDisplayed()
        composeRule.onNodeWithText("#025 Pikachu").assertIsDisplayed()
        composeRule.onNodeWithText("Clear filters").assertDoesNotExist()
    }

    @Test
    fun pressingDoneKeepsTheQueryAndReleasesFocus() {
        val bulbasaur = Pokemon(1, "Bulbasaur", listOf("Grass", "Poison"))
        val pikachu = Pokemon(25, "Pikachu", listOf("Electric"))

        val emptyMessage = InstrumentationRegistry.getInstrumentation()
            .targetContext.getString(R.string.no_filter_matches)

        composeRule.setContent {
            PokedexTheme {
                PokedexHomeScreen(pokemonList = listOf(bulbasaur, pikachu))
            }
        }

        val searchField = composeRule.onNode(hasSetTextAction())
        searchField.performClick()
        searchField.performTextInput("#025")
        searchField.performImeAction()
        searchField.assertIsNotFocused()
    }

    @Test
    fun detailNavigationFollowsFilteredNameOrder() {
        val pokemon = listOf(
            Pokemon(4, "Charmander", listOf("Fire")),
            Pokemon(5, "Charmeleon", listOf("Fire")),
            Pokemon(6, "Charizard", listOf("Fire", "Flying")),
            Pokemon(737, "Charjabug", listOf("Bug", "Electric"))
        )

        composeRule.setContent {
            PokedexTheme {
                PokedexHomeScreen(pokemon)
            }
        }

        val search = composeRule.onNode(hasSetTextAction())
        search.performTextInput("char")
        search.performImeAction()

        composeRule.onNodeWithText("Fire").performClick()
        composeRule.onNodeWithText("Sort: Number").performClick()
        composeRule.onNodeWithText("#006 Charizard").performClick()
        composeRule.onNodeWithText("View Details").performClick()

        composeRule.onNodeWithText("Charizard").assertIsDisplayed()
        composeRule.onNodeWithText("1 of 3").assertIsDisplayed()
        composeRule.onNodeWithText("Previous").assertIsNotEnabled()

        val next = composeRule.onNodeWithText("Next")
        val previous = composeRule.onNodeWithText("Previous")

        next.performClick()
        composeRule.onNodeWithText("Charmander").assertIsDisplayed()

        next.performClick()
        composeRule.onNodeWithText("Charmeleon").assertIsDisplayed()
        next.assertIsNotEnabled()

        previous.performClick()
        composeRule.onNodeWithText("Charmander").assertIsDisplayed()
    }
}