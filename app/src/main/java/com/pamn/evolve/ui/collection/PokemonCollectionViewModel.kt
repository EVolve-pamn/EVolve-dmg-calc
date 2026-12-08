package com.pamn.evolve.ui.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pamn.evolve.data.AbilityEntry
import com.pamn.evolve.data.CatalogProgress
import com.pamn.evolve.data.CatalogTab
import com.pamn.evolve.data.HeldItemEntry
import com.pamn.evolve.data.MoveEntry
import com.pamn.evolve.data.NatureEntry
import com.pamn.evolve.data.PokemonSpecies
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.data.local.user.entity.PokemonEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollectionState(
    val species: List<PokemonSpecies> = emptyList(),
    val abilities: List<AbilityEntry> = emptyList(),
    val moves: List<MoveEntry> = emptyList(),
    val heldItems: List<HeldItemEntry> = emptyList(),
    val natures: List<NatureEntry> = emptyList(),
    val pokemonProgress: CatalogProgress = CatalogProgress(loading = true),
    val abilityProgress: CatalogProgress = CatalogProgress(loading = true),
    val moveProgress: CatalogProgress = CatalogProgress(loading = true),
    val itemProgress: CatalogProgress = CatalogProgress(loading = true),
    val userPokemon: List<PokemonEntity> = emptyList(),
    val userPokemonError: String? = null,
    val savingPokemon: Boolean = false,
    val savePokemonError: String? = null,
    val editingPokemon: UserDataRepository.PokemonEditData? = null,
    val loadingPokemonForEdit: Boolean = false,
    val editPokemonLoadError: String? = null,
    val deletingPokemonId: Int? = null,
    val deletePokemonError: String? = null,
    val duplicatingPokemonId: Int? = null,
    val duplicatePokemonError: String? = null,
)

