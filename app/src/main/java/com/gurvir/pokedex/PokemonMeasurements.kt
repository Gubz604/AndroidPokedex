package com.gurvir.pokedex

data class PokemonMeasurements(
    val heightDecimetres: Int,
    val weightHectograms: Int
) {
    val heightMetres: Double
        get() = heightDecimetres / 10.0

    val weightKilograms: Double
        get() = weightHectograms / 10.0
}