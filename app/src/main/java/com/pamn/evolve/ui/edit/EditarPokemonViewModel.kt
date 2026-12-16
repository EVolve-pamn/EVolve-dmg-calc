package com.pamn.evolve.ui.edit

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
import com.pamn.evolve.ui.caja.MovimientoUi
import com.pamn.evolve.ui.caja.PokemonCajaUiItem
import com.pamn.evolve.ui.caja.parsePokemonTipo
import com.pamn.evolve.ui.tools.CalculatedStats
import com.pamn.evolve.ui.tools.DamageCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditarPokemonUiState(
    val pokemon: PokemonCajaUiItem? = null,
    val apodo: String = "",
    val nivelStr: String = "50",
    val genero: String = "Male",
    val habilidad: String = "",
    val naturaleza: String = "Adamant",
    val objeto: String? = null,
    val equippedMoveIds: List<Int> = emptyList(),
    val ivs: Stats = Stats(31, 31, 31, 31, 31, 31),
    val evs: Stats = Stats(0, 0, 0, 0, 0, 0),
    val calculatedStats: CalculatedStats = CalculatedStats(0, 0, 0, 0, 0, 0),
    val species: PokemonSpecies? = null,
    val catalogMoves: List<MoveEntry> = emptyList(),
    val catalogAbilities: List<AbilityEntry> = emptyList(),
    val catalogNatures: List<NatureEntry> = emptyList(),
    val catalogItems: List<HeldItemEntry> = emptyList(),
    val activeMoveSlotIndex: Int? = null,
    val moveSearchQuery: String = "",
    val isAbilityDropdownExpanded: Boolean = false,
    val isNatureDropdownExpanded: Boolean = false,
    val isItemDropdownExpanded: Boolean = false,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
) {
    val levelInt: Int
        get() = (nivelStr.toIntOrNull() ?: pokemon?.nivel ?: 50).coerceIn(1, 100)

    val totalEvs: Int
        get() = evs.hp + evs.atk + evs.def + evs.spa + evs.spd + evs.spe
}

