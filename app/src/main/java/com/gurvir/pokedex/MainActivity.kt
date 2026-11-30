package com.gurvir.pokedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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
    Pokemon(id = 1, name = "Bulbasaur"),
    Pokemon(id = 2, name = "Ivysaur"),
    Pokemon(id = 3, name = "Venusaur"),
)


@Composable
fun PokedexHomeScreen(
    pokemonList: List<Pokemon>,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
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
            LazyColumn {
                items(visiblePokemon, key = { pokemon -> pokemon.id }) { pokemon ->
                    PokemonEntry(pokemon = pokemon)
                }
            }
        }
    }
}

@Composable
fun PokemonEntry(pokemon: Pokemon, modifier: Modifier = Modifier) {
    val number = pokemon.id.toString().padStart(3, '0')
    Text(text = "#$number ${pokemon.name}", modifier = modifier)
}


@Preview(showBackground = true)
@Composable
fun PokedexHomeScreenPreview() {
    PokedexTheme {
        PokedexHomeScreen(
            pokemonList = listOf(Pokemon(id = 25, name = "Pikachu"))
        )
    }
}