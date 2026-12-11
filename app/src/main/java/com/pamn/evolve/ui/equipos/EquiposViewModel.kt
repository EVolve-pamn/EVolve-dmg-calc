package com.pamn.evolve.ui.equipos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pamn.evolve.data.AbilityEntry
import com.pamn.evolve.data.HeldItemEntry
import com.pamn.evolve.data.MoveEntry
import com.pamn.evolve.data.NatureEntry
import com.pamn.evolve.data.PokemonSpecies
import com.pamn.evolve.data.local.user.entity.PokemonEntity
import com.pamn.evolve.data.local.user.entity.TeamEntity
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.caja.PokemonCajaUiItem
import com.pamn.evolve.ui.caja.toPokemonCajaUiItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EquipoConPokemonUi(
    val teamEntity: TeamEntity,
    val indexFormatted: String,
    val nombre: String,
    val modalidad: String,
    val totalPokemonStr: String,
    val isActive: Boolean,
    val pokemonList: List<PokemonCajaUiItem>
)

data class EquiposUiState(
    val equiposList: List<EquipoConPokemonUi> = emptyList(),
    val userBoxList: List<PokemonCajaUiItem> = emptyList(),
    val selectedIndex: Int = 0,
    val selectedTeamDetail: EquipoConPokemonUi? = null,
    val isCrearModalOpen: Boolean = false,
    val isAddPokemonToTeamSheetOpen: Boolean = false,
    val pendingDeleteTeam: TeamEntity? = null,
    val pendingRemovePokemon: Pair<Int, Int>? = null
)