class EditarPokemonViewModel(
    private val userRepository: UserDataRepository? = null,
    private val catalogRepository: CatalogRoomRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditarPokemonUiState())
    val uiState: StateFlow<EditarPokemonUiState> = _uiState.asStateFlow()

    private var initializedPokemonId: Int? = null

    fun inicializar(pokemon: PokemonCajaUiItem) {
        if (initializedPokemonId == pokemon.id && _uiState.value.pokemon != null) return
        initializedPokemonId = pokemon.id

        _uiState.update { current ->
            val initMoveIds = pokemon.moveIds.distinct().take(4)
            current.copy(
                pokemon = pokemon,
                apodo = pokemon.apodo,
                nivelStr = pokemon.nivel.toString(),
                genero = pokemon.genero,
                habilidad = pokemon.habilidad,
                naturaleza = pokemon.naturaleza,
                objeto = pokemon.item,
                equippedMoveIds = initMoveIds,
                ivs = pokemon.ivs,
                evs = pokemon.evs,
                isLoading = catalogRepository != null
            )
        }

        recalculateStats()
        loadCatalogAndUserData(pokemon)
    }

    fun cargarPokemon(pokemonId: Int) {
        // Optional helper method if pokemonId needs to be loaded directly
    }

    private fun loadCatalogAndUserData(pokemon: PokemonCajaUiItem) {
        val catRepo = catalogRepository ?: return
        viewModelScope.launch {
            try {
                combine(
                    catRepo.observeSpecies(),
                    catRepo.observeMoves(),
                    catRepo.observeAbilities(),
                    catRepo.observeNatures(),
                    catRepo.observeItems()
                ) { speciesList, movesList, abilitiesList, naturesList, itemsList ->
                    val foundSpecies = speciesList.find { it.id == pokemon.speciesId }

                    var abilityName = pokemon.habilidad
                    var moveIds = _uiState.value.equippedMoveIds
                    var currentEvs = pokemon.evs
                    var currentIvs = pokemon.ivs

                    if (userRepository != null) {
                        val editData = userRepository.getPokemonForEdit(pokemon.id)
                        if (editData != null) {
                            currentEvs = editData.pokemon.evs
                            currentIvs = editData.pokemon.ivs
                            val savedAbilityName = abilitiesList.find { it.id == editData.pokemon.abilityId }?.name
                            if (savedAbilityName != null) {
                                abilityName = savedAbilityName
                            }
                            if (editData.moveIds.isNotEmpty()) {
                                moveIds = editData.moveIds.distinct().take(4)
                            }
                        }
                    }

                    if (moveIds.isEmpty()) {
                        val resolvedIds = pokemon.movimientos.mapNotNull { uiMove ->
                            movesList.find { it.name.equals(uiMove.nombre, ignoreCase = true) }?.id
                        }.distinct().take(4)
                        if (resolvedIds.isNotEmpty()) {
                            moveIds = resolvedIds
                        }
                    }

                    if (moveIds.size < 4 && foundSpecies != null) {
                        val learnsetMoveIds = foundSpecies.moves.mapNotNull { moveName ->
                            movesList.find { it.name.equals(moveName, ignoreCase = true) }?.id
                        }.filter { it !in moveIds }
                        moveIds = (moveIds + learnsetMoveIds).distinct().take(4)
                    }

                    _uiState.update { current ->
                        current.copy(
                            species = foundSpecies,
                            catalogMoves = movesList,
                            catalogAbilities = abilitiesList,
                            catalogNatures = naturesList,
                            catalogItems = itemsList,
                            habilidad = if (current.habilidad.isBlank()) abilityName else current.habilidad,
                            equippedMoveIds = moveIds,
                            evs = currentEvs,
                            ivs = currentIvs,
                            isLoading = false
                        )
                    }
                    recalculateStats()
                }.collect {}
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
            }
        }
    }

    private fun recalculateStats() {
        _uiState.update { current ->
            val natureObj = current.catalogNatures.find { it.name.equals(current.naturaleza, ignoreCase = true) }
            val baseStatsMap = current.species?.baseStats ?: mapOf("hp" to 80, "attack" to 80, "defense" to 80, "special-attack" to 80, "special-defense" to 80, "speed" to 80)
            val stats = DamageCalculator.calculateStats(
                baseStats = baseStatsMap,
                level = current.levelInt,
                ivs = current.ivs,
                evs = current.evs,
                nature = natureObj
            )
            current.copy(calculatedStats = stats)
        }
    }

    fun actualizarMote(mote: String) {
        _uiState.update { it.copy(apodo = mote) }
    }

    fun actualizarNivel(nivel: Int) {
        _uiState.update {
            val clamped = nivel.coerceIn(1, 100)
            it.copy(nivelStr = clamped.toString())
        }
        recalculateStats()
    }

    fun actualizarNivelStr(nivelStr: String) {
        _uiState.update { it.copy(nivelStr = nivelStr) }
        recalculateStats()
    }

    fun actualizarGenero(genero: String) {
        _uiState.update { it.copy(genero = genero) }
    }

    fun actualizarNaturaleza(naturaleza: String) {
        _uiState.update { it.copy(naturaleza = naturaleza) }
        recalculateStats()
    }

    fun actualizarHabilidad(habilidad: String) {
        _uiState.update { it.copy(habilidad = habilidad) }
    }

    fun actualizarObjeto(objeto: String?) {
        _uiState.update { it.copy(objeto = objeto) }
    }

    fun actualizarMovimiento(slotIndex: Int, moveId: Int) {
        _uiState.update { current ->
            val updated = current.equippedMoveIds.toMutableList()
            if (slotIndex in 0 until updated.size) {
                updated[slotIndex] = moveId
            } else {
                while (updated.size <= slotIndex) {
                    updated.add(moveId)
                }
                updated[slotIndex] = moveId
            }
            current.copy(equippedMoveIds = updated.distinct().take(4))
        }
    }

    fun actualizarEv(stat: String, value: Int) {
        _uiState.update { current ->
            val currentEvs = current.evs
            val currentValForStat = when (stat.lowercase()) {
                "hp", "ps" -> currentEvs.hp
                "atk", "attack", "ataque" -> currentEvs.atk
                "def", "defense", "defensa" -> currentEvs.def
                "spa", "special-attack", "atq. esp", "atq esp" -> currentEvs.spa
                "spd", "special-defense", "def. esp", "def esp" -> currentEvs.spd
                "spe", "speed", "velocidad" -> currentEvs.spe
                else -> 0
            }
            val totalOthers = current.totalEvs - currentValForStat
            val maxAllowed = minOf(252, 510 - totalOthers)
            val clamped = value.coerceIn(0, maxAllowed)

            val newEvs = when (stat.lowercase()) {
                "hp", "ps" -> currentEvs.copy(hp = clamped)
                "atk", "attack", "ataque" -> currentEvs.copy(atk = clamped)
                "def", "defense", "defensa" -> currentEvs.copy(def = clamped)
                "spa", "special-attack", "atq. esp", "atq esp" -> currentEvs.copy(spa = clamped)
                "spd", "special-defense", "def. esp", "def esp" -> currentEvs.copy(spd = clamped)
                "spe", "speed", "velocidad" -> currentEvs.copy(spe = clamped)
                else -> currentEvs
            }
            current.copy(evs = newEvs)
        }
        recalculateStats()
    }

    fun actualizarEvHp(value: Int) = actualizarEv("hp", value)
    fun actualizarEvAtk(value: Int) = actualizarEv("atk", value)
    fun actualizarEvDef(value: Int) = actualizarEv("def", value)
    fun actualizarEvSpa(value: Int) = actualizarEv("spa", value)
    fun actualizarEvSpd(value: Int) = actualizarEv("spd", value)
    fun actualizarEvSpe(value: Int) = actualizarEv("spe", value)

    fun actualizarIv(stat: String, value: Int) {
        _uiState.update { current ->
            val clamped = value.coerceIn(0, 31)
            val currentIvs = current.ivs
            val newIvs = when (stat.lowercase()) {
                "hp", "ps" -> currentIvs.copy(hp = clamped)
                "atk", "attack", "ataque" -> currentIvs.copy(atk = clamped)
                "def", "defense", "defensa" -> currentIvs.copy(def = clamped)
                "spa", "special-attack" -> currentIvs.copy(spa = clamped)
                "spd", "special-defense" -> currentIvs.copy(spd = clamped)
                "spe", "speed" -> currentIvs.copy(spe = clamped)
                else -> currentIvs
            }
            current.copy(ivs = newIvs)
        }
        recalculateStats()
    }

    fun setActiveMoveSlotIndex(index: Int?) {
        _uiState.update { it.copy(activeMoveSlotIndex = index, moveSearchQuery = "") }
    }

    fun setMoveSearchQuery(query: String) {
        _uiState.update { it.copy(moveSearchQuery = query) }
    }

    fun setAbilityDropdownExpanded(expanded: Boolean) {
        _uiState.update { it.copy(isAbilityDropdownExpanded = expanded) }
    }

    fun setNatureDropdownExpanded(expanded: Boolean) {
        _uiState.update { it.copy(isNatureDropdownExpanded = expanded) }
    }

    fun setItemDropdownExpanded(expanded: Boolean) {
        _uiState.update { it.copy(isItemDropdownExpanded = expanded) }
    }

    fun guardarCambios(onSuccess: (PokemonCajaUiItem) -> Unit) {
        val state = _uiState.value
        val pokemon = state.pokemon ?: return

        _uiState.update { it.copy(isSaving = true) }

        val finalGender = when {
            state.genero.equals("Macho", ignoreCase = true) || state.genero.equals("Male", ignoreCase = true) -> Gender.Male
            state.genero.equals("Hembra", ignoreCase = true) || state.genero.equals("Female", ignoreCase = true) -> Gender.Female
            else -> Gender.NoGender
        }

        val finalNatureId = state.catalogNatures.find { it.name.equals(state.naturaleza, ignoreCase = true) }?.id ?: pokemon.natureId
        val finalAbilityId = state.catalogAbilities.find { it.name.equals(state.habilidad, ignoreCase = true) }?.id ?: pokemon.abilityId
        val finalItemId = if (state.objeto != null && state.objeto != "Sin objeto") state.catalogItems.find { it.name.equals(state.objeto, ignoreCase = true) }?.id else null

        val validMoveIds = state.equippedMoveIds.distinct().take(4).ifEmpty {
            pokemon.moveIds.ifEmpty { state.catalogMoves.take(1).map { it.id } }
        }

        val updatedMovimientos = validMoveIds.mapNotNull { id ->
            state.catalogMoves.find { it.id == id }?.let { moveEntry ->
                MovimientoUi(
                    nombre = moveEntry.name.replaceFirstChar { it.uppercase() },
                    colorTipo = parsePokemonTipo(moveEntry.type).color,
                    tipo = moveEntry.type,
                    categoria = moveEntry.damageCategory
                )
            }
        }

        val updatedUiItem = pokemon.copy(
            apodo = state.apodo.ifBlank { pokemon.nombre },
            nivel = state.levelInt,
            genero = when (finalGender) {
                Gender.Male -> "Male"
                Gender.Female -> "Female"
                Gender.NoGender -> "Genderless"
            },
            habilidad = state.habilidad,
            naturaleza = state.naturaleza,
            item = if (state.objeto != null && state.objeto != "Sin objeto") state.objeto else null,
            evs = state.evs,
            ivs = state.ivs,
            natureId = if (finalNatureId > 0) finalNatureId else 1,
            abilityId = if (finalAbilityId > 0) finalAbilityId else 1,
            itemId = finalItemId,
            moveIds = validMoveIds,
            movimientos = updatedMovimientos
        )

        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (userRepository != null) {
                    val entity = PokemonEntity(
                        id = pokemon.id,
                        speciesId = pokemon.speciesId,
                        nickname = updatedUiItem.apodo,
                        level = updatedUiItem.nivel,
                        gender = finalGender,
                        natureId = updatedUiItem.natureId,
                        abilityId = updatedUiItem.abilityId,
                        itemId = updatedUiItem.itemId,
                        ivs = updatedUiItem.ivs,
                        evs = updatedUiItem.evs
                    )
                    userRepository.updatePokemon(entity, validMoveIds)
                }
                _uiState.update { it.copy(isSaving = false) }
                viewModelScope.launch(Dispatchers.Main) {
                    onSuccess(updatedUiItem)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(isSaving = false, errorMessage = e.localizedMessage) }
            }
        }
    }

    fun guardarCambios(onSuccess: () -> Unit) {
        guardarCambios { _ -> onSuccess() }
    }

    companion object {
        fun provideFactory(
            userRepository: UserDataRepository,
            catalogRepository: CatalogRoomRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return EditarPokemonViewModel(userRepository, catalogRepository) as T
            }
        }
    }
}
