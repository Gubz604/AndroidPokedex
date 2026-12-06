package com.gurvir.pokedex

object LocalPokemonRepository {
    private val pokemonList: List<Pokemon> =listOf(
        Pokemon(id = 1, name = "Bulbasaur", types = listOf("Grass", "Poison")),
        Pokemon(id = 2, name = "Ivysaur", types = listOf("Grass", "Poison")),
        Pokemon(id = 3, name = "Venusaur", types = listOf("Grass", "Poison")),
    )

    fun getPokemon(): List<Pokemon> = pokemonList
}