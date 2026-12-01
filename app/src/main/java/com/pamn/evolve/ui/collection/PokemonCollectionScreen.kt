package com.pamn.evolve.ui.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.pamn.evolve.data.CatalogProgress
import com.pamn.evolve.data.CatalogTab
import com.pamn.evolve.data.PokemonSpecies

@Composable
fun PokemonCollectionScreen(viewModel: PokemonCollectionViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tab = CatalogTab.entries[selectedTab]
    val progress = when (tab) {
        CatalogTab.POKEMON -> state.pokemonProgress
        CatalogTab.ABILITIES -> state.abilityProgress
        CatalogTab.MOVES -> state.moveProgress
        CatalogTab.ITEMS -> state.itemProgress
    }
    val count = when (tab) {
        CatalogTab.POKEMON -> state.species.size
        CatalogTab.ABILITIES -> state.abilities.size
        CatalogTab.MOVES -> state.moves.size
        CatalogTab.ITEMS -> state.heldItems.size
    }

    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Text("EVolve Catalog", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(16.dp))
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                CatalogTab.entries.forEachIndexed { index, catalogTab ->
                    Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(catalogTab.title) })
                }
            }
            Text("$count entries", modifier = Modifier.padding(start = 16.dp, top = 12.dp))
            CatalogStatus(progress = progress, onRefresh = { viewModel.refresh(tab) })
            if (count == 0 && !progress.loading && progress.error == null) {
                Text("No data is available yet.", modifier = Modifier.padding(16.dp))
            }
            when (tab) {
                CatalogTab.POKEMON -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    items(state.species, key = PokemonSpecies::id) { pokemon ->
                        SpeciesRow(pokemon)
                    }
                }
                CatalogTab.ABILITIES -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    items(state.abilities, key = { it.id }) { ability ->
                        CatalogRow(ability.name, "#${ability.id}", ability.effect)
                    }
                }
                CatalogTab.MOVES -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    items(state.moves, key = { it.id }) { move ->
                        CatalogRow(
                            move.name,
                            "#${move.id} · ${move.type} · ${move.damageCategory} · Power ${move.power ?: "—"} · Accuracy ${move.accuracy ?: "—"} · PP ${move.pp ?: "—"} · Priority ${move.priority}",
                            move.effect,
                        )
                    }
                }
                CatalogTab.ITEMS -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    items(state.heldItems, key = { it.id }) { item ->
                        CatalogRow(item.name, "#${item.id} · ${item.category}", item.effect)
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogStatus(progress: CatalogProgress, onRefresh: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        if (progress.loading) {
            if (progress.total == 0) CircularProgressIndicator(modifier = Modifier.height(32.dp))
            else LinearProgressIndicator(
                progress = { progress.completed.toFloat() / progress.total.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(if (progress.total == 0) "Connecting to PokéAPI…" else "Downloaded ${progress.completed} of ${progress.total}")
        } else {
            Button(onClick = onRefresh) { Text(if (progress.error == null) "Check for updates" else "Retry sync") }
        }
        progress.error?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }
        if (progress.error != null && progress.completed == 0) {
            Text("No cached data is available. Connect to the internet and retry.")
        }
    }
}

@Composable
private fun SpeciesRow(pokemon: PokemonSpecies) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row {
            Text("#${pokemon.id} ${pokemon.name}", style = MaterialTheme.typography.titleMedium)
            pokemon.boxSpriteUri?.let { spriteUri ->
                AsyncImage(
                    model = spriteUri, contentDescription = "${pokemon.name} animated fifth-generation icon",
                    modifier = Modifier.size(48.dp),
                )
            }
            pokemon.battleFrontSpriteUri?.let { spriteUri ->
                AsyncImage(
                    model = spriteUri, contentDescription = "${pokemon.name} animated Black and White front battle sprite",
                    modifier = Modifier.size(48.dp),
                )
            }
            pokemon.battleBackSpriteUri?.let { spriteUri ->
                AsyncImage(
                    model = spriteUri, contentDescription = "${pokemon.name} animated Black and White back battle sprite",
                    modifier = Modifier.size(48.dp),
                )
            }
        }
        Text("Types: ${pokemon.types.joinToString().ifEmpty { "—" }}")
        Text("Possible abilities: ${pokemon.abilities.joinToString().ifEmpty { "—" }}")
        Text("Possible genders: ${pokemon.possibleGenders.joinToString().ifEmpty { "—" }}")
        Text("${pokemon.moves.size} learnable moves · Base stats: ${pokemon.baseStats.entries.joinToString { "${it.key} ${it.value}" }}")
    }
}

@Composable
private fun CatalogRow(title: String, subtitle: String, effect: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(subtitle, style = MaterialTheme.typography.bodySmall)
        Text(effect.ifBlank { "No English effect description available." }, style = MaterialTheme.typography.bodyMedium)
    }
}
