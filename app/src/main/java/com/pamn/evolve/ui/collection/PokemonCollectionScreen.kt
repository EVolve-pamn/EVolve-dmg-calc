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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pamn.evolve.data.PokemonSpecies
import com.pamn.evolve.data.MoveEntry
import com.pamn.evolve.data.local.user.entity.PokemonEntity
import com.pamn.evolve.data.model.Gender
import com.pamn.evolve.data.model.Stats

@Composable
fun PokemonCollectionScreen(viewModel: PokemonCollectionViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showForm by rememberSaveable { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<PokemonEntity?>(null) }

    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text("Mi colección", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 20.dp))
                Text("${state.userPokemon.size} Pokémon guardados", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = {
                    viewModel.cancelEditing()
                    showForm = !showForm
                }, enabled = state.species.isNotEmpty()) {
                    Text(if (showForm) "Cerrar formulario" else "Añadir Pokémon")
                }
                if (state.species.isEmpty()) {
                    if (state.pokemonProgress.loading) CircularProgressIndicator()
                    state.pokemonProgress.error?.let { Text("No se pudo cargar el catálogo: $it", color = MaterialTheme.colorScheme.error) }
                }
                state.userPokemonError?.let { Text("Error leyendo la colección: $it", color = MaterialTheme.colorScheme.error) }
                state.deletePokemonError?.let { Text("Error al eliminar: $it", color = MaterialTheme.colorScheme.error) }
                state.duplicatePokemonError?.let { Text("Error al duplicar: $it", color = MaterialTheme.colorScheme.error) }
                if (state.loadingPokemonForEdit) CircularProgressIndicator()
                state.editPokemonLoadError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if ((showForm || state.editingPokemon != null) && state.species.isNotEmpty()) {
                    AddPokemonForm(
                        species = state.species,
                        abilities = state.abilities,
                        moves = state.moves,
                        natures = state.natures,
                        items = state.heldItems,
                        onAdd = { pokemon, moveIds -> viewModel.addPokemon(pokemon, moveIds) },
                        saving = state.savingPokemon,
                        error = state.savePokemonError,
                        initialData = state.editingPokemon,
                    )
                }
                Text("Pokémon guardados", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
            }
            if (state.userPokemon.isEmpty()) {
                item { Text("Todavía no has añadido ningún Pokémon.") }
            } else {
                items(state.userPokemon, key = PokemonEntity::id) { pokemon ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text(pokemon.nickname, style = MaterialTheme.typography.titleMedium)
                        Text("${state.species.firstOrNull { it.id == pokemon.speciesId }?.name ?: "Especie #${pokemon.speciesId}"} · Nivel ${pokemon.level}")
                        Text("${state.abilities.firstOrNull { it.id == pokemon.abilityId }?.name ?: "Habilidad #${pokemon.abilityId}"} · ${state.natures.firstOrNull { it.id == pokemon.natureId }?.name ?: "Naturaleza #${pokemon.natureId}"}")
                        Button(onClick = {
                            showForm = false
                            viewModel.loadPokemonForEdit(pokemon.id)
                        }) { Text("Editar") }
                        Button(
                            onClick = { viewModel.duplicatePokemon(pokemon.id) },
                            enabled = state.duplicatingPokemonId == null,
                        ) { Text(if (state.duplicatingPokemonId == pokemon.id) "Duplicando…" else "Duplicar") }
                        Button(
                            onClick = { pendingDelete = pokemon },
                            enabled = state.deletingPokemonId == null,
                        ) { Text(if (state.deletingPokemonId == pokemon.id) "Eliminando…" else "Eliminar") }
                    }
                }
            }
        }
    }
    pendingDelete?.let { pokemon ->
        AlertDialog(
            onDismissRequest = { if (state.deletingPokemonId == null) pendingDelete = null },
            title = { Text("Eliminar Pokémon") },
            text = { Text("¿Quieres eliminar a ${pokemon.nickname}? También se quitará de los equipos y de la caja.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deletePokemon(pokemon.id)
                        pendingDelete = null
                    },
                    enabled = state.deletingPokemonId == null,
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }, enabled = state.deletingPokemonId == null) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun AddPokemonForm(
    species: List<PokemonSpecies>,
    abilities: List<com.pamn.evolve.data.AbilityEntry>,
    moves: List<MoveEntry>,
    natures: List<com.pamn.evolve.data.NatureEntry>,
    items: List<com.pamn.evolve.data.HeldItemEntry>,
    onAdd: (PokemonEntity, List<Int>) -> Unit,
    saving: Boolean,
    error: String?,
    initialData: com.pamn.evolve.data.repository.UserDataRepository.PokemonEditData?,
) {
    val initialPokemon = initialData?.pokemon
    var chosenSpeciesId by remember(initialData) { mutableStateOf<Int?>(initialPokemon?.speciesId) }
    val selectedSpecies = species.firstOrNull { it.id == chosenSpeciesId }
    val selectedAbilities = abilities.filter { it.name in selectedSpecies?.abilities.orEmpty() }
    val validGenders = selectedSpecies?.possibleGenders.orEmpty().mapNotNull { value ->
        when (value.lowercase()) {
            "male" -> Gender.Male
            "female" -> Gender.Female
            "genderless" -> Gender.NoGender
            else -> null
        }
    }.distinct()
    var nickname by remember(initialData) { mutableStateOf(initialPokemon?.nickname.orEmpty()) }
    var level by remember(initialData) { mutableStateOf(initialPokemon?.level?.toString() ?: "50") }
    var abilityId by remember(initialData) { mutableStateOf(initialPokemon?.abilityId) }
    var natureId by remember(initialData) { mutableStateOf(initialPokemon?.natureId) }
    var itemId by remember(initialData) { mutableStateOf(initialPokemon?.itemId) }
    var gender by remember(initialData) { mutableStateOf(initialPokemon?.gender) }
    var moveIds by remember(initialData) { mutableStateOf(initialData?.moveIds.orEmpty().toSet()) }
    var ivs by remember(initialData) { mutableStateOf(initialPokemon?.ivs ?: Stats(31, 31, 31, 31, 31, 31)) }
    var evs by remember(initialData) { mutableStateOf(initialPokemon?.evs ?: Stats()) }
    val ivValues = listOf(ivs.hp, ivs.atk, ivs.def, ivs.spa, ivs.spd, ivs.spe)
    val evValues = listOf(evs.hp, evs.atk, evs.def, evs.spa, evs.spd, evs.spe)
    val evTotal = evValues.sum()
    val statsAreValid = ivValues.all { it in 0..31 } && evValues.all { it in 0..252 } && evTotal <= 510

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(if (initialPokemon == null) "Nuevo Pokémon" else "Editar Pokémon", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(nickname, { nickname = it }, label = { Text("Apodo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Text("Si lo dejas vacío, usaremos el nombre de la especie.", style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(level, { level = it.filter(Char::isDigit).take(3) }, label = { Text("Nivel (1–100)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        ChoiceMenu("Especie", selectedSpecies?.let { "${it.name} (#${it.id})" }, species.map { it.name to it.id }) { id ->
            chosenSpeciesId = id
            abilityId = abilities.firstOrNull { ability ->
                ability.name in species.firstOrNull { it.id == id }?.abilities.orEmpty()
            }?.id
            natureId = natures.firstOrNull {
                it.name.equals("Serious", ignoreCase = true) || it.name.equals("Seria", ignoreCase = true)
            }?.id
            gender = species.firstOrNull { it.id == id }?.possibleGenders.orEmpty().mapNotNull { value ->
                when (value.lowercase()) {
                    "male" -> Gender.Male
                    "female" -> Gender.Female
                    "genderless" -> Gender.NoGender
                    else -> null
                }
            }.distinct().randomOrNull()
            moveIds = emptySet()
        }
        if (selectedSpecies != null) {
            ChoiceMenu("Habilidad", selectedAbilities.firstOrNull { it.id == abilityId }?.name, selectedAbilities.map { it.name to it.id }) { abilityId = it }
            ChoiceMenu("Naturaleza", natures.firstOrNull { it.id == natureId }?.name, natures.map { it.name to it.id }) { natureId = it }
            ChoiceMenu("Objeto (opcional)", items.firstOrNull { it.id == itemId }?.name ?: if (itemId == null) "Ninguno" else null,
                listOf("Ninguno" to 0) + items.map { it.name to it.id }) { itemId = it.takeIf { value -> value != 0 } }
            ChoiceMenu("Género", gender?.name, validGenders.map { it.name to it.ordinal }) { gender = Gender.entries.getOrNull(it) }
            Text("Movimientos (elige de 1 a 4)", style = MaterialTheme.typography.titleSmall)
            selectedSpecies.moves.forEach { moveName ->
                val move = moves.firstOrNull { it.name == moveName } ?: return@forEach
                val id = move.id
                val selected = moveIds.contains(id)
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = selected, onCheckedChange = {
                        moveIds = if (selected) moveIds - id else if (moveIds.size < 4) moveIds + id else moveIds
                    })
                    Text(move.name)
                }
            }
            Text("IVs (0–31)", style = MaterialTheme.typography.titleSmall)
            StatsFields(ivs, maxValue = 31, onChange = { ivs = it })
            Text("EVs (0–252; total: $evTotal/510)", style = MaterialTheme.typography.titleSmall)
            StatsFields(evs, maxValue = 252, onChange = { evs = it })
            if (evTotal > 510) Text("La suma de EVs no puede superar 510.", color = MaterialTheme.colorScheme.error)
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            enabled = !saving && selectedSpecies != null && level.toIntOrNull()?.let { it in 1..100 } == true &&
                abilityId != null && natureId != null && gender != null && moveIds.size in 1..4 && statsAreValid,
            onClick = {
                val selected = checkNotNull(selectedSpecies)
                val selectedGender = checkNotNull(gender)
                onAdd(
                    PokemonEntity(
                        id = initialPokemon?.id ?: 0,
                        nickname = nickname.trim().ifBlank { selected.name }, level = level.toInt(), speciesId = selected.id,
                        abilityId = checkNotNull(abilityId), itemId = itemId, natureId = checkNotNull(natureId),
                        gender = selectedGender, ivs = ivs, evs = evs,
                    ),
                    moveIds.toList(),
                )
                nickname = ""
            },
        ) { Text(if (saving) "Guardando…" else if (initialPokemon == null) "Guardar Pokémon" else "Guardar cambios") }
    }
}

@Composable
private fun StatsFields(stats: Stats, maxValue: Int, onChange: (Stats) -> Unit) {
    val values = listOf(stats.hp, stats.atk, stats.def, stats.spa, stats.spd, stats.spe)
    val labels = listOf("PS", "Ataque", "Defensa", "At. Esp.", "Def. Esp.", "Velocidad")
    values.indices.chunked(2).forEach { rowIndices ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            rowIndices.forEach { index ->
                OutlinedTextField(
                    value = values[index].toString(),
                    onValueChange = { input ->
                        val value = input.filter(Char::isDigit).toIntOrNull() ?: 0
                        val updated = values.toMutableList().also { it[index] = value }
                        onChange(Stats(updated[0], updated[1], updated[2], updated[3], updated[4], updated[5]))
                    },
                    label = { Text(labels[index]) },
                    supportingText = { Text("0–$maxValue") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ChoiceMenu(label: String, selectedLabel: String?, choices: List<Pair<String, Int>>, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Button(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$label: ${selectedLabel ?: "Seleccionar"}")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            choices.forEach { (name, id) ->
                DropdownMenuItem(text = { Text(name) }, onClick = { onSelect(id); expanded = false })
            }
        }
    }
}
