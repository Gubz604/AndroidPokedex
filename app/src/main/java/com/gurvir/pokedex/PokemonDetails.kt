package com.gurvir.pokedex

data class PokemonDetails(
    val measurements: PokemonMeasurements,
    val abilities: List<PokemonAbility>
)