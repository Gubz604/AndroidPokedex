package com.gurvir.pokedex

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.json.JSONException
import java.io.IOException


private sealed interface PokemonLoadState {
    data object Loading : PokemonLoadState
    data class Success(val pokemon: Pokemon) : PokemonLoadState
    data class Failure(val message: String) : PokemonLoadState
}
@Composable
fun PokedexApp(
    modifier: Modifier = Modifier,
    loadPokemon: suspend (Int) -> Pokemon = ::fetchPokemon
    ) {
    val localPokemon = LocalPokemonRepository.getPokemon()
    var attempt by remember { mutableStateOf(0) }

    var loadState by remember {
        mutableStateOf<PokemonLoadState>(PokemonLoadState.Loading)
    }

    LaunchedEffect(attempt) {
        loadState = PokemonLoadState.Loading
        try {
            loadState = PokemonLoadState.Success(loadPokemon(25))
        } catch (error: IOException) {
            loadState = PokemonLoadState
                .Failure("Couldn’t load Pikachu. You can still browse the local entries.")
        } catch (error: JSONException) {
            loadState = PokemonLoadState
                .Failure("PokéAPI returned unreadable Pokémon data.")
        }
    }

    Column(modifier = modifier) {
        val state = loadState

        when (state) {
            PokemonLoadState.Loading -> Text("Loading Pikachu...")
            is PokemonLoadState.Success -> Unit
            is PokemonLoadState.Failure -> {
                Text(state.message)
                TextButton(onClick = {
                    loadState = PokemonLoadState.Loading
                    attempt++
                }) {
                    Text("Retry")
                }
            }
        }

        val visibleCatalog = if (state is PokemonLoadState.Success) {
            localPokemon + state.pokemon
        } else {
            localPokemon
        }

        PokedexHomeScreen(pokemonList = visibleCatalog)
    }
}