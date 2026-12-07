package com.gurvir.pokedex

object LocalPokemonRepository {
    private val pokemonList: List<Pokemon> = listOf(
        Pokemon(id = 1, name = "Bulbasaur", types = listOf("Grass", "Poison")),
        Pokemon(id = 2, name = "Ivysaur", types = listOf("Grass", "Poison")),
        Pokemon(id = 3, name = "Venusaur", types = listOf("Grass", "Poison")),
        Pokemon(id = 152, name = "Chikorita", types = listOf("Grass")),
        Pokemon(id = 252, name = "Treeko", types = listOf("Grass")),
        Pokemon(id = 387, name = "Turtwig", types = listOf("Grass")),
        Pokemon(id = 495, name = "Snivy", types = listOf("Grass")),
    )

    fun getPokemon(): List<Pokemon> = pokemonList
}