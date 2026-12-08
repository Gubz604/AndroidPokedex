package com.gurvir.pokedex

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.gurvir.pokedex.ui.theme.PokedexTheme
import okio.IOException
import org.json.JSONException


private const val ARTWORK_BASE_URL =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork"

private enum class EntryGame(
    val generationLabel: String,
    val versionKey: String,
    val versionGroupKey: String,
    val gameTitle: String,
    val generationNumber: Int,
) {
    RED("Gen I", "red", "red-blue", "Pokémon Red", 1),
    GOLD("Gen II", "gold", "gold-silver", "Pokémon Gold", 2),
    EMERALD("Gen III", "emerald", "emerald", "Pokémon Emerald",3 ),
    PLATINUM("Gen IV", "platinum", "platinum", "Pokémon Platinum", 4),
    BLACK("Gen V", "black", "black-white", "Pokémon Black", 5)
}
@Composable
fun PokemonDetailScreen(
    pokemon: Pokemon,
    modifier: Modifier = Modifier,
    onPrevious: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    position: Int? = null,
    total: Int = 0,
    loadPokemonDetails: suspend (Int) -> PokemonDetails = ::fetchPokemonDetails,
    loadSpeciesDetails: suspend (Int) -> PokemonSpeciesDetails = ::fetchPokemonSpeciesDetails,
) {
    var selectedGame by rememberSaveable { mutableStateOf(EntryGame.BLACK) }
    val context = LocalContext.current
    val shareText = stringResource(
        R.string.pokemon_share_text,
        pokemon.displayNumber,
        pokemon.name,
        pokemon.types.joinToString(" / ")
    )

    var speciesDetails by remember(pokemon.id) { mutableStateOf<PokemonSpeciesDetails?>(null) }
    var speciesLoadFailed by remember(pokemon.id) { mutableStateOf(false) }
    var speciesAttempt by remember(pokemon.id) { mutableStateOf(0) }
    LaunchedEffect(pokemon.id, speciesAttempt) {
        speciesLoadFailed = false
        try {
            speciesDetails = loadSpeciesDetails(pokemon.id)
        } catch (error: IOException) {
            speciesLoadFailed = true
        } catch (error: JSONException) {
            speciesLoadFailed = true
        }
    }

    var pokemonDetails by remember(pokemon.id) {
        mutableStateOf<PokemonDetails?>(null)
    }
    var measurementLoadFailed by remember(pokemon.id) {
        mutableStateOf(false)
    }

    LaunchedEffect(pokemon.id) {
        try {
            pokemonDetails = loadPokemonDetails(pokemon.id)
        } catch (error: IOException) {
            measurementLoadFailed = true
        } catch (error: JSONException) {
            measurementLoadFailed = true
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = pokemon.displayNumber,
            style = MaterialTheme.typography.headlineLarge,
            fontSize = 52.sp
        )
        Text(
            text = pokemon.name,
            style = MaterialTheme.typography.headlineMedium
        )
        if (speciesLoadFailed) {
            Text(text = stringResource(R.string.species_details_unavailable))
            TextButton(onClick = { speciesAttempt++ }) {
                Text(text = stringResource(R.string.retry_species_details))
            }
        }
        speciesDetails?.genus.let { category ->
            if (category != null) {
                Text(text = category, style = MaterialTheme.typography.bodySmall)
            }
        }
        speciesDetails?.eggGroups?.takeIf { it.isNotEmpty() }?.let {groups ->
            val groupNames = groups.joinToString(" / ") { name ->
                name.replace('-', ' ').replaceFirstChar { it.uppercase() }
            }
            Text(text = stringResource(R.string.pokemon_egg_groups, groupNames))
        }
        speciesDetails?.hatchCounter?.let { counter ->
            Text(text = stringResource(R.string.pokemon_hatch_counter, counter))
        }
        speciesDetails?.genderRate?.let { rate ->
            when (rate) {
                -1 -> Text(text = stringResource(R.string.pokemon_genderless))
                in 0..8 -> {
                    val femalePercent = rate * 12.5
                    Text(
                        text = stringResource(
                            R.string.pokemon_gender_ratio,
                            femalePercent,
                            100.0 - femalePercent
                        )
                    )
                }
            }
        }
        Text(
            text = "Type: ${pokemon.types.joinToString(" / ")}",
            style = MaterialTheme.typography.headlineSmall
        )
        val current = pokemonDetails
        when {
            current != null -> {
                Text(text = stringResource(
                    R.string.pokemon_height,
                    current.measurements.heightMetres)
                )
                Text(text = stringResource(
                    R.string.pokemon_weight,
                    current.measurements.weightKilograms)
                )

                if (current.abilities.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.current_abilities),
                        style = MaterialTheme.typography.titleMedium
                    )

                    for (ability in current.abilities) {
                        val name = ability.name
                            .split('-')
                            .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() }}

                        Text(
                            text = if (ability.isHidden) {
                                stringResource(R.string.hidden_ability_format, name)
                            } else {
                                name
                            }
                        )
                    }
                }

                if (current.baseStats.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.current_base_stats),
                        style = MaterialTheme.typography.titleMedium
                    )

                    for (stat in current.baseStats) {
                        val label = when (stat.name) {
                            "hp" -> "HP"
                            else -> stat.name.split('-').joinToString(" ") { word ->
                                word.replaceFirstChar { it.uppercase() }
                            }
                        }

                        Text(text = stringResource(R.string.base_stat_row, label, stat.value))
                    }
                    Text(
                        text = stringResource(R.string.base_stat_total, current.baseStatTotal),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
            measurementLoadFailed -> Text(
                text = stringResource(R.string.measurements_unavailable)
            )
            else -> Text(text = stringResource(R.string.measurements_loading))
        }
        pokemon.generation?.let { generation ->
            Text(
                stringResource(
                    R.string.pokemon_generation,
                    generation.numeral
                )
            )
        }
        if (position != null) {
            Text(
                text = stringResource(
                    R.string.pokemon_browse_position,
                    position,
                    total
                ),
                style = MaterialTheme.typography.headlineSmall
            )
        }
        AsyncImage(
            model = "$ARTWORK_BASE_URL/${pokemon.id}.png",
            contentDescription = stringResource(R.string.pokemon_artwork, pokemon.name),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentScale = ContentScale.Fit
        )

        speciesDetails?.let { details ->
            Text(
                text = stringResource(R.string.pokedex_entry_for_game, selectedGame.gameTitle),
                style = MaterialTheme.typography.titleMedium
            )

            LazyRow(
                modifier = Modifier.testTag("generationSelector"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(EntryGame.entries.toList()) { game ->
                    FilterChip(
                        selected = selectedGame == game,
                        onClick = { selectedGame = game },
                        label = { Text(game.generationLabel) }
                    )
                }
            }
            val debut = pokemon.generation

            if (debut != null && selectedGame.generationNumber < debut.number) {
                Text(
                    text = stringResource(
                        R.string.pokemon_not_yet_introduced,
                        pokemon.name,
                        debut.numeral
                    )
                )
            } else {

                val entry = details.englishFlavorTextByVersion[selectedGame.versionKey]
                Text(text = entry ?: stringResource(R.string.no_english_pokedex_entry))

                pokemonDetails?.let { details ->
                    val group = selectedGame.versionGroupKey
                    val moves = details.learnset.levelUpMovesByVersionGroup[group].orEmpty()
                    val machineMoves = details.learnset.machineMovesByVersionGroup[group].orEmpty()

                    Text(
                        text = stringResource(
                            R.string.level_up_moves_for_game,
                            selectedGame.gameTitle
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (moves.isEmpty()) {
                        Text(text = stringResource(R.string.no_level_up_moves))
                    } else {
                        for (move in moves) {
                            val name = move.name.split('-').joinToString(" ") { word ->
                                word.replaceFirstChar { it.uppercase() }
                            }
                            Text(
                                text = stringResource(
                                    R.string.level_up_move_row,
                                    move.level,
                                    name
                                )
                            )
                        }
                    }

                    Text(
                        text = stringResource(
                            R.string.machine_moves_for_game,
                            selectedGame.gameTitle
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (machineMoves.isEmpty()) {
                        Text(text = stringResource(R.string.no_machine_moves))
                    } else {
                        for (name in machineMoves) {
                            Text(text = formatMoveName(name))
                        }
                    }
                }
            }
        }
        Row {
            TextButton(
                enabled = onPrevious!= null,
                onClick = { onPrevious?.invoke() }
            ) {
                Text(stringResource(R.string.previous))
            }

            TextButton(
                enabled = onNext != null,
                onClick = { onNext?.invoke() }
            ) {
                Text(stringResource(R.string.next))
            }
        }
        TextButton(
            onClick = {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(sendIntent, null))
            }
        ) {
            Text(stringResource(R.string.share_pokemon))
        }
    }
}

private fun formatMoveName(name: String): String =
    name.split('-').joinToString(" ") { word ->
        word.replaceFirstChar { it.uppercase() }
    }

@Preview(showBackground = true)
@Composable
fun PokemonDetailScreenPreview() {
    PokedexTheme {
        PokemonDetailScreen(
            pokemon = Pokemon(2, "Ivysaur", listOf("Grass", "Poison")),
            loadPokemonDetails = {
                PokemonDetails(
                    measurements = PokemonMeasurements(7, 69),
                    abilities = listOf(
                        PokemonAbility(name = "overgrow", slot = 1, isHidden = false),
                        PokemonAbility(name = "chlorophyll", slot = 3, isHidden = true)
                    )
                )
            }
        )
    }
}