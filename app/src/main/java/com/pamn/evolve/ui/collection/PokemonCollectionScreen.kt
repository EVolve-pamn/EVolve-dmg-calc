package com.pamn.evolve.ui.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pamn.evolve.data.PokemonSpecies

@Composable
fun PokemonCollectionScreen(viewModel: PokemonCollectionViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Pokémon Collection", style = MaterialTheme.typography.headlineMedium)
            Text("${state.species.size} species saved", modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
            if (state.loading) {
                if (state.total == 0) CircularProgressIndicator()
                else LinearProgressIndicator(
                    progress = { state.completed.toFloat() / state.total.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(if (state.total == 0) "Connecting to PokéAPI…" else "Downloading ${state.completed} of ${state.total}")
            }
            state.error?.let { message ->
                Text("Error: $message", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp))
                if (state.species.isEmpty()) Text("No local catalog is available. Connect to the internet and try again.")
            }
            if (!state.loading) Button(onClick = viewModel::refresh) { Text("Update catalog") }
            if (state.species.isEmpty() && !state.loading && state.error == null) {
                Text("No species are saved yet. They will be loaded when the app starts.", modifier = Modifier.padding(top = 12.dp))
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) {
                items(state.species, key = PokemonSpecies::id) { pokemon -> SpeciesRow(pokemon) }
            }
        }
    }
}

@Composable
private fun SpeciesRow(pokemon: PokemonSpecies) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row {
            Text("#${pokemon.id} ${pokemon.name}", style = MaterialTheme.typography.titleMedium)
        }
        Text("Types: ${pokemon.types.joinToString().ifEmpty { "—" }}")
        Text("Abilities: ${pokemon.abilities.joinToString().ifEmpty { "—" }}")
        Text("Possible genders: ${pokemon.possibleGenders.joinToString().ifEmpty { "—" }}")
        Text("Moves: ${pokemon.moves.size} · Base stats: ${pokemon.baseStats.size}")
    }
}
