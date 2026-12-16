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
import com.pamn.evolve.ui.tools.DamageCalculator
import com.pamn.evolve.ui.tools.TeamWeaknessAnalysis
import com.pamn.evolve.ui.tools.calculateTeamWeaknesses
import com.pamn.evolve.ui.tools.PokePasteParser
import com.pamn.evolve.ui.caja.PokemonCajaUiItem
import com.pamn.evolve.ui.caja.toPokemonCajaUiItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogData(
    val species: List<PokemonSpecies>,
    val abilities: List<AbilityEntry>,
    val moves: List<MoveEntry>,
    val items: List<HeldItemEntry>,
    val natures: List<NatureEntry>
)

data class EquipoConPokemonUi(
    val teamEntity: TeamEntity,
    val indexFormatted: String,
    val nombre: String,
    val modalidad: String,
    val totalPokemonStr: String,
    val isActive: Boolean,
    val pokemonList: List<PokemonCajaUiItem>,
    val coberturaOfensiva: CoberturaOfensivaEquipo = CoberturaOfensivaEquipo(),
    val weaknessAnalysis: TeamWeaknessAnalysis = TeamWeaknessAnalysis()
)

data class CoberturaTipoUi(val tipo: String, val pokemonCount: Int, val moveCount: Int)
data class CoberturaPokemonUi(
    val pokemonId: Int,
    val nombre: String,
    val movimientosOfensivos: List<String>,
    val tiposCubiertos: List<String>
)
data class CoberturaOfensivaEquipo(
    val tipos: List<CoberturaTipoUi> = emptyList(),
    val pokemon: List<CoberturaPokemonUi> = emptyList(),
    val offensiveMoveCount: Int = 0
)

private val offensiveCoverageTypes = listOf(
    "normal", "fire", "water", "grass", "electric", "ice", "fighting", "poison", "ground",
    "flying", "psychic", "bug", "rock", "ghost", "dragon", "dark", "steel", "fairy"
)

