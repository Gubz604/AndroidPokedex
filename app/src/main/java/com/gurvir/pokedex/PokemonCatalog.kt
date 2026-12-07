package com.gurvir.pokedex

fun buildPokemonCatalog(
    species: List<PokemonSpeciesSummary>,
    memberships: List<PokemonTypeMembership>
): List<Pokemon> {
    val membershipsById = memberships.groupBy { it.pokemonId }

    return species.map { summary ->
        val types = membershipsById.getValue(summary.id)
            .sortedBy { it.slot }
            .map { it.type }

        Pokemon(id = summary.id, name = summary.name, types = types)
    }
}