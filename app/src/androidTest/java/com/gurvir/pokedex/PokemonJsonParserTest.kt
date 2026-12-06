package com.gurvir.pokedex

import org.junit.Test
import org.junit.Assert.assertEquals


class PokemonJsonParserTest {

    @Test
    fun parsesBulbasaurWithBothTypes() {
        val expected = Pokemon(1, "Bulbasaur", listOf("Grass", "Poison"))

        val json = """
            {
              "id": 1,
              "name": "bulbasaur",
              "types": [
                { "slot": 1, "type": { "name": "grass" } },
                { "slot": 2, "type": { "name": "poison" } }
              ]
            }
        """.trimIndent()

        assertEquals(expected, parsePokemon(json))
    }
}