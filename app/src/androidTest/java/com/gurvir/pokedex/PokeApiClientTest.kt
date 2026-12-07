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

    @Test
    fun fetchesAllGenerationFiveSpecies() = runBlocking {
        val species = fetchGenerationSpecies(5)
        val expectedIds = PokemonGeneration.V.ids.toList()

        assertEquals(expectedIds, species.map { it.id })
        assertEquals("Victini", species.first().name)
        assertEquals("Genesect", species.last().name)
    }

    @Test
    fun fetchesAllSupportedSpeciesInNationalOrder() = runBlocking {
        val species = fetchSupportedSpecies()
        assertEquals(supportedPokedexIds.toList(), species.map { it.id })
    }
}