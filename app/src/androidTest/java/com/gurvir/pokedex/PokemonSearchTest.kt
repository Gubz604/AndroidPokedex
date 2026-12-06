package com.gurvir.pokedex

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PokemonSearchTest {
    private val pikachu = Pokemon(25, "Pikachu", listOf("Electric"))

    @Test
    fun matchesDisplayedPokedexNumber() {
        assertTrue(pikachu.matchesQuery("#025"))
        assertTrue(pikachu.matchesQuery("PIKA"))
    }

    @Test
    fun doesNotMatchUnexpectedNumber() {
        assertFalse(pikachu.matchesQuery("2"))
    }
}