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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.rememberLazyListState
import com.gurvir.pokedex.ui.theme.PokedexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PokedexTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PokedexHomeScreen(
                        pokemonList = samplePokemon,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

private val samplePokemon = listOf(
    Pokemon(id = 1, name = "Bulbasaur", types = listOf("Grass", "Poison")),
    Pokemon(id = 2, name = "Ivysaur", types = listOf("Grass", "Poison")),
    Pokemon(id = 3, name = "Venusaur", types = listOf("Grass", "Poison")),
)

@Composable
fun PokedexHomeScreen(
    pokemonList: List<Pokemon>,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var expandedPokemonId by rememberSaveable { mutableStateOf<Int?>(null) }
    var detailPokemonId by rememberSaveable { mutableStateOf<Int?>(null) }
    val detailPokemon = pokemonList.firstOrNull { it.id == detailPokemonId }

    BackHandler(enabled = detailPokemon != null) {
        detailPokemonId = null
    }

    val listState = rememberLazyListState()

    if (detailPokemon != null) {
        PokemonDetailScreen(pokemon = detailPokemon, modifier = modifier)
        return
    }

    val visiblePokemon = pokemonList.filter { pokemon ->
        pokemon.name.contains(query, ignoreCase = true)
    }

    Column(modifier = modifier) {
        Text(text = "Pokedex")
        OutlinedTextField(
            value = query,
            onValueChange = { newText -> query = newText },
            label = { Text("Search Pokemon") },
            singleLine = true
        )
        if (visiblePokemon.isEmpty()) {
            Text(text = "No Pokémon found for $query")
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