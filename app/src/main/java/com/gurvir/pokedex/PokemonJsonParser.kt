package com.gurvir.pokedex

import org.json.JSONArray
import org.json.JSONObject

fun parsePokemon(json: String): Pokemon {
    val root = JSONObject(json)
    val id = root.getInt("id")
    val name = root.getString("name").replaceFirstChar { it.uppercase() }
    val typeEntries = root.getJSONArray("types")

    val types = mutableListOf<String>()
    for (index in 0 until typeEntries.length()) {
        val typeName = typeEntries.getJSONObject(index)
            .getJSONObject("type")
            .getString("name")
            .replaceFirstChar { it.uppercase() }

        types.add(typeName)
    }

    return Pokemon(id = id, name = name, types = types)
}

fun parseGenerationSpecies(json: String): List<PokemonSpeciesSummary> {
    val root = JSONObject(json)
    val speciesEntries = root.getJSONArray("pokemon_species")

    val species = mutableListOf<PokemonSpeciesSummary>()

    for (index in 0 until speciesEntries.length()) {
        val entry = speciesEntries.getJSONObject(index)
        val id = entry.getString("url")
            .trimEnd('/')
            .substringAfterLast('/')
            .toInt()
        val name = entry.getString("name").replaceFirstChar { it.uppercase() }

        species.add(PokemonSpeciesSummary(id = id, name = name))
    }

    return species.sortedBy { it.id }
}

fun parseTypeMemberships(json: String): List<PokemonTypeMembership> {
    val root = JSONObject(json)
    val type = root.getString("name").replaceFirstChar { it.uppercase() }
    val entries = root.getJSONArray("pokemon")
    val memberships = mutableListOf<PokemonTypeMembership>()

    for (index in 0 until entries.length()) {
        val entry = entries.getJSONObject(index)
        val slot = entry.getInt("slot")
        val url = entry.getJSONObject("pokemon").getString("url")
        val idText = url.trimEnd('/').substringAfterLast('/')
        val pokemonId = idText.toInt()

        if (pokemonId in supportedPokedexIds) {
            memberships.add(
                PokemonTypeMembership(pokemonId = pokemonId, type = type, slot = slot)
            )
        }
    }

    return memberships
}

fun parsePokemonMeasurements(json: String): PokemonMeasurements {
    val root = JSONObject(json)
    val heightDecimetres = root.getInt("height")
    val weightHectograms = root.getInt("weight")

    return PokemonMeasurements(
        heightDecimetres = heightDecimetres,
        weightHectograms = weightHectograms
    )
}

fun parsePokemonAbilities(json: String): List<PokemonAbility> {
    val entries = JSONObject(json).getJSONArray("abilities")

    return (0 until entries.length()).map { index ->
        val entry = entries.getJSONObject(index)

        PokemonAbility(
            name = entry.getJSONObject("ability").getString("name"),
            slot = entry.getInt("slot"),
            isHidden = entry.getBoolean("is_hidden")
        )
    }.sortedBy { it.slot }
}

fun parseEnglishGenus(json: String): String? =
    findEnglishGenus(JSONObject(json).getJSONArray("genera"))

private fun findEnglishGenus(entries: JSONArray): String? {
    for (index in 0 until entries.length()) {
        val entry = entries.getJSONObject(index)
        if (entry.getJSONObject("language").getString("name") == "en") {
            return entry.getString("genus")
        }
    }
    return null
}

fun parsePokemonSpeciesDetails(json: String): PokemonSpeciesDetails {
    val root = JSONObject(json)
    val groups = root.getJSONArray("egg_groups")

    val eggGrous = (0 until groups.length()).map { index ->
        groups.getJSONObject(index).getString("name")
    }

    return PokemonSpeciesDetails(
        genus = findEnglishGenus(root.getJSONArray("genera")),
        eggGroups = eggGrous,
        hatchCounter = if (root.isNull("hatch_counter")) {
            null
        } else {
            root.getInt("hatch_counter")
        },
        englishFlavorTextByVersion = root.optJSONArray("flavor_text_entries")
            ?.let { entries -> parseEnglishFlavorTextByVersion(entries) }
            .orEmpty(),
        genderRate = if (root.isNull("gender_rate")) null else root.getInt("gender_rate")
    )
}

private fun parseEnglishFlavorTextByVersion(entries: JSONArray): Map<String, String> {
    val textByVersion = mutableMapOf<String, String>()

    for (index in 0 until entries.length()) {
        val entry = entries.getJSONObject(index)
        val language = entry.getJSONObject("language").getString("name")
        if (language != "en") continue

        val version = entry.getJSONObject("version").getString("name")
        val text = entry.getString("flavor_text")
            .replace(Regex("\\s+"), " ")
            .trim()

        textByVersion[version] = text
    }

    return textByVersion
}

fun parsePokemonBaseStats(json: String): List<PokemonBaseStat> {
    val entries = JSONObject(json).getJSONArray("stats")

    return (0 until entries.length()).map { index ->
        val entry = entries.getJSONObject(index)
        PokemonBaseStat(
            name = entry.getJSONObject("stat").getString("name"),
            value = entry.getInt("base_stat")
        )
    }
}

fun parsePokemonLearnset(json: String): PokemonLearnset {
    val moves = JSONObject(json).getJSONArray("moves")
    val byGroup = mutableMapOf<String, MutableList<LevelUpMove>>()

    val levelUpByGroup = mutableMapOf<String, MutableList<LevelUpMove>>()
    val machinesByGroup = mutableMapOf<String, MutableSet<String>>()

    for (moveIndex in 0 until moves.length()) {
        val entry = moves.getJSONObject(moveIndex)
        val name = entry.getJSONObject("move").getString("name")
        val details = entry.getJSONArray("version_group_details")

        for (detailIndex in 0 until details.length()) {
            val detail = details.getJSONObject(detailIndex)
            val method = detail.getJSONObject("move_learn_method").getString("name")
            val group = detail.getJSONObject("version_group").getString("name")

            when (method) {
                "level-up" -> {
                    val level = detail.getInt("level_learned_at")
                    levelUpByGroup.getOrPut(group) { mutableListOf() }
                        .add(LevelUpMove(name, level))
                }
                "machine" -> {
                    machinesByGroup.getOrPut(group) { mutableSetOf() }.add(name)
                }
            }
        }
    }

    return PokemonLearnset(
        levelUpMovesByVersionGroup = levelUpByGroup.mapValues { (_, moves) ->
            moves.sortedBy { it.level }
        },
        machineMovesByVersionGroup = machinesByGroup.mapValues { (_, names) ->
            names.sorted()
        }
    )
}