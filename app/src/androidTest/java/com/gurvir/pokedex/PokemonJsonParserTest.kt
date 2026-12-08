package com.gurvir.pokedex

import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull


class PokemonJsonParserTest {

    @Test
    fun parsesBulbasaurWithBothTypes() {
        val expected = Pokemon(1, "Bulbasaur", listOf("Grass", "Poison"))

        val json = """
            {
              "id": 1,
              "name": "bulbasaur",
              "types": [
                { "slot": 1, "type": { "name": "grass" } },
                { "slot": 2, "type": { "name": "poison" } }
              ]
            }
        """.trimIndent()

        assertEquals(expected, parsePokemon(json))
    }

    @Test
    fun parsesPokemonMeasurements() {
        val measurements = parsePokemonMeasurements("""{"height":7,"weight":69}""")

        assertEquals(0.7, measurements.heightMetres, 0.0001)
        assertEquals(6.9, measurements.weightKilograms, 0.0001)
    }

    @Test
    fun parsesBothEggGroupsWhenGenusIsMissing() {
        val json = """
        {
          "genera": [],
          "egg_groups": [{"name": "monster"}, {"name": "plant"}]
        }
    """.trimIndent()

        val details = parsePokemonSpeciesDetails(json)

        assertNull(details.genus)
        assertEquals(listOf("monster", "plant"), details.eggGroups)
    }

    @Test
    fun parsesHatchCounterFromSpeciesDetails() {
        val json = """{"genera": [], "egg_groups": [], "hatch_counter": 20}"""

        val details = parsePokemonSpeciesDetails(json)

        assertEquals(20, details.hatchCounter)
    }

    @Test
    fun collectsEnglishFlavorTextByVersionAndCleansLineBreaks() {
        val json = """
        {
          "genera": [],
          "egg_groups": [],
          "flavor_text_entries": [
            {"language":{"name":"en"}, "version":{"name":"emerald"}, "flavor_text":"Emerald entry."},
            {"language":{"name":"en"}, "version":{"name":"black"}, "flavor_text":"First\nline.\fSecond line."},
            {"language":{"name":"fr"}, "version":{"name":"black"}, "flavor_text":"Wrong language."}
          ]
        }
    """.trimIndent()

        val details = parsePokemonSpeciesDetails(json)

        assertEquals(
            mapOf(
                "emerald" to "Emerald entry.",
                "black" to "First line. Second line."
            ),
            details.englishFlavorTextByVersion
        )
    }

    @Test
    fun parsesAbilitiesInSlotOrderAndPreservesHiddenFlag() {
        val json = """
        {
          "abilities": [
            {"slot": 3, "is_hidden": true, "ability": {"name": "solar-power"}},
            {"slot": 1, "is_hidden": false, "ability": {"name": "blaze"}}
          ]
        }
    """.trimIndent()

        assertEquals(
            listOf(
                PokemonAbility(name = "blaze", slot = 1, isHidden = false),
                PokemonAbility(name = "solar-power", slot = 3, isHidden = true)
            ),
            parsePokemonAbilities(json)
        )
    }

    @Test
    fun parsesBaseStatValuesAndPreservesTheirNames() {
        val json = """
        {
          "stats": [
            {"base_stat": 45, "effort": 0, "stat": {"name": "hp"}},
            {"base_stat": 65, "effort": 1, "stat": {"name": "special-attack"}}
          ]
        }
    """.trimIndent()

        assertEquals(
            listOf(
                PokemonBaseStat("hp", 45),
                PokemonBaseStat("special-attack", 65)
            ),
            parsePokemonBaseStats(json)
        )
    }

    @Test
    fun groupsLevelUpMovesByGameAndSortsThemByLevel() {
        val json = """
        {
          "moves": [
            {
              "move": {"name": "growl"},
              "version_group_details": [
                {"move_learn_method":{"name":"machine"}, "version_group":{"name":"black-white"}, "level_learned_at":0},
                {"move_learn_method":{"name":"level-up"}, "version_group":{"name":"emerald"}, "level_learned_at":7}
              ]
            },
            {
              "move": {"name": "tackle"},
              "version_group_details": [
                {"move_learn_method":{"name":"level-up"}, "version_group":{"name":"emerald"}, "level_learned_at":1},
                {"move_learn_method":{"name":"level-up"}, "version_group":{"name":"black-white"}, "level_learned_at":3}
              ]
            }
          ]
        }
    """.trimIndent()

        val learnset = parsePokemonLearnset(json)

        assertEquals(
            mapOf(
                "emerald" to listOf(LevelUpMove("tackle", 1), LevelUpMove("growl", 7)),
                "black-white" to listOf(LevelUpMove("tackle", 3))
            ),
            learnset.levelUpMovesByVersionGroup
        )
        assertEquals(
            mapOf("black-white" to listOf("growl")),
            learnset.machineMovesByVersionGroup
        )
    }

    @Test
    fun distinguishesZeroGenderRateFromGenderlessAndMissing() {
        val zero = """{"genera":[],"egg_groups":[],"gender_rate":0}"""
        val genderless = """{"genera":[],"egg_groups":[],"gender_rate":-1}"""
        val missing = """{"genera":[],"egg_groups":[]}"""

        assertEquals(0, parsePokemonSpeciesDetails(zero).genderRate)
        assertEquals(-1, parsePokemonSpeciesDetails(genderless).genderRate)
        assertNull(parsePokemonSpeciesDetails(missing).genderRate)
    }
}