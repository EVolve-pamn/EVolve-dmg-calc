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
            Text("Colección Pokémon", style = MaterialTheme.typography.headlineMedium)
            Text("${state.species.size} especies guardadas", modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
            if (state.loading) {
                if (state.total == 0) CircularProgressIndicator()
                else LinearProgressIndicator(
                    progress = { state.completed.toFloat() / state.total.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(if (state.total == 0) "Consultando PokeAPI…" else "Descargando ${state.completed} de ${state.total}")
            }
            state.error?.let { message ->
                Text("Error: $message", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp))
                if (state.species.isEmpty()) Text("No hay catálogo local disponible. Conéctate a internet y vuelve a intentarlo.")
            }
            if (!state.loading) Button(onClick = viewModel::refresh) { Text("Actualizar catálogo") }
            if (state.species.isEmpty() && !state.loading && state.error == null) {
                Text("Todavía no hay especies guardadas. Se cargarán al iniciar la app.", modifier = Modifier.padding(top = 12.dp))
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
        Text("Tipos: ${pokemon.types.joinToString().ifEmpty { "—" }}")
        Text("Habilidades: ${pokemon.abilities.joinToString().ifEmpty { "—" }}")
        Text("Movimientos: ${pokemon.moves.size} · Estadísticas base: ${pokemon.baseStats.size}")
    }
}
