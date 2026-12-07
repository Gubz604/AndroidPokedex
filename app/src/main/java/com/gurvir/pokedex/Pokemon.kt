package com.gurvir.pokedex

data class Pokemon(
    val id: Int,
    val name: String,
    val types: List<String>
) {
    val displayNumber: String
        get() = "#" + id.toString().padStart(3, '0')
}

fun Pokemon.matchesQuery(query: String): Boolean {
    val term = query.trim()
    val number = term.removePrefix("#").toIntOrNull()

    return name.contains(term, ignoreCase = true) || id == number
}