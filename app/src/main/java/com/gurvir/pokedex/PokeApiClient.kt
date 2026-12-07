package com.gurvir.pokedex

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


suspend fun fetchPokemon(id: Int): Pokemon = withContext(Dispatchers.IO) {
    require(id in supportedPokedexIds) {
        "Pokedex ID $id is outside the supported range of 1-649 (Generations I-V)"
    }

    val url = URL("https://pokeapi.co/api/v2/pokemon/$id")
    val connection = url.openConnection() as HttpURLConnection

    try {
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000

        val status = connection.responseCode
        if (status != HttpURLConnection.HTTP_OK) {
            throw IOException("PokeAPI returned HTTP $status for Pokemon $id")
        }

        val json = connection.getInputStream().bufferedReader(Charsets.UTF_8).use { reader ->
            reader.readText()
        }

        parsePokemon(json)
    } finally {
        connection.disconnect()
    }
}