package com.gurvir.pokedex

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gurvir.pokedex.ui.theme.PokedexTheme
import kotlin.collections.contains

private enum class PokemonSortOrder {
    NUMBER,
    NAME
}
// Gen 5 animated battle sprites
//private const val SPRITE_BASE_URL =
//    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/versions/generation-v/black-white/animated"

private const val SPRITE_BASE_URL =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/versions/generation-v/icons"

@Composable
fun PokedexHomeScreen(
    pokemonList: List<Pokemon>,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var expandedPokemonId by rememberSaveable { mutableStateOf<Int?>(null) }
    var detailPokemonId by rememberSaveable { mutableStateOf<Int?>(null) }
    val detailPokemon = pokemonList.firstOrNull { it.id == detailPokemonId }
    var sortOrder by rememberSaveable { mutableStateOf(PokemonSortOrder.NUMBER) }
    var selectedType by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedGeneration by rememberSaveable { mutableStateOf<PokemonGeneration?>(null) }
    val availableTypes = pokemonList.flatMap { it.types }.distinct().sorted()
    val focusManager = LocalFocusManager.current

    BackHandler(enabled = detailPokemon != null) {
        detailPokemonId = null
    }

    val listState = rememberLazyListState()

    val matches = pokemonList.filter { pokemon ->
        val matchesType = selectedType == null || selectedType in pokemon.types
        val matchesGeneration =
            selectedGeneration == null || pokemon.generation == selectedGeneration
        pokemon.matchesQuery(query) && matchesType && matchesGeneration
    }

    val visiblePokemon = when (sortOrder) {
        PokemonSortOrder.NUMBER -> matches.sortedBy { it.id }
        PokemonSortOrder.NAME -> matches.sortedBy { it.name.lowercase() }
    }

    if (detailPokemon != null) {
        val index = visiblePokemon.indexOfFirst { it.id == detailPokemonId }
        val previous = visiblePokemon.getOrNull(index - 1)
        val next = if (index >= 0) visiblePokemon.getOrNull(index + 1) else null

        PokemonDetailScreen(
            pokemon = detailPokemon,
            modifier = modifier,
            onPrevious = previous?.let { neighbor ->
                { detailPokemonId = neighbor.id }
            },
            onNext = next?.let { neighbor ->
                { detailPokemonId = neighbor.id }
            },
            position = if (index >= 0) index + 1 else null,
            total = visiblePokemon.size,
        )
        return
    }

    val hasActiveFilters = query.isNotEmpty() || selectedType != null || selectedGeneration != null

    Column(modifier = modifier) {
        Text(text = stringResource(R.string.pokedex_title))
        OutlinedTextField(
            value = query,
            onValueChange = { newText -> query = newText },
            label = { Text(stringResource(R.string.search_pokemon_label)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            )
        )
        TextButton(
            onClick = {
                sortOrder = when(sortOrder) {
                    PokemonSortOrder.NUMBER -> PokemonSortOrder.NAME
                    PokemonSortOrder.NAME -> PokemonSortOrder.NUMBER
                }
            }
        ) {

            val sortLabelId = when (sortOrder) {
                PokemonSortOrder.NUMBER -> R.string.sort_by_number
                PokemonSortOrder.NAME -> R.string.sort_by_name
            }
            Text(stringResource(sortLabelId))
        }
        LazyRow {
            item {
                FilterChip(
                    selected = selectedGeneration == null,
                    onClick = { selectedGeneration = null },
                    label = { Text(stringResource(R.string.filter_all_generations)) }
                )
            }

            items(PokemonGeneration.entries) { generation ->
                FilterChip(
                    selected = selectedGeneration == generation,
                    onClick = { selectedGeneration = generation },
                    label = { Text(generation.name) }
                )
            }
        }
        LazyRow {
            item {
                FilterChip(
                    selected = selectedType == null,
                    onClick = { selectedType = null },
                    label = { Text(stringResource(R.string.filter_all_types)) }
                )
            }

            items(availableTypes) { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(type) }
                )
            }
        }
        if (hasActiveFilters) {
            TextButton(
                onClick = {
                    query = ""
                    selectedType = null
                    selectedGeneration = null
                }
            ) {
                Text(stringResource(R.string.clear_filters))
            }
        }
        Text(
            text = stringResource(
                R.string.pokemon_result_count,
                visiblePokemon.size,
                pokemonList.size
            ),
            style = MaterialTheme.typography.bodySmall
        )
        if (visiblePokemon.isEmpty()) {
            Text(text = stringResource(R.string.no_filter_matches))
        } else {
            LazyColumn(state = listState) {
                items(visiblePokemon, key = { pokemon -> pokemon.id }) { pokemon ->
                    val isExpanded = expandedPokemonId == pokemon.id

                    PokemonEntry(
                        pokemon = pokemon,
                        isExpanded = isExpanded,
                        onViewDetails = { detailPokemonId = pokemon.id },
                        onClick = {
                            expandedPokemonId = if (isExpanded) null else pokemon.id
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PokemonEntry(
    pokemon: Pokemon,
    isExpanded: Boolean,
    onClick: () -> Unit,
    onViewDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick).padding(12.dp)
    ) {
        Text(text = "${pokemon.displayNumber} ${pokemon.name}")
        if (isExpanded) {
            AsyncImage(
                model = "$SPRITE_BASE_URL/${pokemon.id}.png",
                contentDescription = stringResource(R.string.pokemon_sprite, pokemon.name),
                modifier = Modifier.size(96.dp),
                filterQuality = FilterQuality.High
            )
            Text(text = "Type: ${pokemon.types.joinToString(" / ")}")
            TextButton(onClick = onViewDetails) {
                Text("View Details")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PokedexHomeScreenPreview() {
    PokedexTheme {
        PokedexHomeScreen(
            pokemonList = listOf(Pokemon(id = 25, name = "Pikachu", types = listOf("Electric")))
        )
    }
}
