package com.pamn.evolve.ui.tools

import com.pamn.evolve.data.AbilityEntry
import com.pamn.evolve.data.HeldItemEntry
import com.pamn.evolve.data.MoveEntry
import com.pamn.evolve.data.NatureEntry
import com.pamn.evolve.data.PokemonSpecies
import com.pamn.evolve.data.local.user.entity.PokemonEntity
import com.pamn.evolve.data.model.Gender
import com.pamn.evolve.data.model.Stats

data class ParsedPokePastePokemon(
    val nickname: String,
    val speciesName: String,
    val genderStr: String? = null,
    val itemName: String? = null,
    val abilityName: String? = null,
    val level: Int = 50,
    val natureName: String? = null,
    val evs: Stats = Stats(0, 0, 0, 0, 0, 0),
    val ivs: Stats = Stats(31, 31, 31, 31, 31, 31),
    val moves: List<String> = emptyList()
)

object PokePasteParser {

    fun normalizeName(name: String): String {
        return name.trim().lowercase()
            .replace(Regex("[^a-z0-9\\s-]"), "")
            .replace(Regex("\\s+"), "-")
    }

    fun parseBlocks(rawText: String): List<ParsedPokePastePokemon> {
        if (rawText.isBlank()) return emptyList()

        val blocks = rawText.split(Regex("\n\\s*\n+")).map { it.trim() }.filter { it.isNotBlank() }

        return blocks.mapNotNull { block ->
            parseSingleBlock(block)
        }
    }

