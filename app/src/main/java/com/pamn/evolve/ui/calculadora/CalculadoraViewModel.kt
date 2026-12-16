package com.pamn.evolve.ui.calculadora

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pamn.evolve.data.AbilityEntry
import com.pamn.evolve.data.HeldItemEntry
import com.pamn.evolve.data.MoveEntry
import com.pamn.evolve.data.NatureEntry
import com.pamn.evolve.data.PokemonSpecies
import com.pamn.evolve.data.local.user.entity.PokemonEntity
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.caja.PokemonCajaUiItem
import com.pamn.evolve.ui.caja.parsePokemonTipo
import com.pamn.evolve.ui.caja.toPokemonCajaUiItem
import com.pamn.evolve.ui.tools.DamageCalculator
import com.pamn.evolve.ui.tools.DamageResult
import com.pamn.evolve.ui.tools.MovimientoCalculadora
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MovimientoCalculadoUi(
    val index: Int,
    val nombre: String,
    val tipoNombre: String,
    val tipoColor: Color,
    val categoria: String,
    val potencia: String,
    val stab: String,
    val damageResult: DamageResult
)

data class CalculadoraUiState(
    val userBoxList: List<PokemonCajaUiItem> = emptyList(),
    val atacante: PokemonCajaUiItem? = null,
    val defensor: PokemonCajaUiItem? = null,
    val movimientosAtacante: List<MovimientoCalculadora> = emptyList(),
    val movimientosCalculados: List<MovimientoCalculadoUi> = emptyList(),
    val selectedMoveIndex: Int = 0,
    val climaSeleccionado: String = "Ninguno",
    val estadoAtacante: String = "Normal",
    val estadoDefensor: String = "Normal",
    val boostAtkAtacante: Int = 0,
    val boostSpAAtacante: Int = 0,
    val boostDefDefensor: Int = 0,
    val boostSpDDefensor: Int = 0,
    val boostVelAtacante: Int = 0,
    val esGolpeCritico: Boolean = false,
    val damageResult: DamageResult? = null,
    val isAtacanteSheetOpen: Boolean = false,
    val isDefensorSheetOpen: Boolean = false,
    val isLoading: Boolean = true
)

