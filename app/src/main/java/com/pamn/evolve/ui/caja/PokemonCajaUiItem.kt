package com.pamn.evolve.ui.caja

import androidx.compose.ui.graphics.Color
import com.pamn.evolve.data.AbilityEntry
import com.pamn.evolve.data.HeldItemEntry
import com.pamn.evolve.data.MoveEntry
import com.pamn.evolve.data.NatureEntry
import com.pamn.evolve.data.PokemonSpecies
import com.pamn.evolve.data.local.user.entity.PokemonEntity
import com.pamn.evolve.data.model.Gender
import com.pamn.evolve.data.model.Stats

data class PokemonTipo(
    val nombre: String,
    val color: Color
)

data class MovimientoUi(
    val nombre: String,
    val colorTipo: Color,
    val tipo: String = "",
    val categoria: String = ""
)

data class PokemonCajaUiItem(
    val id: Int,
    val numeroPokedex: String, // formateado como #0445
    val nombre: String,
    val nivel: Int,
    val genero: String,
    val tipos: List<PokemonTipo>,
    val habilidad: String,
    val naturaleza: String,
    val notaStat: String,
    val spriteUrl: String,
    val battleFrontSpriteUrl: String = spriteUrl,
    val battleBackSpriteUrl: String = battleFrontSpriteUrl,
    val item: String? = null,
    val apodo: String = nombre,
    val movimientos: List<MovimientoUi> = emptyList(),
    val speciesId: Int = id,
    val abilityId: Int = 0,
    val natureId: Int = 0,
    val itemId: Int? = null,
    val ivs: Stats = Stats(31, 31, 31, 31, 31, 31),
    val evs: Stats = Stats(0, 0, 0, 0, 0, 0),
    val moveIds: List<Int> = emptyList(),
    val showdownIconIndex: Int = speciesId,
)

enum class FiltroBusqueda {
    NOMBRE, TIPO, HABILIDAD, MOVIMIENTO
}

data class CajaUiState(
    val pokemonList: List<PokemonCajaUiItem> = emptyList(),
    val pokedexNacional: List<PokemonCajaUiItem> = emptyList(),
    val pokemonSeleccionado: PokemonCajaUiItem? = null,
    val contador: Int = 0,
    val textoBusqueda: String = "",
    val filtroSeleccionado: FiltroBusqueda = FiltroBusqueda.NOMBRE,
    val isAnadirModalOpen: Boolean = false,
    val isPokePasteModalOpen: Boolean = false,
    val pokePasteResultText: String? = null,
    val isSyncing: Boolean = false,
    val syncCompleted: Int = 0,
    val syncTotal: Int = 0,
    val syncProgress: Float = 0f,
    val syncErrorMessage: String? = null,
    val isCatalogReady: Boolean = false,
    val isLoading: Boolean = true
)

fun parsePokemonTipo(typeStr: String): PokemonTipo {
    val clean = typeStr.trim().lowercase()
    return when (clean) {
        "grass", "planta" -> PokemonTipo("Grass", Color(0xFF7AC74C))
        "poison", "veneno" -> PokemonTipo("Poison", Color(0xFFA33EA1))
        "fire", "fuego" -> PokemonTipo("Fire", Color(0xFFEE8130))
        "water", "agua" -> PokemonTipo("Water", Color(0xFF6390F0))
        "flying", "volador" -> PokemonTipo("Flying", Color(0xFFA98FF3))
        "electric", "eléctrico", "electrico" -> PokemonTipo("Electric", Color(0xFFF7D02C))
        "fighting", "lucha" -> PokemonTipo("Fighting", Color(0xFFC22E28))
        "steel", "acero" -> PokemonTipo("Steel", Color(0xFFB7B7CE))
        "rock", "roca" -> PokemonTipo("Rock", Color(0xFFB6A136))
        "dark", "siniestro" -> PokemonTipo("Dark", Color(0xFF705746))
        "psychic", "psíquico", "psiquico" -> PokemonTipo("Psychic", Color(0xFFF95587))
        "fairy", "hada" -> PokemonTipo("Fairy", Color(0xFFD685AD))
        "ghost", "fantasma" -> PokemonTipo("Ghost", Color(0xFF735797))
        "normal" -> PokemonTipo("Normal", Color(0xFFA8A878))
        "bug", "bicho" -> PokemonTipo("Bug", Color(0xFFA6B91A))
        "dragon", "dragón" -> PokemonTipo("Dragon", Color(0xFF6F35FC))
        "ice", "hielo" -> PokemonTipo("Ice", Color(0xFF96D9D6))
        "ground", "tierra" -> PokemonTipo("Ground", Color(0xFFE2BF65))
        else -> PokemonTipo(typeStr.replaceFirstChar { it.uppercase() }, Color(0xFFA8A878))
    }
}

