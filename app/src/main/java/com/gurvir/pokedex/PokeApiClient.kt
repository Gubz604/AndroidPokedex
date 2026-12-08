package com.gurvir.pokedex

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val catalogTypeNames = listOf(
    "normal", "fire", "water", "electric", "grass", "ice",
    "fighting", "poison", "ground", "flying", "psychic", "bug",
    "rock", "ghost", "dragon", "dark", "steel", "fairy"
)

suspend fun fetchSupportedCatalog(): List<Pokemon> {
    val species = fetchSupportedSpecies()
    val memberships = catalogTypeNames.flatMap { type ->
        fetchTypeMemberships(type)
    }
    return buildPokemonCatalog(species, memberships)
}

suspend fun fetchSupportedSpecies(): List<PokemonSpeciesSummary> {
    return (1..5).flatMap { generationId ->
        fetchGenerationSpecies(generationId)
    }
}

suspend fun fetchTypeMemberships(type: String): List<PokemonTypeMembership> {
    val url = URL("https://pokeapi.co/api/v2/type/${type.lowercase()}/")
    return parseTypeMemberships(fetchJson(url))
}

private suspend fun fetchJson(url: URL): String = withContext(Dispatchers.IO) {
    val connection = url.openConnection() as HttpURLConnection

    try {
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000

        val status = connection.responseCode
        if (status != HttpURLConnection.HTTP_OK) {
            throw IOException("PokéAPI returned HTTP $status for $url")
        }

        connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
            reader.readText()
        }
    } finally {
        connection.disconnect()
    }
}

suspend fun fetchGenerationSpecies(generationId: Int): List<PokemonSpeciesSummary> {
    require(generationId in 1..5) { "Generation must be between 1 and 5" }

    val url = URL("https://pokeapi.co/api/v2/generation/$generationId/")
    return parseGenerationSpecies(fetchJson(url))
}

suspend fun fetchPokemon(id: Int): Pokemon {
    require(id in supportedPokedexIds) {
        "Pokédex ID $id is outside the supported range of 1–649 (Generations I–V)"
    }

    val url = URL("https://pokeapi.co.api/v2/pokemon/$id/")
    val json = fetchJson(url)
    return parsePokemon(json)
}

suspend fun fetchPokemonDetails(id: Int): PokemonDetails {
    require(id in supportedPokedexIds)

    val url = URL("https://pokeapi.co/api/v2/pokemon/$id/")
    val json = fetchJson(url)
    return PokemonDetails(
        measurements = parsePokemonMeasurements(json),
        abilities = parsePokemonAbilities(json),
        baseStats = parsePokemonBaseStats(json),
        levelUpMovesByVersionGroup = parseLevelUpMoves(json),
    )
}

suspend fun fetchPokemonSpeciesDetails(id: Int): PokemonSpeciesDetails {
    require(id in supportedPokedexIds)
    val url = URL("https://pokeapi.co/api/v2/pokemon-species/$id/")
    return parsePokemonSpeciesDetails(fetchJson(url))
}