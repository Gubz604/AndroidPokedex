package com.gurvir.pokedex

internal val supportedPokedexIds = PokemonGeneration.I.ids.first..PokemonGeneration.V.ids.last

internal val Pokemon.generation: PokemonGeneration?
    get() = PokemonGeneration.entries.firstOrNull { id in it.ids }

internal enum class PokemonGeneration(val ids: IntRange, val numeral: String) {
    I(1..151, "I"),
    II(152..251, "II"),
    III(252..386, "III"),
    IV(387..493, "IV"),
    V(494..649, "V")
}