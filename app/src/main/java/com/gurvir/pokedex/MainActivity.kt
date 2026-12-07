package com.gurvir.pokedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.ui.platform.LocalFocusManager
import com.gurvir.pokedex.ui.theme.PokedexTheme
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction

private enum class PokemonSortOrder {
    NUMBER,
    NAME
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PokedexTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    PokedexHomeScreen(
//                        pokemonList = LocalPokemonRepository.getPokemon(),
//                        modifier = Modifier.padding(innerPadding)
//                    )
                    PokedexApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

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
    val availableTypes = pokemonList.flatMap { it.types }.distinct().sorted()
    val focusManager = LocalFocusManager.current

    BackHandler(enabled = detailPokemon != null) {
        detailPokemonId = null
    }

    val listState = rememberLazyListState()

    val matches = pokemonList.filter { pokemon ->
        val matchesType = selectedType == null || selectedType in pokemon.types
        pokemon.matchesQuery(query) && matchesType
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

    val hasActiveFilters = query.isNotEmpty() || selectedType != null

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
                }
            ) {
                Text(stringResource(R.string.clear_filters))
            }
        }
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
    val number = pokemon.id.toString().padStart(3, '0')


    Column(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick).padding(12.dp)
    ) {
        Text(text = "#$number ${pokemon.name}")
        if (isExpanded) {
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