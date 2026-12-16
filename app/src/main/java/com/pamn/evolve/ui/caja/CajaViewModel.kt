package com.pamn.evolve.ui.caja

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pamn.evolve.data.AbilityEntry
import com.pamn.evolve.data.HeldItemEntry
import com.pamn.evolve.data.MoveEntry
import com.pamn.evolve.data.NatureEntry
import com.pamn.evolve.data.PokemonSpecies
import com.pamn.evolve.data.local.user.entity.PokemonEntity
import com.pamn.evolve.data.model.Gender
import com.pamn.evolve.data.model.Stats
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.tools.PokePasteParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CajaViewModel(
    private val userRepository: UserDataRepository? = null,
    private val catalogRepository: CatalogRoomRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(CajaUiState())
    val uiState: StateFlow<CajaUiState> = _uiState.asStateFlow()

    private var speciesCache: List<PokemonSpecies> = emptyList()
    private var abilitiesCache: List<AbilityEntry> = emptyList()
    private var movesCache: List<MoveEntry> = emptyList()
    private var itemsCache: List<HeldItemEntry> = emptyList()
    private var naturesCache: List<NatureEntry> = emptyList()
    private var userPokemonCache: List<PokemonEntity> = emptyList()
    private var moveIdsCache: Map<Int, List<Int>> = emptyMap()
    private var boxPokemonOrder: List<Int> = emptyList()
    private var hasObservedUserPokemon = false

    init {
        if (userRepository != null && catalogRepository != null) {
            initRoomData()
        }
    }

    private fun initRoomData() {
        val catRepo = requireNotNull(catalogRepository)
        val userRepo = requireNotNull(userRepository)

        // Check if catalog in Room is complete
        viewModelScope.launch(Dispatchers.IO) {
            val isComplete = catRepo.isCatalogComplete()
            _uiState.update { it.copy(isCatalogReady = isComplete, syncProgress = if (isComplete) 1f else it.syncProgress) }
            if (!isComplete) {
                syncCatalogIfNeeded()
            }
        }

        // Observe Catalog
        viewModelScope.launch {
            combine(
                catRepo.observeSpecies(),
                catRepo.observeAbilities(),
                catRepo.observeMoves(),
                catRepo.observeItems(),
                catRepo.observeNatures()
            ) { species, abilities, moves, items, natures ->
                speciesCache = species
                abilitiesCache = abilities
                movesCache = moves
                itemsCache = items
                naturesCache = natures

                val nationalPokedex = species.map {
                    it.toPokemonCajaUiItem(abilities, natures, items, moves)
                }

                _uiState.update { current ->
                    current.copy(pokedexNacional = nationalPokedex)
                }
                refreshUserPokemonUi()
            }.collect {}
        }

        // Observe User Saved Box Pokemon
        viewModelScope.launch {
            combine(userRepo.observePokemon(), userRepo.observePokeBoxEntries()) { entities, boxEntries ->
                boxPokemonOrder = boxEntries.map { it.pokemonId }
                val orderById = boxPokemonOrder.withIndex().associate { it.value to it.index }
                entities.sortedBy { orderById[it.id] ?: Int.MAX_VALUE }
            }.collect { entities ->
                hasObservedUserPokemon = true
                userPokemonCache = entities
                val newMoveIdsMap = mutableMapOf<Int, List<Int>>()
                for (entity in entities) {
                    val editData = userRepo.getPokemonForEdit(entity.id)
                    if (editData != null) {
                        newMoveIdsMap[entity.id] = editData.moveIds
                    }
                }
                moveIdsCache = newMoveIdsMap
                refreshUserPokemonUi()
            }
        }
    }

    fun syncCatalogIfNeeded(force: Boolean = false) {
        val catRepo = catalogRepository ?: return
        if (_uiState.value.isSyncing) return

        _uiState.update { it.copy(isSyncing = true, syncErrorMessage = null) }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val initialSaved = catRepo.currentCatalogCount()
                if (initialSaved > 0) {
                    val initialRatio = (initialSaved / 2350f).coerceIn(0f, 0.90f)
                    _uiState.update { current ->
                        current.copy(syncProgress = maxOf(current.syncProgress, initialRatio))
                    }
                }

                catRepo.synchronizeIfNeeded { completed, total ->
                    val rawProgress = if (total > 0) (completed.toFloat() / total.toFloat()).coerceIn(0f, 0.99f) else 0f
                    _uiState.update { current ->
                        current.copy(
                            isSyncing = true,
                            syncCompleted = completed,
                            syncTotal = total,
                            syncProgress = maxOf(current.syncProgress, rawProgress)
                        )
                    }
                }
                val isComplete = catRepo.isCatalogComplete()
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        syncErrorMessage = null,
                        syncProgress = if (isComplete) 1f else it.syncProgress,
                        isCatalogReady = isComplete
                    )
                }
            } catch (e: Exception) {
                Log.e("CatalogSync", "Error en la sincronización del catálogo", e)
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        syncErrorMessage = e.localizedMessage ?: "Error de red al sincronizar la Pokédex"
                    )
                }
            }
        }
    }

    private fun refreshUserPokemonUi() {
        if (userRepository == null) return

        val mappedBoxList = userPokemonCache.map { entity ->
            val moveIds = moveIdsCache[entity.id] ?: emptyList()
            entity.toPokemonCajaUiItem(
                speciesList = speciesCache,
                abilitiesList = abilitiesCache,
                naturesList = naturesCache,
                itemsList = itemsCache,
                movesList = movesCache,
                moveIds = moveIds
            )
        }

        val isCatalogLoaded = speciesCache.isNotEmpty() && movesCache.isNotEmpty()
        val isReady = isCatalogLoaded && hasObservedUserPokemon

        _uiState.update { current ->
            val updatedSelected = if (current.pokemonSeleccionado != null) {
                mappedBoxList.find { it.id == current.pokemonSeleccionado.id } ?: mappedBoxList.firstOrNull()
            } else {
                mappedBoxList.firstOrNull()
            }
            current.copy(
                pokemonList = mappedBoxList,
                pokemonSeleccionado = updatedSelected,
                contador = mappedBoxList.size,
                isLoading = !isReady
            )
        }
    }

    val pokedexFiltrada: List<PokemonCajaUiItem>
        get() {
            val state = _uiState.value
            val query = state.textoBusqueda.trim().lowercase()
            if (query.isEmpty()) return state.pokedexNacional
            return state.pokedexNacional.filter { pokemon ->
                when (state.filtroSeleccionado) {
                    FiltroBusqueda.NOMBRE -> pokemon.nombre.lowercase().contains(query) || pokemon.apodo.lowercase().contains(query)
                    FiltroBusqueda.TIPO -> pokemon.tipos.any { it.nombre.lowercase().contains(query) }
                    FiltroBusqueda.HABILIDAD -> pokemon.habilidad.lowercase().contains(query)
                    FiltroBusqueda.MOVIMIENTO -> pokemon.movimientos.any { it.nombre.lowercase().contains(query) }
                }
            }
        }

    fun seleccionarPokemon(id: Int) {
        val selected = _uiState.value.pokemonList.find { it.id == id }
        _uiState.update {
            it.copy(pokemonSeleccionado = selected)
        }
    }

    fun reordenarPokemon(sourceId: Int, targetId: Int) {
        val userRepo = userRepository ?: return
        val currentIds = _uiState.value.pokemonList.map { it.id }
        val sourceIndex = currentIds.indexOf(sourceId)
        val targetIndex = currentIds.indexOf(targetId)
        if (sourceIndex < 0 || targetIndex < 0 || sourceIndex == targetIndex) return

        val reordered = currentIds.toMutableList().apply {
            removeAt(sourceIndex)
            val insertionIndex = if (sourceIndex < targetIndex) targetIndex - 1 else targetIndex
            add(insertionIndex, sourceId)
        }
        viewModelScope.launch {
            try {
                userRepo.reorderPokeBox(reordered)
            } catch (exception: Exception) {
                exception.printStackTrace()
            }
        }
    }

    fun actualizarPokemon(pokemonEditado: PokemonCajaUiItem) {
        val userRepo = userRepository ?: return
        viewModelScope.launch {
            try {
                val currentEditData = userRepo.getPokemonForEdit(pokemonEditado.id)
                val currentMoveIds = currentEditData?.moveIds ?: pokemonEditado.moveIds

                val (entity, mappedMoveIds) = pokemonEditado.toPokemonEntity(
                    speciesList = speciesCache,
                    abilitiesList = abilitiesCache,
                    naturesList = naturesCache,
                    itemsList = itemsCache,
                    movesList = movesCache
                )

                val moveIdsToSave = if (mappedMoveIds.isNotEmpty()) mappedMoveIds else currentMoveIds

                userRepo.updatePokemon(entity, moveIdsToSave)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun onTextoBusquedaChanged(texto: String) {
        _uiState.update { it.copy(textoBusqueda = texto) }
    }

    fun onFiltroSelected(filtro: FiltroBusqueda) {
        _uiState.update { it.copy(filtroSeleccionado = filtro) }
    }

    fun setAnadirModalOpen(open: Boolean) {
        _uiState.update { it.copy(isAnadirModalOpen = open) }
    }

    fun setPokePasteModalOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                isPokePasteModalOpen = open,
                pokePasteResultText = null
            )
        }
    }

    fun importarPokePaste(rawText: String) {
        val userRepo = userRepository
        if (userRepo == null) {
            _uiState.update {
                it.copy(isPokePasteModalOpen = false, pokePasteResultText = "No se pudo importar: el almacenamiento no está disponible.")
            }
            return
        }

        viewModelScope.launch {
            val parsedPokemon = PokePasteParser.parseBlocks(rawText)
            if (parsedPokemon.isEmpty()) {
                _uiState.update {
                    it.copy(isPokePasteModalOpen = false, pokePasteResultText = "No se encontró ningún Pokémon válido en el texto pegado.")
                }
                return@launch
            }

            var importedCount = 0
            val failures = mutableListOf<String>()
            for (parsed in parsedPokemon) {
                try {
                    val (entity, moveIds) = PokePasteParser.toValidPokemonEntity(
                        parsed = parsed,
                        speciesList = speciesCache,
                        abilitiesList = abilitiesCache,
                        naturesList = naturesCache,
                        itemsList = itemsCache,
                        movesList = movesCache
                    ) ?: run {
                        failures += "${parsed.speciesName}: especie no encontrada"
                        continue
                    }
                    val newId = userRepo.savePokemon(entity, moveIds)
                    userRepo.addPokemonToBox(newId)
                    importedCount++
                } catch (exception: Exception) {
                    failures += "${parsed.speciesName}: ${exception.message ?: "error al guardar"}"
                }
            }

            val result = buildString {
                append("Pokémon importados: $importedCount de ${parsedPokemon.size}.")
                if (failures.isNotEmpty()) {
                    append("\n\nNo se pudieron importar:\n")
                    append(failures.joinToString("\n"))
                }
            }
            _uiState.update { it.copy(isPokePasteModalOpen = false, pokePasteResultText = result) }
        }
    }

    fun anadirPokemonACaja(especie: PokemonCajaUiItem) {
        val userRepo = userRepository ?: return
        viewModelScope.launch {
            try {
                val species = speciesCache.find { it.id == especie.speciesId || it.id == especie.id }
                    ?: return@launch

                val defaultAbilityName = species.abilities.firstOrNull() ?: especie.habilidad
                val abilityId = abilitiesCache.find { it.name.equals(defaultAbilityName, ignoreCase = true) }?.id
                    ?: abilitiesCache.find { it.name in species.abilities }?.id
                    ?: 1

                val natureId = naturesCache.firstOrNull()?.id ?: 1

                val genderEnum = when {
                    species.possibleGenders.any { it.equals("Male", ignoreCase = true) || it.equals("Macho", ignoreCase = true) } -> Gender.Male
                    species.possibleGenders.any { it.equals("Female", ignoreCase = true) || it.equals("Hembra", ignoreCase = true) } -> Gender.Female
                    else -> Gender.NoGender
                }

                val learnsetMoveNames = species.moves
                val validMoveIds = learnsetMoveNames.mapNotNull { name ->
                    movesCache.find { it.name.equals(name, ignoreCase = true) }?.id
                }.distinct().take(4)

                val defaultMoveIds = if (validMoveIds.isNotEmpty()) validMoveIds else {
                    movesCache.take(1).map { it.id }
                }

                val newPokemon = PokemonEntity(
                    id = 0,
                    nickname = species.name,
                    level = 50,
                    speciesId = species.id,
                    abilityId = abilityId,
                    itemId = null,
                    natureId = natureId,
                    gender = genderEnum,
                    ivs = Stats(31, 31, 31, 31, 31, 31),
                    evs = Stats(0, 0, 0, 0, 0, 0)
                )

                val savedId = userRepo.savePokemon(newPokemon, defaultMoveIds)
                userRepo.addPokemonToBox(savedId)
                _uiState.update { it.copy(isAnadirModalOpen = false) }
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(isAnadirModalOpen = false) }
            }
        }
    }

    fun eliminarPokemon(pokemonId: Int) {
        val userRepo = userRepository ?: return
        viewModelScope.launch {
            try {
                userRepo.deletePokemon(pokemonId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun duplicarPokemon(pokemonId: Int) {
        val userRepo = userRepository ?: return
        viewModelScope.launch {
            try {
                val newId = userRepo.duplicatePokemon(pokemonId)
                userRepo.addPokemonToBox(newId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    companion object {
        fun provideFactory(
            userRepository: UserDataRepository,
            catalogRepository: CatalogRoomRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CajaViewModel(userRepository, catalogRepository) as T
            }
        }
    }
}
