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

    @Test
    fun parsesPokemonMeasurements() {
        val measurements = parsePokemonMeasurements("""{"height":7,"weight":69}""")

        assertEquals(0.7, measurements.heightMetres, 0.0001)
        assertEquals(6.9, measurements.weightKilograms, 0.0001)
    }
}