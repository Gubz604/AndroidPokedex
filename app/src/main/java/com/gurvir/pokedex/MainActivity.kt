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
import com.gurvir.pokedex.ui.theme.PokedexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PokedexTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PokedexHomeScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun PokedexHomeScreen(modifier: Modifier = Modifier) {
    val pokemonList = listOf(
        Pokemon(id = 1, name = "Bulbasaur"),
        Pokemon(id = 2, name = "Ivysaur"),
        Pokemon(id = 3, name = "Venasaur"),
    )

    Column(modifier = modifier) {
        Text(text = "Pokedex")
        for (pokemon in pokemonList) {
            PokemonEntry(pokemon = pokemon)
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
        PokedexHomeScreen()
    }
}