class CalculadoraViewModel(
    private val userRepository: UserDataRepository? = null,
    private val catalogRepository: CatalogRoomRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculadoraUiState())
    val uiState: StateFlow<CalculadoraUiState> = _uiState.asStateFlow()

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

                refreshCalculadoraData()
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

                refreshCalculadoraData()
            }
        }
    }

    private fun refreshCalculadoraData() {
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

        val currentAtacante = _uiState.value.atacante
        val currentDefensor = _uiState.value.defensor

        val newAtacante = if (currentAtacante != null) {
            boxList.find { it.id == currentAtacante.id } ?: boxList.firstOrNull()
        } else {
            boxList.firstOrNull()
        }

        val newDefensor = if (currentDefensor != null) {
            boxList.find { it.id == currentDefensor.id } ?: (if (boxList.size > 1) boxList[1] else boxList.firstOrNull())
        } else {
            if (boxList.size > 1) boxList[1] else boxList.firstOrNull()
        }

        val isReady = speciesCache.isNotEmpty() && movesCache.isNotEmpty() &&
            (userPokemonCache.isEmpty() || (newAtacante != null && newDefensor != null))

        _uiState.update { current ->
            current.copy(
                userBoxList = boxList,
                atacante = newAtacante,
                defensor = newDefensor,
                isLoading = !isReady
            )
        }

        updateAtacanteMovesAndRecalculate()
    }

    private fun updateAtacanteMovesAndRecalculate() {
        val atacante = _uiState.value.atacante ?: run {
            recalculateDamage()
            return
        }

        viewModelScope.launch {
            val userRepo = userRepository
            val realMoveIds = if (userRepo != null) {
                userRepo.getPokemonForEdit(atacante.id)?.moveIds ?: atacante.moveIds
            } else {
                atacante.moveIds
            }

            val moveCalcList = realMoveIds.mapNotNull { id ->
                movesCache.find { it.id == id }?.let { moveEntry ->
                    val isStab = atacante.tipos.any { it.nombre.equals(moveEntry.type, ignoreCase = true) }
                    val stabStr = if (isStab) "STAB ×1,5" else "STAB ×1,0"
                    MovimientoCalculadora(
                        nombre = moveEntry.name.replaceFirstChar { it.uppercase() },
                        tipoNombre = moveEntry.type.uppercase(),
                        tipoColor = parsePokemonTipo(moveEntry.type).color,
                        categoria = if (moveEntry.damageCategory.equals(
                                "physical",
                                ignoreCase = true
                            )
                        ) "Físico" else if (moveEntry.damageCategory.equals(
                                "special",
                                ignoreCase = true
                            )
                        ) "Especial" else "Estado",
                        potencia = (moveEntry.power ?: 0).toString(),
                        stab = stabStr
                    )
                }
            }

            val firstAttackingMoveIndex = moveCalcList.indexOfFirst { (it.potencia.toIntOrNull() ?: 0) > 0 }.let {
                if (it >= 0) it else 0
            }

            _uiState.update { current ->
                current.copy(
                    movimientosAtacante = moveCalcList,
                    selectedMoveIndex = if (moveCalcList.isNotEmpty()) firstAttackingMoveIndex else 0
                )
            }

            recalculateDamage()
        }
    }

    private fun recalculateDamage() {
        val state = _uiState.value
        val atacante = state.atacante
        val defensor = state.defensor

        if (atacante == null || defensor == null) {
            _uiState.update { it.copy(damageResult = null, movimientosCalculados = emptyList()) }
            return
        }

        val speciesAtacante = speciesCache.find { it.id == atacante.speciesId }
        val speciesDefensor = speciesCache.find { it.id == defensor.speciesId }

        val natureAtacante = naturesCache.find { it.id == atacante.natureId }
        val natureDefensor = naturesCache.find { it.id == defensor.natureId }

        val baseAtacante = speciesAtacante?.baseStats ?: mapOf("hp" to 80, "attack" to 80, "defense" to 80, "special-attack" to 80, "special-defense" to 80, "speed" to 80)
        val baseDefensor = speciesDefensor?.baseStats ?: mapOf("hp" to 80, "attack" to 80, "defense" to 80, "special-attack" to 80, "special-defense" to 80, "speed" to 80)

        val statsAtacante = DamageCalculator.calculateStats(baseAtacante, atacante.nivel, atacante.ivs, atacante.evs, natureAtacante, atacante.item, state.boostVelAtacante)
        val statsDefensor = DamageCalculator.calculateStats(baseDefensor, defensor.nivel, defensor.ivs, defensor.evs, natureDefensor, defensor.item)

        val atacanteTypes = speciesAtacante?.types ?: atacante.tipos.map { it.nombre }
        val defensorTypes = speciesDefensor?.types ?: defensor.tipos.map { it.nombre }

        val listCalculada = state.movimientosAtacante.mapIndexed { idx, movCalc ->
            val selectedMoveEntry = movesCache.find { move ->
                move.name.equals(movCalc.nombre, ignoreCase = true)
            }
            val moveType = selectedMoveEntry?.type ?: movCalc.tipoNombre
            val moveCategory = selectedMoveEntry?.damageCategory ?: movCalc.categoria
            val movePower = selectedMoveEntry?.power ?: movCalc.potencia.toIntOrNull() ?: 0

            val res = DamageCalculator.calculateDamage(
                attackerLevel = atacante.nivel,
                attackerStats = statsAtacante,
                attackerTypes = atacanteTypes,
                attackerStatus = state.estadoAtacante,
                attackerAtkBoost = state.boostAtkAtacante,
                defenderStats = statsDefensor,
                defenderTypes = defensorTypes,
                defenderDefBoost = state.boostDefDefensor,
                moveType = moveType,
                moveCategory = moveCategory,
                movePower = movePower,
                clima = state.climaSeleccionado,
                esGolpeCritico = state.esGolpeCritico,
                moveName = selectedMoveEntry?.name ?: movCalc.nombre,
                attackerItem = atacante.item,
                attackerAbility = atacante.habilidad,
                defenderItem = defensor.item,
                defenderAbility = defensor.habilidad,
                defenderStatus = state.estadoDefensor,
                attackerSpABoost = state.boostSpAAtacante,
                attackerDefBoost = state.boostAtkAtacante,
                defenderSpDBoost = state.boostSpDDefensor
            )

            MovimientoCalculadoUi(
                index = idx,
                nombre = movCalc.nombre,
                tipoNombre = movCalc.tipoNombre,
                tipoColor = parsePokemonTipo(moveType).color,
                categoria = moveCategory,
                potencia = movePower.toString(),
                stab = if (res.stabMultiplier > 1.0) "STAB ×${res.stabMultiplier}" else "STAB ×1,0",
                damageResult = res
            )
        }

        val activeResult = listCalculada.getOrNull(state.selectedMoveIndex)?.damageResult
        val isReady = speciesCache.isNotEmpty() && movesCache.isNotEmpty()

        _uiState.update { current ->
            current.copy(
                movimientosCalculados = listCalculada,
                damageResult = activeResult,
                isLoading = !isReady
            )
        }
    }

    private fun initSampleData() {
        val sampleAtacante = PokemonCajaUiItem(
            id = 1,
            numeroPokedex = "#0445",
            nombre = "Garchomp",
            nivel = 50,
            genero = "Macho",
            tipos = listOf(parsePokemonTipo("Dragon"), parsePokemonTipo("Ground")),
            habilidad = "Piel tosca",
            naturaleza = "Alegre",
            notaStat = "31 IVs",
            spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/445.png"
        )

        val sampleDefensor = PokemonCajaUiItem(
            id = 2,
            numeroPokedex = "#0530",
            nombre = "Excadrill",
            nivel = 50,
            genero = "Macho",
            tipos = listOf(parsePokemonTipo("Ground"), parsePokemonTipo("Steel")),
            habilidad = "Ímpetu arena",
            naturaleza = "Firme",
            notaStat = "31 IVs",
            spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/530.png"
        )

        val sampleMoves = listOf(
            MovimientoCalculadora(
                "Terremoto",
                "TIERRA",
                Color(0xFFE2BF65),
                "Físico",
                "100",
                "STAB ×1,5"
            ),
            MovimientoCalculadora(
                "Garra Dragón",
                "DRAGÓN",
                Color(0xFF6F35FC),
                "Físico",
                "80",
                "STAB ×1,5"
            ),
            MovimientoCalculadora(
                "Roca Afilada",
                "ROCA",
                Color(0xFFB6A136),
                "Físico",
                "100",
                "STAB ×1,0"
            ),
            MovimientoCalculadora(
                "Danza Espada",
                "NORMAL",
                Color(0xFFA8A878),
                "Estado",
                "0",
                "Aumento +2 Atq"
            )
        )

        _uiState.update {
            it.copy(
                userBoxList = listOf(sampleAtacante, sampleDefensor),
                atacante = sampleAtacante,
                defensor = sampleDefensor,
                movimientosAtacante = sampleMoves,
                isLoading = false
            )
        }
        recalculateDamage()
    }

    fun seleccionarAtacante(pokemon: PokemonCajaUiItem) {
        _uiState.update { it.copy(atacante = pokemon, isAtacanteSheetOpen = false) }
        updateAtacanteMovesAndRecalculate()
    }

    fun seleccionarDefensor(pokemon: PokemonCajaUiItem) {
        _uiState.update { it.copy(defensor = pokemon, isDefensorSheetOpen = false) }
        recalculateDamage()
    }

    fun intercambiarAtacanteYDefensor() {
        val current = _uiState.value
        val oldAtacante = current.atacante
        val oldDefensor = current.defensor
        if (oldAtacante == null && oldDefensor == null) return

        _uiState.update {
            it.copy(
                atacante = oldDefensor,
                defensor = oldAtacante,
                estadoAtacante = "Normal",
                estadoDefensor = "Normal",
                boostAtkAtacante = 0,
                boostSpAAtacante = 0,
                boostDefDefensor = 0,
                boostSpDDefensor = 0,
                boostVelAtacante = 0,
                climaSeleccionado = "Ninguno",
                esGolpeCritico = false
            )
        }
        updateAtacanteMovesAndRecalculate()
    }

    fun seleccionarMovimiento(index: Int) {
        _uiState.update { current ->
            val activeResult = current.movimientosCalculados.getOrNull(index)?.damageResult
            current.copy(selectedMoveIndex = index, damageResult = activeResult)
        }
    }

    fun setClima(clima: String) {
        _uiState.update { it.copy(climaSeleccionado = clima) }
        recalculateDamage()
    }

    fun setEstadoAtacante(estado: String) {
        _uiState.update { it.copy(estadoAtacante = estado) }
        recalculateDamage()
    }

    fun setEstadoDefensor(estado: String) {
        _uiState.update { it.copy(estadoDefensor = estado) }
        recalculateDamage()
    }

    fun setBoostAtkAtacante(value: Int) {
        _uiState.update { it.copy(boostAtkAtacante = value.coerceIn(-6, 6)) }
        recalculateDamage()
    }

    fun setBoostSpAAtacante(value: Int) {
        _uiState.update { it.copy(boostSpAAtacante = value.coerceIn(-6, 6)) }
        recalculateDamage()
    }

    fun setBoostDefDefensor(value: Int) {
        _uiState.update { it.copy(boostDefDefensor = value.coerceIn(-6, 6)) }
        recalculateDamage()
    }

    fun setBoostSpDDefensor(value: Int) {
        _uiState.update { it.copy(boostSpDDefensor = value.coerceIn(-6, 6)) }
        recalculateDamage()
    }

    fun setBoostVelocidad(value: Int) {
        _uiState.update { it.copy(boostVelAtacante = value.coerceIn(-6, 6)) }
        recalculateDamage()
    }

    fun resetBoosts() {
        _uiState.update {
            it.copy(
                boostAtkAtacante = 0,
                boostSpAAtacante = 0,
                boostDefDefensor = 0,
                boostSpDDefensor = 0,
                boostVelAtacante = 0
            )
        }
        recalculateDamage()
    }

    fun setGolpeCritico(critico: Boolean) {
        _uiState.update { it.copy(esGolpeCritico = critico) }
        recalculateDamage()
    }

    fun setAtacanteSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isAtacanteSheetOpen = open) }
    }

    fun setDefensorSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isDefensorSheetOpen = open) }
    }

    companion object {
        fun provideFactory(
            userRepository: UserDataRepository,
            catalogRepository: CatalogRoomRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CalculadoraViewModel(userRepository, catalogRepository) as T
            }
        }
    }
}