fun formatStatsNote(ivs: Stats, evs: Stats): String {
    val maxIvsCount = listOf(ivs.hp, ivs.atk, ivs.def, ivs.spa, ivs.spd, ivs.spe).count { it == 31 }
    val totalEvs = evs.hp + evs.atk + evs.def + evs.spa + evs.spd + evs.spe
    return if (totalEvs > 0) {
        "${maxIvsCount}V · ${totalEvs} EVs"
    } else {
        "${maxIvsCount}V IVs"
    }
}

fun Gender.toGenderString(): String = when (this) {
    Gender.Male -> "Male"
    Gender.Female -> "Female"
    Gender.NoGender -> "Genderless"
}

fun PokemonSpecies.toPokemonCajaUiItem(
    abilities: List<AbilityEntry> = emptyList(),
    natures: List<NatureEntry> = emptyList(),
    items: List<HeldItemEntry> = emptyList(),
    moves: List<MoveEntry> = emptyList()
): PokemonCajaUiItem {
    val sprite = ""
    val frontSprite = this.battleFrontSpriteUri ?: this.battleFrontSpritePath ?: sprite
    val backSprite = this.battleBackSpriteUri ?: this.battleBackSpritePath ?: frontSprite
    val defaultAbility = this.abilities.firstOrNull() ?: ""
    val defaultNature = natures.firstOrNull()?.name ?: "Quirky"
    val defaultGenderStr = if ("Male" in this.possibleGenders) "Male" else if ("Female" in this.possibleGenders) "Female" else "Genderless"

    return PokemonCajaUiItem(
        id = this.id,
        speciesId = this.id,
        numeroPokedex = "#${this.id.toString().padStart(4, '0')}",
        nombre = this.name.replaceFirstChar { it.uppercase() },
        apodo = this.name.replaceFirstChar { it.uppercase() },
        nivel = 50,
        genero = defaultGenderStr,
        tipos = this.types.map { parsePokemonTipo(it) },
        habilidad = defaultAbility,
        naturaleza = defaultNature,
        notaStat = "31 IVs",
        spriteUrl = sprite,
        battleFrontSpriteUrl = frontSprite,
        battleBackSpriteUrl = backSprite,
        item = null,
        movimientos = emptyList(),
        showdownIconIndex = this.id
    )
}

