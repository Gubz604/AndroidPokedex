package com.gurvir.pokedex

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.gurvir.pokedex.ui.theme.PokedexTheme
import org.junit.Rule
import org.junit.Test
import java.io.IOException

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

    @Test
    fun switchingGamesRecoversFromAMissingPokedexEntry() {
        val details = PokemonSpeciesDetails(
            genus = "Seed Pokémon",
            eggGroups = listOf("monster", "plant"),
            englishFlavorTextByVersion = mapOf(
                "black" to "Entry from Black.",
                "emerald" to "Entry from Emerald."
            )
        )

        composeRule.setContent {
            PokedexTheme {
                PokemonDetailScreen(
                    pokemon = Pokemon(1, "Bulbasaur", listOf("Grass", "Poison")),
                    loadSpeciesDetails = { details },
                    loadPokemonDetails = {
                        PokemonDetails(
                            measurements = PokemonMeasurements(7, 69),
                            abilities = listOf(
                                PokemonAbility(name = "overgrow", slot = 1, isHidden = false),
                                PokemonAbility(name = "chlorophyll", slot = 3, isHidden = true)
                            ),
                            learnset = PokemonLearnset(
                                levelUpMovesByVersionGroup = mapOf(
                                    "black-white" to listOf(LevelUpMove("tackle", 3)),
                                    "emerald" to listOf(LevelUpMove("vine-whip", 7))
                                )
                            )
                        )
                    }
                )
            }
        }

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val missingEntry = context.getString(R.string.no_english_pokedex_entry)

        composeRule.onNodeWithText("Entry from Black.")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.onNodeWithText("Gen I").performScrollTo().performClick()
        composeRule.onNodeWithText(missingEntry).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Entry from Black.").assertDoesNotExist()

        composeRule.onNodeWithText("Gen III").performScrollTo().performClick()
        composeRule.onNodeWithText("Entry from Emerald.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText(missingEntry).assertDoesNotExist()
    }

    @Test
    fun showsDebutMessageOnlyForGenerationsBeforeSnivy() {
        val blackEntry = "Snivy's Black entry."

        val details = PokemonSpeciesDetails(
            genus = "Grass Snake Pokémon",
            eggGroups = listOf("monster", "plant"),
            englishFlavorTextByVersion = mapOf(
                "black" to blackEntry,
            )
        )

        composeRule.setContent {
            PokedexTheme {
                PokemonDetailScreen(
                    pokemon = Pokemon(495, "Snivy", listOf("Grass")),
                    loadSpeciesDetails = { details },
                    loadPokemonDetails = {
                        PokemonDetails(
                            measurements = PokemonMeasurements(6, 81),
                            abilities = listOf(
                                PokemonAbility(name = "overgrow", slot = 1, isHidden = false),
                                PokemonAbility(name = "contrary", slot = 2, isHidden = true)
                            ),
                            learnset = PokemonLearnset(
                                levelUpMovesByVersionGroup = mapOf(
                                    "black-white" to listOf(LevelUpMove("tackle", 3)),
                                )
                            )
                        )
                    }
                )
            }
        }

        val debutMessage = "Snivy was introduced in Gen V."
        val selector = composeRule.onNodeWithTag("generationSelector")

        selector.performScrollTo().performScrollToNode(hasText("Gen IV"))
        composeRule.onNodeWithText("Gen IV").performClick()
        composeRule.onNodeWithText(debutMessage).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(blackEntry).assertDoesNotExist()

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val levelUpHeading = context.getString(R.string.level_up_moves_for_game, "Pokémon Platinum")
        val machineHeading = context.getString(R.string.machine_moves_for_game, "Pokémon Platinum")

        composeRule.onNodeWithText(levelUpHeading).assertDoesNotExist()
        composeRule.onNodeWithText(machineHeading).assertDoesNotExist()

        selector.performScrollTo().performScrollToNode(hasText("Gen V"))
        composeRule.onNodeWithText("Gen V").performClick()
        composeRule.onNodeWithText(blackEntry).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(debutMessage).assertDoesNotExist()
    }

    @Test
    fun retryPartialFailure() {
        val details = PokemonSpeciesDetails(
            genus = "Seed Pokémon",
            eggGroups = listOf("monster", "plant"),
            englishFlavorTextByVersion = mapOf(
                "black" to "Entry from Black.",
                "emerald" to "Entry from Emerald."
            )
        )

        var speciesCalls = 0

        composeRule.setContent {
            PokedexTheme {
                PokemonDetailScreen(
                    pokemon = Pokemon(1, "Bulbasaur", listOf("Grass", "Poison")),
                    loadSpeciesDetails = {
                        speciesCalls++
                        if (speciesCalls == 1) throw IOException("Simulated offline request")

                        PokemonSpeciesDetails(
                            genus = "Seed Pokémon",
                            eggGroups = listOf("monster", "plant")
                        )
                    },
                    loadPokemonDetails = {
                        PokemonDetails(
                            measurements = PokemonMeasurements(7, 69),
                            abilities = listOf(
                                PokemonAbility(name = "overgrow", slot = 1, isHidden = false),
                                PokemonAbility(name = "chlorophyll", slot = 3, isHidden = true)
                            ),
                            learnset = PokemonLearnset(
                                levelUpMovesByVersionGroup = mapOf(
                                    "black-white" to listOf(LevelUpMove("tackle", 3)),
                                    "emerald" to listOf(LevelUpMove("vine-whip", 7))
                                )
                            )
                        )
                    }
                )
            }
        }

        val retry = composeRule.onNodeWithText("Retry species details")

        retry.performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Seed Pokémon").assertDoesNotExist()
        retry.performClick()
        composeRule.onNodeWithText("Seed Pokémon").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Retry species details").assertDoesNotExist()
    }
}