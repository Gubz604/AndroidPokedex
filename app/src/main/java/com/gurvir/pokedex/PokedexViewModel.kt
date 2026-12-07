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

    private val pokemonIds = listOf(4, 7, 25)
    private val downloadedById = mutableMapOf<Int, Pokemon>()

    init {
        downloadPokemon()
    }

    fun retry() {
        if (loadState is PokemonLoadState.Failure) {
            downloadPokemon()
        }
    }

    private fun downloadPokemon() {
        loadState = PokemonLoadState.Loading
        viewModelScope.launch {
            try {
                val downloaded = pokemonIds.map { id ->
                    val saved = downloadedById[id]
                    if (saved != null) {
                        saved
                    } else {
                        val pokemon = loadPokemon(id)
                        downloadedById[id] = pokemon
                        pokemon
                    }
                }
                loadState = PokemonLoadState.Success(downloaded)
            } catch (error: IOException) {
                loadState = PokemonLoadState
                    .Failure("Couldn’t load all Pokemon. You can still browse the local entries.")
            } catch (error: JSONException) {
                loadState = PokemonLoadState
                    .Failure("PokéAPI returned unreadable Pokémon data.")
            }
        }
    }
}