fun PokemonEntity.toPokemonCajaUiItem(
    speciesList: List<PokemonSpecies>,
    abilitiesList: List<AbilityEntry>,
    naturesList: List<NatureEntry>,
    itemsList: List<HeldItemEntry>,
    movesList: List<MoveEntry>,
    moveIds: List<Int>
): PokemonCajaUiItem {
    val species = speciesList.find { it.id == speciesId }
    val speciesName = species?.name?.replaceFirstChar { it.uppercase() } ?: "Pokémon #$speciesId"
    val sprite = ""
    val frontSprite = species?.battleFrontSpriteUri ?: species?.battleFrontSpritePath ?: sprite
    val backSprite = species?.battleBackSpriteUri ?: species?.battleBackSpritePath ?: frontSprite
    val abilityName = abilitiesList.find { it.id == abilityId }?.name ?: species?.abilities?.firstOrNull() ?: "Desconocida"
    val natureName = naturesList.find { it.id == natureId }?.name ?: "Quirky"
    val itemName = itemsList.find { it.id == itemId }?.name

    val resolvedMoves = moveIds.mapNotNull { id ->
        movesList.find { it.id == id }?.let { move ->
            MovimientoUi(
                nombre = move.name.replaceFirstChar { it.uppercase() },
                colorTipo = parsePokemonTipo(move.type).color,
                tipo = move.type,
                categoria = move.damageCategory
            )
        }
    }

    val tipos = species?.types?.map { parsePokemonTipo(it) } ?: listOf(PokemonTipo("Normal", Color(0xFFA8A878)))

    return PokemonCajaUiItem(
        id = id,
        speciesId = speciesId,
        numeroPokedex = "#${speciesId.toString().padStart(4, '0')}",
        nombre = speciesName,
        apodo = nickname.ifBlank { speciesName },
        nivel = level,
        genero = gender.toGenderString(),
        tipos = tipos,
        habilidad = abilityName,
        naturaleza = natureName,
        notaStat = formatStatsNote(ivs, evs),
        spriteUrl = sprite,
        battleFrontSpriteUrl = frontSprite,
        battleBackSpriteUrl = backSprite,
        item = itemName,
        movimientos = resolvedMoves,
        abilityId = abilityId,
        natureId = natureId,
        itemId = itemId,
        ivs = ivs,
        evs = evs,
        moveIds = moveIds,
        showdownIconIndex = speciesId
    )
}

fun PokemonCajaUiItem.toPokemonEntity(
    speciesList: List<PokemonSpecies>,
    abilitiesList: List<AbilityEntry>,
    naturesList: List<NatureEntry>,
    itemsList: List<HeldItemEntry>,
    movesList: List<MoveEntry>
): Pair<PokemonEntity, List<Int>> {
    val matchedNature = naturesList.find { it.name.equals(naturaleza, ignoreCase = true) }?.id ?: natureId
    val matchedAbility = abilitiesList.find { it.name.equals(habilidad, ignoreCase = true) }?.id ?: abilityId
    val matchedItem = itemsList.find { it.name.equals(item, ignoreCase = true) }?.id ?: itemId

    val matchedMoveIds = movimientos.mapNotNull { uiMove ->
        movesList.find { it.name.equals(uiMove.nombre, ignoreCase = true) }?.id
    }.ifEmpty { moveIds }

    val finalNatureId = if (matchedNature > 0) matchedNature else (naturesList.firstOrNull()?.id ?: 1)
    val finalAbilityId = if (matchedAbility > 0) matchedAbility else (abilitiesList.firstOrNull()?.id ?: 1)
    val finalMoveIds = if (matchedMoveIds.isNotEmpty()) matchedMoveIds.take(4) else {
        val species = speciesList.find { it.id == speciesId }
        val defaultFromSpecies = species?.moves?.mapNotNull { name ->
            movesList.find { it.name.equals(name, ignoreCase = true) }?.id
        }?.take(4) ?: emptyList()
        if (defaultFromSpecies.isNotEmpty()) defaultFromSpecies else movesList.take(1).map { it.id }
    }

    val entity = PokemonEntity(
        id = id,
        nickname = apodo.ifBlank { nombre },
        level = nivel.coerceIn(1, 100),
        speciesId = speciesId,
        abilityId = finalAbilityId,
        itemId = matchedItem,
        natureId = finalNatureId,
        gender = when (genero) {
            "Macho" -> Gender.Male
            "Hembra" -> Gender.Female
            else -> Gender.NoGender
        },
        ivs = ivs,
        evs = evs
    )

    return Pair(entity, finalMoveIds)
}