data class EquiposUiState(
    val equiposList: List<EquipoConPokemonUi> = emptyList(),
    val userBoxList: List<PokemonCajaUiItem> = emptyList(),
    val selectedIndex: Int = 0,
    val selectedTeamDetail: EquipoConPokemonUi? = null,
    val isCrearModalOpen: Boolean = false,
    val initialCrearModalTab: Int = 0, // 0: PC, 1: PokePaste
    val isAddPokemonToTeamSheetOpen: Boolean = false,
    val pendingDeleteTeam: TeamEntity? = null,
    val pendingRemovePokemon: Pair<Int, Int>? = null,
    val isLoading: Boolean = true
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
    private var teamPokemonOrder: List<com.pamn.evolve.data.local.user.entity.TeamPokemonCrossRef> = emptyList()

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

        val catalogFlow = combine(
            catRepo.observeSpecies(),
            catRepo.observeAbilities(),
            catRepo.observeMoves(),
            catRepo.observeItems(),
            catRepo.observeNatures()
        ) { species, abilities, moves, items, natures ->
            CatalogData(species, abilities, moves, items, natures)
        }

        viewModelScope.launch {
            combine(
                userRepo.observeTeams(),
                userRepo.observePokemon(),
                userRepo.observeTeamPokemonOrder(),
                catalogFlow
            ) { teamsWithPoke, userPokemonEntities, orderEntries, catalogData ->
                speciesCache = catalogData.species
                abilitiesCache = catalogData.abilities
                movesCache = catalogData.moves
                itemsCache = catalogData.items
                naturesCache = catalogData.natures
                userPokemonCache = userPokemonEntities
                teamPokemonOrder = orderEntries

                val moveIdsMap = mutableMapOf<Int, List<Int>>()
                for (entity in userPokemonEntities) {
                    val editData = userRepo.getPokemonForEdit(entity.id)
                    if (editData != null) {
                        moveIdsMap[entity.id] = editData.moveIds
                    }
                }
                moveIdsCache = moveIdsMap

                val boxList = userPokemonEntities.map { entity ->
                    val moveIds = moveIdsMap[entity.id] ?: emptyList()
                    entity.toPokemonCajaUiItem(
                        speciesList = catalogData.species,
                        abilitiesList = catalogData.abilities,
                        naturesList = catalogData.natures,
                        itemsList = catalogData.items,
                        movesList = catalogData.moves,
                        moveIds = moveIds
                    )
                }

                val slotByTeamAndPokemon = orderEntries.associate { (it.teamId to it.pokemonId) to it.slot }
                val equipoUiList = teamsWithPoke.mapIndexed { index, twp ->
                    val teamPokeUiList = twp.pokemon
                        .sortedBy { entity -> slotByTeamAndPokemon[twp.team.id to entity.id] ?: Int.MAX_VALUE }
                        .map { entity ->
                        val moveIds = moveIdsMap[entity.id] ?: emptyList()
                        entity.toPokemonCajaUiItem(
                            speciesList = catalogData.species,
                            abilitiesList = catalogData.abilities,
                            naturesList = catalogData.natures,
                            itemsList = catalogData.items,
                            movesList = catalogData.moves,
                            moveIds = moveIds
                        )
                    }
                    val teamMemberTypes = teamPokeUiList.map { p -> p.tipos.map { t -> t.nombre } }
                    val weaknessAnalysis = DamageCalculator.calculateTeamWeaknesses(teamMemberTypes)

                    EquipoConPokemonUi(
                        teamEntity = twp.team,
                        indexFormatted = String.format(java.util.Locale.US, "%02d", index + 1),
                        nombre = twp.team.name,
                        modalidad = "Individual",
                        totalPokemonStr = "${teamPokeUiList.size}/6",
                        isActive = index == _uiState.value.selectedIndex,
                        pokemonList = teamPokeUiList,
                        coberturaOfensiva = calculateOffensiveCoverage(teamPokeUiList),
                        weaknessAnalysis = weaknessAnalysis
                    )
                }

                val currentDetail = _uiState.value.selectedTeamDetail
                val updatedDetail = if (currentDetail != null) {
                    equipoUiList.find { it.teamEntity.id == currentDetail.teamEntity.id } ?: currentDetail
                } else null

                EquiposUiState(
                    equiposList = equipoUiList,
                    userBoxList = boxList,
                    selectedIndex = _uiState.value.selectedIndex,
                    selectedTeamDetail = updatedDetail,
                    isCrearModalOpen = _uiState.value.isCrearModalOpen,
                    initialCrearModalTab = _uiState.value.initialCrearModalTab,
                    isAddPokemonToTeamSheetOpen = _uiState.value.isAddPokemonToTeamSheetOpen,
                    pendingDeleteTeam = _uiState.value.pendingDeleteTeam,
                    pendingRemovePokemon = _uiState.value.pendingRemovePokemon,
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    private fun calculateOffensiveCoverage(teamMembers: List<PokemonCajaUiItem>): CoberturaOfensivaEquipo {
        val coverageMap = mutableMapOf<String, MutableSet<Int>>()
        offensiveCoverageTypes.forEach { coverageMap[it] = mutableSetOf() }

        val pokemonCoverages = mutableListOf<CoberturaPokemonUi>()
        var totalMoves = 0

        for (poke in teamMembers) {
            val offensiveMoves = mutableListOf<String>()
            val coveredTypesForPoke = mutableSetOf<String>()

            for (mov in poke.movimientos) {
                val moveEntry = movesCache.find { it.name.equals(mov.nombre, ignoreCase = true) }
                val moveType = moveEntry?.type ?: mov.nombre
                val power = moveEntry?.power ?: 0
                val category = moveEntry?.damageCategory ?: "physical"

                if (category.equals("status", ignoreCase = true) || power == 0) continue

                totalMoves++
                offensiveMoves.add(mov.nombre)

                val normType = DamageCalculator.mapSpanishTypeToEnglish(moveType)
                if (normType in coverageMap) {
                    coverageMap[normType]?.add(poke.id)
                    coveredTypesForPoke.add(normType)
                }
            }

            pokemonCoverages.add(
                CoberturaPokemonUi(
                    pokemonId = poke.id,
                    nombre = if (poke.apodo.isNotBlank()) poke.apodo else poke.nombre,
                    movimientosOfensivos = offensiveMoves,
                    tiposCubiertos = coveredTypesForPoke.toList()
                )
            )
        }

        val tipoUiList = offensiveCoverageTypes.map { tipo ->
            val setOfPokeIds = coverageMap[tipo] ?: emptySet()
            val moveCount = pokemonCoverages.sumOf { p -> p.movimientosOfensivos.count { movName ->
                val mEntry = movesCache.find { it.name.equals(movName, ignoreCase = true) }
                val mType = DamageCalculator.mapSpanishTypeToEnglish(mEntry?.type ?: "")
                mType == tipo
            }}
            CoberturaTipoUi(
                tipo = tipo.replaceFirstChar { it.uppercase() },
                pokemonCount = setOfPokeIds.size,
                moveCount = moveCount
            )
        }

        return CoberturaOfensivaEquipo(
            tipos = tipoUiList,
            pokemon = pokemonCoverages,
            offensiveMoveCount = totalMoves
        )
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
            )
        )
        _uiState.update { it.copy(equiposList = sampleEquipos, isLoading = false) }
    }

    fun setSelectedIndex(index: Int) {
        _uiState.update { it.copy(selectedIndex = index) }
    }

    fun selectTeamDetail(team: EquipoConPokemonUi?) {
        _uiState.update { it.copy(selectedTeamDetail = team) }
    }

    fun setCrearModalOpen(open: Boolean, initialTab: Int = 0) {
        _uiState.update { it.copy(isCrearModalOpen = open, initialCrearModalTab = initialTab) }
    }

    fun setAddPokemonToTeamSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isAddPokemonToTeamSheetOpen = open) }
    }

    fun crearEquipo(nombre: String, selectedPokemonIds: List<Int>) {
        val userRepo = userRepository ?: return
        viewModelScope.launch {
            try {
                val nextIndex = _uiState.value.equiposList.size + 1
                val finalName = if (nombre.isBlank()) {
                    "Equipo de Combate $nextIndex"
                } else {
                    nombre.trim()
                }
                val teamId = userRepo.createTeam(finalName).toInt()
                for (pokeId in selectedPokemonIds) {
                    userRepo.addPokemonToTeam(teamId, pokeId)
                }
                _uiState.update { it.copy(isCrearModalOpen = false) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun reordenarPokemonEnEquipo(teamId: Int, sourcePokemonId: Int, targetPokemonId: Int) {
        val userRepo = userRepository ?: return
        val currentTeam = _uiState.value.equiposList.find { it.teamEntity.id == teamId } ?: return
        val currentIds = currentTeam.pokemonList.map { it.id }
        val sourceIndex = currentIds.indexOf(sourcePokemonId)
        val targetIndex = currentIds.indexOf(targetPokemonId)
        if (sourceIndex < 0 || targetIndex < 0 || sourceIndex == targetIndex) return

        val reordered = currentIds.toMutableList().apply {
            removeAt(sourceIndex)
            val insertionIndex = if (sourceIndex < targetIndex) targetIndex - 1 else targetIndex
            add(insertionIndex, sourcePokemonId)
        }

        viewModelScope.launch {
            try {
                userRepo.reorderTeamPokemon(teamId, reordered)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun importarEquipoPokePaste(nombre: String, pokePasteText: String) {
        val userRepo = userRepository ?: return
        viewModelScope.launch {
            try {
                val parsedBlocks = PokePasteParser.parseBlocks(pokePasteText)
                if (parsedBlocks.isEmpty()) return@launch

                val savedPokeIds = mutableListOf<Int>()
                for (block in parsedBlocks.take(6)) {
                    val pair = PokePasteParser.toValidPokemonEntity(
                        parsed = block,
                        speciesList = speciesCache,
                        abilitiesList = abilitiesCache,
                        naturesList = naturesCache,
                        itemsList = itemsCache,
                        movesList = movesCache
                    )
                    if (pair != null) {
                        val (entity, moveIds) = pair
                        val newId = userRepo.savePokemon(entity, moveIds)
                        userRepo.addPokemonToBox(newId)
                        savedPokeIds.add(newId)
                    }
                }

                if (savedPokeIds.isNotEmpty()) {
                    val nextIndex = _uiState.value.equiposList.size + 1
                    val finalName = if (nombre.isBlank()) {
                        "Equipo de Combate $nextIndex"
                    } else {
                        nombre.trim()
                    }
                    val teamId = userRepo.createTeam(finalName).toInt()
                    for (pId in savedPokeIds) {
                        userRepo.addPokemonToTeam(teamId, pId)
                    }
                    _uiState.update { it.copy(isCrearModalOpen = false) }
                }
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
