package com.gurvir.pokedex

data class PokemonBaseStat(
    val name: String,
    val value: Int
)

data class PokemonDetails(
    val measurements: PokemonMeasurements,
    val abilities: List<PokemonAbility>,
    val baseStats: List<PokemonBaseStat> = emptyList()
)