package com.gurvir.pokedex

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.json.JSONException
import java.io.IOException

class PokedexViewModel(
    private val loadPokemon: suspend (Int) -> Pokemon
) : ViewModel() {

    var loadState by mutableStateOf<PokemonLoadState>(PokemonLoadState.Loading)
        private set

    init {
        downloadPikachu()
    }

    fun retry() {
        if (loadState is PokemonLoadState.Failure) {
            downloadPikachu()
        }
    }

    private fun downloadPikachu() {
        loadState = PokemonLoadState.Loading
        viewModelScope.launch {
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
    }
}