class PokemonCollectionViewModel(
    private val repository: CatalogRoomRepository,
    private val userRepository: UserDataRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(CollectionState())
    val state: StateFlow<CollectionState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            userRepository.observePokemon()
                .catch { exception -> _state.update { it.copy(userPokemonError = exception.message ?: "Could not read saved Pokémon") } }
                .collect { pokemon -> _state.update { it.copy(userPokemon = pokemon, userPokemonError = null) } }
        }
        viewModelScope.launch {
            combine(
                repository.observeSpecies(), repository.observeAbilities(), repository.observeMoves(),
                repository.observeItems(), repository.observeNatures(),
            ) { species, abilities, moves, items, natures ->
                _state.update { current -> current.copy(
                    species = species,
                    abilities = abilities,
                    moves = moves,
                    heldItems = items,
                    natures = natures,
                ) }
            }.catch { exception -> reportError(exception.message ?: "Could not read the Room catalog") }
                .collect { }
        }
        viewModelScope.launch {
            try {
                repository.synchronizeIfNeeded(::reportProgress)
                _state.update { current -> current.copy(
                    pokemonProgress = CatalogProgress(), abilityProgress = CatalogProgress(),
                    moveProgress = CatalogProgress(), itemProgress = CatalogProgress(),
                ) }
            } catch (exception: Exception) {
                reportError(exception.message ?: "Catalog synchronization failed")
            }
        }
    }

    /** Saves the Pokémon and its selected moves atomically; Room's Flow refreshes userPokemon. */
    fun addPokemon(pokemon: PokemonEntity, moveIds: List<Int>) {
        if (_state.value.savingPokemon) return
        _state.update { it.copy(savingPokemon = true, savePokemonError = null) }
        viewModelScope.launch {
            try {
                if (pokemon.id == 0) {
                    userRepository.savePokemon(pokemon, moveIds)
                } else {
                    userRepository.updatePokemon(pokemon, moveIds)
                    _state.update { it.copy(editingPokemon = null) }
                }
            } catch (exception: Exception) {
                _state.update { it.copy(savePokemonError = exception.message ?: "Could not save Pokémon") }
            } finally {
                _state.update { it.copy(savingPokemon = false) }
            }
        }
    }

    fun loadPokemonForEdit(id: Int) {
        if (_state.value.loadingPokemonForEdit || _state.value.savingPokemon) return
        _state.update { it.copy(loadingPokemonForEdit = true, editPokemonLoadError = null, editingPokemon = null, savePokemonError = null) }
        viewModelScope.launch {
            try {
                val data = userRepository.getPokemonForEdit(id)
                _state.update {
                    it.copy(editingPokemon = data, editPokemonLoadError = if (data == null) "No se encontró el Pokémon." else null)
                }
            } catch (exception: Exception) {
                _state.update { it.copy(editPokemonLoadError = exception.message ?: "No se pudo cargar el Pokémon") }
            } finally {
                _state.update { it.copy(loadingPokemonForEdit = false) }
            }
        }
    }

    fun cancelEditing() = _state.update { it.copy(editingPokemon = null, editPokemonLoadError = null, savePokemonError = null) }

    fun deletePokemon(id: Int) {
        if (_state.value.deletingPokemonId != null) return
        _state.update {
            it.copy(
                deletingPokemonId = id,
                deletePokemonError = null,
                editingPokemon = it.editingPokemon?.takeUnless { editData -> editData.pokemon.id == id },
            )
        }
        viewModelScope.launch {
            try {
                userRepository.deletePokemon(id)
            } catch (exception: Exception) {
                _state.update { it.copy(deletePokemonError = exception.message ?: "No se pudo eliminar el Pokémon") }
            } finally {
                _state.update { it.copy(deletingPokemonId = null) }
            }
        }
    }

    fun duplicatePokemon(id: Int) {
        if (_state.value.duplicatingPokemonId != null) return
        _state.update { it.copy(duplicatingPokemonId = id, duplicatePokemonError = null) }
        viewModelScope.launch {
            try {
                userRepository.duplicatePokemon(id)
            } catch (exception: Exception) {
                _state.update { it.copy(duplicatePokemonError = exception.message ?: "No se pudo duplicar el Pokémon") }
            } finally {
                _state.update { it.copy(duplicatingPokemonId = null) }
            }
        }
    }

    fun refresh(tab: CatalogTab) {
        if (progress(tab).loading) return
        _state.update { current -> current.copy(
            pokemonProgress = CatalogProgress(loading = true), abilityProgress = CatalogProgress(loading = true),
            moveProgress = CatalogProgress(loading = true), itemProgress = CatalogProgress(loading = true),
        ) }
        viewModelScope.launch {
            try {
                repository.synchronizeIfNeeded(::reportProgress)
                _state.update { current -> current.copy(
                    pokemonProgress = CatalogProgress(), abilityProgress = CatalogProgress(),
                    moveProgress = CatalogProgress(), itemProgress = CatalogProgress(),
                ) }
            } catch (exception: Exception) {
                reportError(exception.message ?: "Network error. Check your connection and try again.")
            }
        }
    }

    private fun reportError(message: String) = _state.update { current -> current.copy(
        pokemonProgress = CatalogProgress(error = message), abilityProgress = CatalogProgress(error = message),
        moveProgress = CatalogProgress(error = message), itemProgress = CatalogProgress(error = message),
    ) }

    private fun reportProgress(completed: Int, total: Int) = _state.update { current ->
        val progress = CatalogProgress(loading = true, completed = completed, total = total)
        current.copy(
            pokemonProgress = progress,
            abilityProgress = progress,
            moveProgress = progress,
            itemProgress = progress,
        )
    }

    private fun progress(tab: CatalogTab): CatalogProgress = when (tab) {
        CatalogTab.POKEMON -> _state.value.pokemonProgress
        CatalogTab.ABILITIES -> _state.value.abilityProgress
        CatalogTab.MOVES -> _state.value.moveProgress
        CatalogTab.ITEMS -> _state.value.itemProgress
    }

}
