package com.gurvir.pokedex

data class PokemonTypeMembership(
    val pokemonId: Int,
    val type: String,
    val slot: Int
)