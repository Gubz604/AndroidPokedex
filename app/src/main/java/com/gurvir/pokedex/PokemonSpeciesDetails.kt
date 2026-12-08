package com.gurvir.pokedex

data class PokemonSpeciesDetails(
    val genus: String?,
    val eggGroups: List<String>,
    val hatchCounter: Int? = null,
    val englishFlavorTextByVersion: Map<String, String> = emptyMap(),
    val genderRate: Int? = null
)