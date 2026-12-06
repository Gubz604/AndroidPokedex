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