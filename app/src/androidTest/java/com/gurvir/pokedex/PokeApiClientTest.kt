package com.gurvir.pokedex

import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.Assert.assertEquals

class PokeApiClientTest {

    @Test
    fun fetchesPikachuById() = runBlocking {
        val pokemon = fetchPokemon(25)

        assertEquals(Pokemon(25, "Pikachu", listOf("Electric")), pokemon)
    }
}