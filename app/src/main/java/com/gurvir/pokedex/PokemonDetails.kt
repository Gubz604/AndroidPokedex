package com.gurvir.pokedex

data class PokemonLearnset(
    val levelUpMovesByVersionGroup: Map<String, List<LevelUpMove>> = emptyMap(),
    val machineMovesByVersionGroup: Map<String, List<String>> = emptyMap()
)

data class LevelUpMove(
    val name: String,
    val level: Int
)
data class PokemonBaseStat(
    val name: String,
    val value: Int
)

data class PokemonDetails(
    val measurements: PokemonMeasurements,
    val abilities: List<PokemonAbility>,
    val baseStats: List<PokemonBaseStat> = emptyList(),
    val learnset: PokemonLearnset = PokemonLearnset()
) {
    val baseStatTotal: Int
        get() = baseStats.sumOf { stat -> stat.value }
}