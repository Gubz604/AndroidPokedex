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
import androidx.compose.ui.res.stringResource
import org.json.JSONException
import java.io.IOException
import androidx.lifecycle.viewmodel.compose.viewModel


sealed interface PokemonLoadState {
    data class Loading(val completed: Int, val total: Int) : PokemonLoadState
    data class Success(val pokemon: List<Pokemon>) : PokemonLoadState
    data class Failure(val message: String) : PokemonLoadState
}
@Composable
fun PokedexApp(
    modifier: Modifier = Modifier,
    loadPokemon: suspend (Int) -> Pokemon = ::fetchPokemon
    ) {
    val localPokemon = LocalPokemonRepository.getPokemon()

    val model: PokedexViewModel = viewModel {
        PokedexViewModel(loadPokemon)
    }

    Column(modifier = modifier) {
        val state = model.loadState

        when (state) {
            is PokemonLoadState.Loading -> Text(
                stringResource(
                    R.string.pokemon_loading_progress,
                    state.completed,
                    state.total
                )
            )
            is PokemonLoadState.Success -> Unit
            is PokemonLoadState.Failure -> {
                Text(state.message)
                TextButton(onClick = model::retry) {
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