class EquiposViewModel(
    private val userRepository: UserDataRepository? = null,
    private val catalogRepository: CatalogRoomRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(EquiposUiState())
    val uiState: StateFlow<EquiposUiState> = _uiState.asStateFlow()

    private var speciesCache: List<PokemonSpecies> = emptyList()
    private var abilitiesCache: List<AbilityEntry> = emptyList()
    private var movesCache: List<MoveEntry> = emptyList()
    private var itemsCache: List<HeldItemEntry> = emptyList()
    private var naturesCache: List<NatureEntry> = emptyList()
    private var userPokemonCache: List<PokemonEntity> = emptyList()
    private var moveIdsCache: Map<Int, List<Int>> = emptyMap()

    init {
        if (userRepository != null && catalogRepository != null) {
            initRoomData()
        } else {
            initSampleData()
        }
    }

    private fun initRoomData() {
        val catRepo = requireNotNull(catalogRepository)
        val userRepo = requireNotNull(userRepository)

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

                refreshEquiposData()
            }.collect {}
        }

        viewModelScope.launch {
            userRepo.observePokemon().collect { entities ->
                userPokemonCache = entities
                val newMoveIdsMap = mutableMapOf<Int, List<Int>>()
                for (entity in entities) {
                    val editData = userRepo.getPokemonForEdit(entity.id)
                    if (editData != null) {
                        newMoveIdsMap[entity.id] = editData.moveIds
                    }
                }
                moveIdsCache = newMoveIdsMap

                refreshEquiposData()
            }
        }

        viewModelScope.launch {
            userRepo.observeTeams().collect { teamsWithPoke ->
                val boxList = userPokemonCache.map { entity ->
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

                val equipoUiList = teamsWithPoke.mapIndexed { index, twp ->
                    val teamPokeUiList = twp.pokemon.map { entity ->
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
                    EquipoConPokemonUi(
                        teamEntity = twp.team,
                        indexFormatted = String.format(java.util.Locale.US, "%02d", index + 1),
                        nombre = twp.team.name,
                        modalidad = "Individual",
                        totalPokemonStr = "${teamPokeUiList.size}/6",
                        isActive = index == _uiState.value.selectedIndex,
                        pokemonList = teamPokeUiList
                    )
                }

                _uiState.update { current ->
                    val currentDetail = current.selectedTeamDetail
                    val updatedDetail = if (currentDetail != null) {
                        equipoUiList.find { it.teamEntity.id == currentDetail.teamEntity.id } ?: currentDetail
                    } else null

                    current.copy(
                        equiposList = equipoUiList,
                        userBoxList = boxList,
                        selectedTeamDetail = updatedDetail
                    )
                }
            }
        }
    }

    private fun refreshEquiposData() {
        val boxList = userPokemonCache.map { entity ->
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
        _uiState.update { it.copy(userBoxList = boxList) }
    }

    private fun initSampleData() {
        val sampleEquipos = listOf(
            EquipoConPokemonUi(
                teamEntity = TeamEntity(id = 1, name = "Teselia competitivo"),
                indexFormatted = "01",
                nombre = "Teselia competitivo",
                modalidad = "Individual",
                totalPokemonStr = "6/6",
                isActive = true,
                pokemonList = emptyList()
            ),
            EquipoConPokemonUi(
                teamEntity = TeamEntity(id = 2, name = "Liga de Teselia"),
                indexFormatted = "02",
                nombre = "Liga de Teselia",
                modalidad = "Individual",
                totalPokemonStr = "6/6",
                isActive = false,
                pokemonList = emptyList()
            )
        )
        _uiState.update { it.copy(equiposList = sampleEquipos) }
    }

    fun setSelectedIndex(index: Int) {
        _uiState.update { it.copy(selectedIndex = index) }
    }

    fun selectTeamDetail(team: EquipoConPokemonUi?) {
        _uiState.update { it.copy(selectedTeamDetail = team) }
    }

    fun setCrearModalOpen(open: Boolean) {
        _uiState.update { it.copy(isCrearModalOpen = open) }
    }

    fun setAddPokemonToTeamSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isAddPokemonToTeamSheetOpen = open) }
    }

    fun crearEquipo(nombre: String, selectedPokemonIds: List<Int>) {
        val userRepo = userRepository ?: return
        viewModelScope.launch {
            try {
                val teamId = userRepo.createTeam(nombre).toInt()
                for (pokeId in selectedPokemonIds) {
                    userRepo.addPokemonToTeam(teamId, pokeId)
                }
                _uiState.update { it.copy(isCrearModalOpen = false) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addPokemonToTeam(teamId: Int, pokemonId: Int) {
        val userRepo = userRepository ?: return
        viewModelScope.launch {
            try {
                userRepo.addPokemonToTeam(teamId, pokemonId)
                _uiState.update { it.copy(isAddPokemonToTeamSheetOpen = false) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun solicitarEliminarEquipo(team: TeamEntity) {
        _uiState.update { it.copy(pendingDeleteTeam = team) }
    }

    fun cancelarEliminarEquipo() {
        _uiState.update { it.copy(pendingDeleteTeam = null) }
    }

    fun confirmarEliminarEquipo() {
        val userRepo = userRepository ?: return
        val team = _uiState.value.pendingDeleteTeam ?: return
        viewModelScope.launch {
            try {
                userRepo.deleteTeam(team)
                _uiState.update {
                    val wasDetail = it.selectedTeamDetail?.teamEntity?.id == team.id
                    it.copy(
                        pendingDeleteTeam = null,
                        selectedTeamDetail = if (wasDetail) null else it.selectedTeamDetail
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun solicitarEliminarPokemonDeEquipo(teamId: Int, pokemonId: Int) {
        _uiState.update { it.copy(pendingRemovePokemon = teamId to pokemonId) }
    }

    fun cancelarEliminarPokemonDeEquipo() {
        _uiState.update { it.copy(pendingRemovePokemon = null) }
    }

    fun confirmarEliminarPokemonDeEquipo() {
        val userRepo = userRepository ?: return
        val (teamId, pokemonId) = _uiState.value.pendingRemovePokemon ?: return
        viewModelScope.launch {
            try {
                userRepo.removePokemonFromTeam(teamId, pokemonId)
                _uiState.update { it.copy(pendingRemovePokemon = null) }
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
                return EquiposViewModel(userRepository, catalogRepository) as T
            }
        }
    }
}
