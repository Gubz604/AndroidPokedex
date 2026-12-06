package com.gurvir.pokedex

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.json.JSONException
import java.io.IOException

@Composable
fun PokedexApp(modifier: Modifier = Modifier) {
    val localPokemon = LocalPokemonRepository.getPokemon()
    var pikachu by remember { mutableStateOf<Pokemon?>(null) }
    var loadMessage by remember { mutableStateOf("Loading Pikachu...") }

    LaunchedEffect(Unit) {
        try {
            pikachu = fetchPokemon(25)
            loadMessage = ""
        } catch (error: IOException) {
            loadMessage = "Couldn’t load Pikachu. You can still browse the local entries."
        } catch (error: JSONException) {
            loadMessage = "PokéAPI returned unreadable Pokémon data."
        }
    }

    Column(modifier = modifier) {
        if (loadMessage.isNotEmpty()) {
            Text(loadMessage)
        }

        PokedexHomeScreen(pokemonList = localPokemon + listOfNotNull(pikachu))
    }
}