    private fun parseSingleBlock(blockText: String): ParsedPokePastePokemon? {
        val lines = blockText.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return null

        val firstLine = lines.first()

        var header = firstLine
        var itemName: String? = null
        if (header.contains("@")) {
            itemName = header.substringAfter("@").trim()
            header = header.substringBefore("@").trim()
        }

        var genderStr: String? = null
        if (header.endsWith("(M)", ignoreCase = true)) {
            genderStr = "M"
            header = header.substring(0, header.length - 3).trim()
        } else if (header.endsWith("(F)", ignoreCase = true)) {
            genderStr = "F"
            header = header.substring(0, header.length - 3).trim()
        }

        var nickname: String
        var speciesName: String

        if (header.endsWith(")") && header.contains("(")) {
            nickname = header.substringBefore("(").trim()
            speciesName = header.substringAfter("(").substringBefore(")").trim()
        } else {
            speciesName = header
            nickname = header
        }

        if (speciesName.isBlank()) return null

        var abilityName: String? = null
        var level = 50
        var natureName: String? = null
        var evHp = 0; var evAtk = 0; var evDef = 0; var evSpa = 0; var evSpd = 0; var evSpe = 0
        var ivHp = 31; var ivAtk = 31; var ivDef = 31; var ivSpa = 31; var ivSpd = 31; var ivSpe = 31
        val moves = mutableListOf<String>()

        for (i in 1 until lines.size) {
            val line = lines[i]
            when {
                line.startsWith("Ability:", ignoreCase = true) -> {
                    abilityName = line.substringAfter(":").trim()
                }
                line.startsWith("Level:", ignoreCase = true) -> {
                    level = line.substringAfter(":").trim().toIntOrNull()?.coerceIn(1, 100) ?: 50
                }
                line.startsWith("EVs:", ignoreCase = true) -> {
                    val evStr = line.substringAfter(":").trim()
                    val parts = evStr.split("/")
                    for (part in parts) {
                        val trimmedPart = part.trim()
                        val tokens = trimmedPart.split(Regex("\\s+"))
                        if (tokens.size >= 2) {
                            val valInt = tokens[0].toIntOrNull() ?: 0
                            val statLabel = tokens[1].lowercase()
                            when {
                                statLabel.contains("hp") || statLabel.contains("ps") -> evHp = minOf(252, valInt)
                                statLabel.contains("atk") || statLabel.contains("atq") -> evAtk = minOf(252, valInt)
                                statLabel.contains("def") && !statLabel.contains("spd") && !statLabel.contains("spe") -> evDef = minOf(252, valInt)
                                statLabel.contains("spa") || statLabel.contains("spatk") -> evSpa = minOf(252, valInt)
                                statLabel.contains("spd") || statLabel.contains("spdef") -> evSpd = minOf(252, valInt)
                                statLabel.contains("spe") || statLabel.contains("vel") || statLabel.contains("speed") -> evSpe = minOf(252, valInt)
                            }
                        }
                    }
                }
                line.startsWith("IVs:", ignoreCase = true) -> {
                    val ivStr = line.substringAfter(":").trim()
                    val parts = ivStr.split("/")
                    for (part in parts) {
                        val trimmedPart = part.trim()
                        val tokens = trimmedPart.split(Regex("\\s+"))
                        if (tokens.size >= 2) {
                            val valInt = tokens[0].toIntOrNull()?.coerceIn(0, 31) ?: 31
                            val statLabel = tokens[1].lowercase()
                            when {
                                statLabel.contains("hp") || statLabel.contains("ps") -> ivHp = valInt
                                statLabel.contains("atk") || statLabel.contains("atq") -> ivAtk = valInt
                                statLabel.contains("def") && !statLabel.contains("spd") && !statLabel.contains("spe") -> ivDef = valInt
                                statLabel.contains("spa") || statLabel.contains("spatk") -> ivSpa = valInt
                                statLabel.contains("spd") || statLabel.contains("spdef") -> ivSpd = valInt
                                statLabel.contains("spe") || statLabel.contains("vel") || statLabel.contains("speed") -> ivSpe = valInt
                            }
                        }
                    }
                }
                line.lowercase().endsWith("nature") -> {
                    natureName = line.substring(0, line.length - 6).trim()
                }
                line.startsWith("-") -> {
                    var moveName = line.substring(1).trim()
                    if (moveName.contains("/")) {
                        moveName = moveName.substringBefore("/").trim()
                    }
                    if (moveName.isNotBlank() && moves.size < 4) {
                        moves.add(moveName)
                    }
                }
            }
        }

        val totalEvs = evHp + evAtk + evDef + evSpa + evSpd + evSpe
        if (totalEvs > 510) {
            val factor = 510.0 / totalEvs
            evHp = (evHp * factor).toInt()
            evAtk = (evAtk * factor).toInt()
            evDef = (evDef * factor).toInt()
            evSpa = (evSpa * factor).toInt()
            evSpd = (evSpd * factor).toInt()
            evSpe = (evSpe * factor).toInt()
        }

        return ParsedPokePastePokemon(
            nickname = nickname,
            speciesName = speciesName,
            genderStr = genderStr,
            itemName = itemName,
            abilityName = abilityName,
            level = level,
            natureName = natureName,
            evs = Stats(evHp, evAtk, evDef, evSpa, evSpd, evSpe),
            ivs = Stats(ivHp, ivAtk, ivDef, ivSpa, ivSpd, ivSpe),
            moves = moves
        )
    }

