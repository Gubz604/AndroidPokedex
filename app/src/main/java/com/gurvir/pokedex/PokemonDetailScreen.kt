package com.gurvir.pokedex

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.gurvir.pokedex.ui.theme.PokedexTheme


private const val ARTWORK_BASE_URL =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork"
@Composable
fun PokemonDetailScreen(
    pokemon: Pokemon,
    modifier: Modifier = Modifier,
    onPrevious: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    position: Int? = null,
    total: Int = 0,
) {
    val context = LocalContext.current
    val shareText = stringResource(
        R.string.pokemon_share_text,
        pokemon.displayNumber,
        pokemon.name,
        pokemon.types.joinToString(" / ")
    )

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = pokemon.displayNumber,
            style = MaterialTheme.typography.headlineLarge,
            fontSize = 52.sp
        )
        Text(
            text = pokemon.name,
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Type: ${pokemon.types.joinToString(" / ")}",
            style = MaterialTheme.typography.headlineSmall
        )
        pokemon.generation?.let { generation ->
            Text(
                stringResource(
                    R.string.pokemon_generation,
                    generation.numeral
                )
            )
        }
        if (position != null) {
            Text(
                text = stringResource(
                    R.string.pokemon_browse_position,
                    position,
                    total
                ),
                style = MaterialTheme.typography.headlineSmall
            )
        }
        AsyncImage(
            model = "$ARTWORK_BASE_URL/${pokemon.id}.png",
            contentDescription = stringResource(R.string.pokemon_artwork, pokemon.name),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentScale = ContentScale.Fit
        )
        Row {
            TextButton(
                enabled = onPrevious!= null,
                onClick = { onPrevious?.invoke() }
            ) {
                Text(stringResource(R.string.previous))
            }

            TextButton(
                enabled = onNext != null,
                onClick = { onNext?.invoke() }
            ) {
                Text(stringResource(R.string.next))
            }
        }
        TextButton(
            onClick = {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(sendIntent, null))
            }
        ) {
            Text(stringResource(R.string.share_pokemon))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PokemonDetailScreenPreview() {
    PokedexTheme {
        PokemonDetailScreen(
            pokemon = Pokemon(1, "Bulbasaur", listOf("Grass", "Poison"))
        )
    }
}