package com.pamn.evolve.ui.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pamn.evolve.data.PokemonRepository
import com.pamn.evolve.data.PokemonSpecies
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollectionState(
    val species: List<PokemonSpecies> = emptyList(),
    val loading: Boolean = true,
    val completed: Int = 0,
    val total: Int = 0,
    val error: String? = null,
)

class PokemonCollectionViewModel(private val repository: PokemonRepository) : ViewModel() {
    private val _state = MutableStateFlow(CollectionState())
    val state: StateFlow<CollectionState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val cached = repository.loadCached()
                _state.value = CollectionState(species = cached, loading = false)
                if (cached.isEmpty() || repository.needsGenderDataRefresh()) refresh()
            } catch (exception: Exception) {
                _state.value = CollectionState(loading = false, error = exception.message ?: "Could not read the local catalog")
            }
        }
    }

    fun refresh() {
        if (_state.value.loading) return
        _state.value = _state.value.copy(loading = true, completed = 0, total = 0, error = null)
        viewModelScope.launch {
            try {
                val species = repository.refresh { processedPokemon, completed, total ->
                    _state.update { current ->
                        val updatedSpecies = (current.species
                            .filterNot { it.id == processedPokemon.id } + processedPokemon)
                            .sortedBy { it.id }
                        current.copy(
                            species = updatedSpecies,
                            completed = completed,
                            total = total,
                        )
                    }
                }
                _state.value = CollectionState(species = species, loading = false)
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = exception.message ?: "Network error. Check your connection and try again.",
                )
            }
        }
    }
}
