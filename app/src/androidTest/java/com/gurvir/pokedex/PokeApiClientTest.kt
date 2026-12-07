package com.gurvir.pokedex

import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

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
    fun fetchesByTypeMemberships() = runBlocking {
        val memberships = fetchTypeMemberships("poison")

        assertTrue(PokemonTypeMembership(1, "Poison", 2) in memberships)
        assertTrue(PokemonTypeMembership(23, "Poison", 1) in memberships)
        assertTrue(memberships.all { it.pokemonId in supportedPokedexIds })
    }

    @Test
    fun fetchesAllSupportedSpeciesInNationalOrder() = runBlocking {
        val species = fetchSupportedSpecies()
        assertEquals(supportedPokedexIds.toList(), species.map { it.id })
    }

    @Test
    fun fetchesCompleteTypedCatalog() = runBlocking {
        val catalog = fetchSupportedCatalog()

        assertEquals(supportedPokedexIds.toList(), catalog.map { it.id })
        assertEquals(listOf("Grass", "Poison"), catalog.single { it.id == 1 }.types)
        assertEquals(listOf("Fairy"), catalog.single { it.id == 35 }.types)
        assertEquals(listOf("Bug", "Steel"), catalog.single { it.id == 649 }.types)
    }
}