package com.gurvir.pokedex

import org.json.JSONObject

fun parsePokemon(json: String): Pokemon {
    val root = JSONObject(json)
    val id = root.getInt("id")
    val name = root.getString("name").replaceFirstChar { it.uppercase() }
    val typeEntries = root.getJSONArray("types")

    val types = mutableListOf<String>()
    for (index in 0 until typeEntries.length()) {
        val typeName = typeEntries.getJSONObject(index)
            .getJSONObject("type")
            .getString("name")
            .replaceFirstChar { it.uppercase() }

        types.add(typeName)
    }

    return Pokemon(id = id, name = name, types = types)
}

fun parseGenerationSpecies(json: String): List<PokemonSpeciesSummary> {
    val root = JSONObject(json)
    val speciesEntries = root.getJSONArray("pokemon_species")

    val species = mutableListOf<PokemonSpeciesSummary>()

    for (index in 0 until speciesEntries.length()) {
        val entry = speciesEntries.getJSONObject(index)
        val id = entry.getString("url")
            .trimEnd('/')
            .substringAfterLast('/')
            .toInt()
        val name = entry.getString("name").replaceFirstChar { it.uppercase() }

        species.add(PokemonSpeciesSummary(id = id, name = name))
    }

    return species.sortedBy { it.id }
}