    fun toValidPokemonEntity(
        parsed: ParsedPokePastePokemon,
        speciesList: List<PokemonSpecies>,
        abilitiesList: List<AbilityEntry>,
        naturesList: List<NatureEntry>,
        itemsList: List<HeldItemEntry>,
        movesList: List<MoveEntry>
    ): Pair<PokemonEntity, List<Int>>? {
        val normSpeciesName = normalizeName(parsed.speciesName)
        val species = speciesList.find { normalizeName(it.name) == normSpeciesName }
            ?: speciesList.find { normalizeName(it.name).contains(normSpeciesName) || normSpeciesName.contains(normalizeName(it.name)) }
            ?: return null

        // Ability
        val normParsedAbility = parsed.abilityName?.let { normalizeName(it) }
        val speciesAbilityNames = species.abilities.map { normalizeName(it) }
        val matchedAbilityEntry = abilitiesList.find { ability ->
            val normName = normalizeName(ability.name)
            normName in speciesAbilityNames && (normParsedAbility == null || normName == normParsedAbility)
        } ?: abilitiesList.find { ability ->
            normalizeName(ability.name) in speciesAbilityNames
        } ?: abilitiesList.firstOrNull() ?: return null

        // Gender
        val speciesGenders = species.possibleGenders
        val genderEnum = when {
            parsed.genderStr.equals("M", ignoreCase = true) && speciesGenders.any { it.equals("Male", ignoreCase = true) || it.equals("Macho", ignoreCase = true) } -> Gender.Male
            parsed.genderStr.equals("F", ignoreCase = true) && speciesGenders.any { it.equals("Female", ignoreCase = true) || it.equals("Hembra", ignoreCase = true) } -> Gender.Female
            speciesGenders.any { it.equals("Male", ignoreCase = true) || it.equals("Macho", ignoreCase = true) } -> Gender.Male
            speciesGenders.any { it.equals("Female", ignoreCase = true) || it.equals("Hembra", ignoreCase = true) } -> Gender.Female
            else -> Gender.NoGender
        }

        // Nature
        val normNatureName = parsed.natureName?.let { normalizeName(it) }
        val natureId = (if (normNatureName != null) {
            naturesList.find { normalizeName(it.name) == normNatureName }?.id
        } else null) ?: naturesList.find { normalizeName(it.name) == "hardy" || normalizeName(it.name) == "rara" }?.id
          ?: naturesList.firstOrNull()?.id ?: 1

        // Item
        val normItemName = parsed.itemName?.let { normalizeName(it) }
        val itemId = if (normItemName != null) {
            itemsList.find { normalizeName(it.name) == normItemName }?.id
        } else null

        // Moves
        val speciesMoveNamesNormalized = species.moves.associateBy { normalizeName(it) }
        val matchedMoveIds = mutableListOf<Int>()

        for (parsedMove in parsed.moves) {
            var normMove = normalizeName(parsedMove)
            if (normMove.startsWith("hidden-power")) {
                val candidateHp = movesList.find { normalizeName(it.name) == normMove }
                if (candidateHp != null && speciesMoveNamesNormalized.containsKey(normalizeName(candidateHp.name))) {
                    if (candidateHp.id !in matchedMoveIds) matchedMoveIds.add(candidateHp.id)
                    continue
                } else {
                    normMove = "hidden-power"
                }
            }

            val matchingMoveEntry = movesList.find { move ->
                val normCatalogMove = normalizeName(move.name)
                normCatalogMove == normMove && speciesMoveNamesNormalized.containsKey(normCatalogMove)
            }
            if (matchingMoveEntry != null && matchingMoveEntry.id !in matchedMoveIds) {
                matchedMoveIds.add(matchingMoveEntry.id)
            }
        }

        if (matchedMoveIds.isEmpty()) {
            val speciesLearnsetMoveIds = species.moves.mapNotNull { moveName ->
                movesList.find { normalizeName(it.name) == normalizeName(moveName) }?.id
            }.distinct()

            if (speciesLearnsetMoveIds.isNotEmpty()) {
                matchedMoveIds.addAll(speciesLearnsetMoveIds.take(4))
            } else if (movesList.isNotEmpty()) {
                matchedMoveIds.add(movesList.first().id)
            }
        }

        val finalMoveIds = matchedMoveIds.distinct().take(4)

        val entity = PokemonEntity(
            id = 0,
            nickname = parsed.nickname.ifBlank { species.name },
            level = parsed.level.coerceIn(1, 100),
            speciesId = species.id,
            abilityId = matchedAbilityEntry.id,
            itemId = itemId,
            natureId = natureId,
            gender = genderEnum,
            ivs = parsed.ivs,
            evs = parsed.evs
        )

        return Pair(entity, finalMoveIds)
    }
}
