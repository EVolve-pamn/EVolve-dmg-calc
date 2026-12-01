package com.pamn.evolve.ui.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pamn.evolve.data.AbilityEntry
import com.pamn.evolve.data.CatalogProgress
import com.pamn.evolve.data.CatalogTab
import com.pamn.evolve.data.HeldItemEntry
import com.pamn.evolve.data.MoveEntry
import com.pamn.evolve.data.PokemonRepository
import com.pamn.evolve.data.PokemonSpecies
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollectionState(
    val species: List<PokemonSpecies> = emptyList(),
    val abilities: List<AbilityEntry> = emptyList(),
    val moves: List<MoveEntry> = emptyList(),
    val heldItems: List<HeldItemEntry> = emptyList(),
    val pokemonProgress: CatalogProgress = CatalogProgress(loading = true),
    val abilityProgress: CatalogProgress = CatalogProgress(loading = true),
    val moveProgress: CatalogProgress = CatalogProgress(loading = true),
    val itemProgress: CatalogProgress = CatalogProgress(loading = true),
)

class PokemonCollectionViewModel(private val repository: PokemonRepository) : ViewModel() {
    private val _state = MutableStateFlow(CollectionState())
    val state: StateFlow<CollectionState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val species = repository.loadCached()
                val abilities = repository.loadAbilities()
                val moves = repository.loadMoves()
                val items = repository.loadHeldItems()
                _state.value = CollectionState(
                    species = species,
                    abilities = abilities,
                    moves = moves,
                    heldItems = items,
                    pokemonProgress = CatalogProgress(),
                    abilityProgress = CatalogProgress(),
                    moveProgress = CatalogProgress(),
                    itemProgress = CatalogProgress(),
                )
                if (species.isEmpty() || repository.needsPokemonCatalogRefresh()) refresh(CatalogTab.POKEMON)
                if (abilities.isEmpty()) refresh(CatalogTab.ABILITIES)
                if (moves.isEmpty()) refresh(CatalogTab.MOVES)
                if (items.isEmpty()) refresh(CatalogTab.ITEMS)
            } catch (exception: Exception) {
                val error = exception.message ?: "Could not read local catalogs"
                _state.value = CollectionState(
                    pokemonProgress = CatalogProgress(error = error),
                    abilityProgress = CatalogProgress(error = error),
                    moveProgress = CatalogProgress(error = error),
                    itemProgress = CatalogProgress(error = error),
                )
            }
        }
    }

    fun refresh(tab: CatalogTab) {
        if (progress(tab).loading) return
        setProgress(tab, CatalogProgress(loading = true))
        viewModelScope.launch {
            try {
                when (tab) {
                    CatalogTab.POKEMON -> {
                        val entries = repository.refresh { entry, completed, total ->
                            _state.update { current -> current.copy(
                                species = (current.species.filterNot { it.id == entry.id } + entry).sortedBy { it.id },
                                pokemonProgress = CatalogProgress(true, completed, total),
                            ) }
                        }
                        _state.update { it.copy(species = entries, pokemonProgress = CatalogProgress()) }
                    }
                    CatalogTab.ABILITIES -> {
                        val entries = repository.refreshAbilities { entry, completed, total ->
                            _state.update { current -> current.copy(
                                abilities = (current.abilities.filterNot { it.id == entry.id } + entry).sortedBy { it.id },
                                abilityProgress = CatalogProgress(true, completed, total),
                            ) }
                        }
                        _state.update { it.copy(abilities = entries, abilityProgress = CatalogProgress()) }
                    }
                    CatalogTab.MOVES -> {
                        val entries = repository.refreshMoves { entry, completed, total ->
                            _state.update { current -> current.copy(
                                moves = (current.moves.filterNot { it.id == entry.id } + entry).sortedBy { it.id },
                                moveProgress = CatalogProgress(true, completed, total),
                            ) }
                        }
                        _state.update { it.copy(moves = entries, moveProgress = CatalogProgress()) }
                    }
                    CatalogTab.ITEMS -> {
                        val entries = repository.refreshHeldItems { entry, completed, total ->
                            _state.update { current -> current.copy(
                                heldItems = (current.heldItems.filterNot { it.id == entry.id } + entry).sortedBy { it.id },
                                itemProgress = CatalogProgress(true, completed, total),
                            ) }
                        }
                        _state.update { it.copy(heldItems = entries, itemProgress = CatalogProgress()) }
                    }
                }
            } catch (exception: Exception) {
                val message = exception.message ?: "Network error. Check your connection and try again."
                setProgress(tab, progress(tab).copy(loading = false, error = message))
            }
        }
    }

    fun progress(tab: CatalogTab): CatalogProgress = when (tab) {
        CatalogTab.POKEMON -> _state.value.pokemonProgress
        CatalogTab.ABILITIES -> _state.value.abilityProgress
        CatalogTab.MOVES -> _state.value.moveProgress
        CatalogTab.ITEMS -> _state.value.itemProgress
    }

    private fun setProgress(tab: CatalogTab, value: CatalogProgress) = _state.update { current ->
        when (tab) {
            CatalogTab.POKEMON -> current.copy(pokemonProgress = value)
            CatalogTab.ABILITIES -> current.copy(abilityProgress = value)
            CatalogTab.MOVES -> current.copy(moveProgress = value)
            CatalogTab.ITEMS -> current.copy(itemProgress = value)
        }
    }
}
