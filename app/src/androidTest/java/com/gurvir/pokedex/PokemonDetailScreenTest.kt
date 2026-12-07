package com.gurvir.pokedex

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.gurvir.pokedex.ui.theme.PokedexTheme
import org.junit.Rule
import org.junit.Test

class PokemonDetailScreenTest {

    @get: Rule
    val composeRule = createComposeRule()

    @Test
    fun canScrollToShareAndBackToPokemonNumber() {
        composeRule.setContent {
            PokedexTheme {
                Box(modifier = Modifier.height(120.dp)) {
                    PokemonDetailScreen(
                        pokemon = Pokemon(2, "Ivysaur", listOf("Grass", "Poison"))
                    )
                }
            }
        }

        val shareLabel = InstrumentationRegistry.getInstrumentation()
            .targetContext.getString(R.string.share_pokemon)
        val shareButton = composeRule.onNodeWithText(shareLabel)

        shareButton.assertIsNotDisplayed()
        shareButton.performScrollTo()
        shareButton.assertIsDisplayed()

        val numberLabel = composeRule.onNodeWithText("#002")
        numberLabel.assertExists()
        numberLabel.assertIsNotDisplayed()
        numberLabel.performScrollTo()
        numberLabel.assertIsDisplayed()
    }
}