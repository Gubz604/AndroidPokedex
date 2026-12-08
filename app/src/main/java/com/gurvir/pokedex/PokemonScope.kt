package com.gurvir.pokedex

internal val supportedPokedexIds = PokemonGeneration.I.ids.first..PokemonGeneration.V.ids.last

internal val Pokemon.generation: PokemonGeneration?
    get() = PokemonGeneration.entries.firstOrNull { id in it.ids }

internal enum class PokemonGeneration(val ids: IntRange, val numeral: String, val number: Int) {
    I(1..151, "I", 1),
    II(152..251, "II", 2),
    III(252..386, "III", 3),
    IV(387..493, "IV", 4),
    V(494..649, "V", 5)
}