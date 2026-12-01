package com.pamn.evolve.ui.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pamn.evolve.data.PokemonRepository
import com.pamn.evolve.data.PokemonSpecies
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
                if (cached.isEmpty()) refresh()
            } catch (exception: Exception) {
                _state.value = CollectionState(loading = false, error = exception.message ?: "No se pudo leer el catálogo local")
            }
        }
    }

    fun refresh() {
        if (_state.value.loading) return
        _state.value = _state.value.copy(loading = true, completed = 0, total = 0, error = null)
        viewModelScope.launch {
            try {
                val species = repository.refresh { completed, total ->
                    _state.value = _state.value.copy(completed = completed, total = total)
                }
                _state.value = CollectionState(species = species, loading = false)
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = exception.message ?: "Error de red; comprueba la conexión e inténtalo de nuevo.",
                )
            }
        }
    }
}
