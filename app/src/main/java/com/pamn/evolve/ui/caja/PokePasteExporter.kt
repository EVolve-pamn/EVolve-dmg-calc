package com.pamn.evolve.ui.caja

import com.pamn.evolve.data.AbilityEntry
import com.pamn.evolve.data.HeldItemEntry
import com.pamn.evolve.data.MoveEntry
import com.pamn.evolve.data.NatureEntry
import com.pamn.evolve.data.PokemonSpecies
import com.pamn.evolve.data.local.user.entity.PokemonEntity
import com.pamn.evolve.data.model.Gender
import com.pamn.evolve.data.model.Stats

object PokePasteExporter {

    fun formatTitle(str: String): String {
        if (str.isBlank()) return str
        return str.split(Regex("[\\s-]+")).joinToString(" ") { word ->
            word.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
    }

    fun exportPokemon(pokemon: PokemonCajaUiItem): String {
        val moveNames = pokemon.movimientos.map { it.nombre }
        return exportPokemonDetails(
            nickname = pokemon.apodo,
            speciesName = pokemon.nombre,
            genderStr = pokemon.genero,
            itemName = pokemon.item,
            abilityName = pokemon.habilidad,
            level = pokemon.nivel,
            natureName = pokemon.naturaleza,
            evs = pokemon.evs,
            ivs = pokemon.ivs,
            moveNames = moveNames
        )
    }

    fun exportPokemonDetails(
        nickname: String,
        speciesName: String,
        genderStr: String?,
        itemName: String?,
        abilityName: String?,
        level: Int,
        natureName: String?,
        evs: Stats,
        ivs: Stats,
        moveNames: List<String>
    ): String {
        val sb = StringBuilder()

        // Línea 1: Header (Apodo (Especie) (M/F) @ Objeto)
        val cleanNickname = nickname.trim()
        val cleanSpecies = speciesName.trim()

        val headerName = if (cleanNickname.isNotBlank() && !cleanNickname.equals(cleanSpecies, ignoreCase = true)) {
            "${formatTitle(cleanNickname)} (${formatTitle(cleanSpecies)})"
        } else {
            formatTitle(cleanSpecies)
        }

        val genderSuffix = when {
            genderStr.equals("Macho", ignoreCase = true) || genderStr.equals("Male", ignoreCase = true) || genderStr.equals("M", ignoreCase = true) -> " (M)"
            genderStr.equals("Hembra", ignoreCase = true) || genderStr.equals("Female", ignoreCase = true) || genderStr.equals("F", ignoreCase = true) -> " (F)"
            else -> ""
        }

        val itemSuffix = if (!itemName.isNullOrBlank() && !itemName.equals("Sin objeto", ignoreCase = true) && !itemName.equals("None", ignoreCase = true)) {
            " @ ${formatTitle(itemName)}"
        } else {
            ""
        }

        sb.append("$headerName$genderSuffix$itemSuffix\n")

        // Habilidad
        if (!abilityName.isNullOrBlank() && !abilityName.equals("Desconocida", ignoreCase = true)) {
            sb.append("Ability: ${formatTitle(abilityName)}\n")
        }

        // Nivel (si != 100)
        if (level != 100) {
            sb.append("Level: $level\n")
        }

        // EVs (> 0)
        val evParts = mutableListOf<String>()
        if (evs.hp > 0) evParts.add("${evs.hp} HP")
        if (evs.atk > 0) evParts.add("${evs.atk} Atk")
        if (evs.def > 0) evParts.add("${evs.def} Def")
        if (evs.spa > 0) evParts.add("${evs.spa} SpA")
        if (evs.spd > 0) evParts.add("${evs.spd} SpD")
        if (evs.spe > 0) evParts.add("${evs.spe} Spe")
        if (evParts.isNotEmpty()) {
            sb.append("EVs: ${evParts.joinToString(" / ")}\n")
        }

        // IVs (< 31)
        val ivParts = mutableListOf<String>()
        if (ivs.hp < 31) ivParts.add("${ivs.hp} HP")
        if (ivs.atk < 31) ivParts.add("${ivs.atk} Atk")
        if (ivs.def < 31) ivParts.add("${ivs.def} Def")
        if (ivs.spa < 31) ivParts.add("${ivs.spa} SpA")
        if (ivs.spd < 31) ivParts.add("${ivs.spd} SpD")
        if (ivs.spe < 31) ivParts.add("${ivs.spe} Spe")
        if (ivParts.isNotEmpty()) {
            sb.append("IVs: ${ivParts.joinToString(" / ")}\n")
        }

        // Naturaleza
        if (!natureName.isNullOrBlank()) {
            sb.append("${formatTitle(natureName)} Nature\n")
        }

        // Movimientos
        moveNames.take(4).forEach { moveName ->
            if (moveName.isNotBlank()) {
                sb.append("- ${formatTitle(moveName)}\n")
            }
        }

        return sb.toString().trimEnd()
    }

    fun exportTeam(teamMembers: List<PokemonCajaUiItem>): String {
        return teamMembers.joinToString("\n\n") { exportPokemon(it) }
    }
}
