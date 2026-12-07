package com.gurvir.pokedex

import androidx.compose.ui.test.junit4.createComposeRule
import junit.framework.TestCase.assertEquals
import org.junit.Rule
import org.junit.Test

class PokemonCatalogTest {

    @get: Rule
    val composeRule = createComposeRule()

    @Test
    fun buildsPokemonWithTypesInSlotOrder() {
        val species = listOf(
            PokemonSpeciesSummary(1, "Bulbasaur"),
            PokemonSpeciesSummary(23, "Ekans")
        )

        val memberships = listOf(
            PokemonTypeMembership(1, "Poison", 2),
            PokemonTypeMembership(23, "Poison", 1),
            PokemonTypeMembership(1, "Grass", 1)
        )

        assertEquals(
            buildPokemonCatalog(species, memberships),
            listOf(
                Pokemon(1, "Bulbasaur", listOf("Grass", "Poison")),
                Pokemon(23, "Ekans", listOf("Poison"))
            )
        )
    }
}