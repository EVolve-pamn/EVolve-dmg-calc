package com.pamn.evolve.ui.tools

import androidx.compose.ui.graphics.Color
import com.pamn.evolve.data.NatureEntry
import com.pamn.evolve.data.model.Stats

data class MovimientoCalculadora(
    val nombre: String,
    val tipoNombre: String,
    val tipoColor: Color,
    val categoria: String,
    val potencia: String,
    val stab: String
)

data class CalculatedStats(
    val hp: Int,
    val atk: Int,
    val def: Int,
    val spa: Int,
    val spd: Int,
    val spe: Int
)

data class DamageResult(
    val minDamage: Int,
    val maxDamage: Int,
    val minPercent: Double,
    val maxPercent: Double,
    val stabMultiplier: Double,
    val typeEffectiveness: Double,
    val koBadgeTitle: String,
    val koBadgeSubtitle: String,
    val damageRangeText: String,
    val percentRangeText: String
)

object DamageCalculator {

    fun mapSpanishTypeToEnglish(name: String): String = when (name.trim().lowercase()) {
        "planta", "grass" -> "grass"
        "veneno", "poison" -> "poison"
        "fuego", "fire" -> "fire"
        "agua", "water" -> "water"
        "volador", "flying" -> "flying"
        "eléctrico", "electrico", "electric" -> "electric"
        "lucha", "fighting" -> "fighting"
        "acero", "steel" -> "steel"
        "roca", "rock" -> "rock"
        "siniestro", "dark" -> "dark"
        "psíquico", "psiquico", "psychic" -> "psychic"
        "hada", "fairy" -> "fairy"
        "fantasma", "ghost" -> "ghost"
        "normal" -> "normal"
        "bicho", "bug" -> "bug"
        "dragón", "dragon" -> "dragon"
        "hielo", "ice" -> "ice"
        "tierra", "ground" -> "ground"
        else -> name.lowercase().trim()
    }

    fun normalize(name: String?): String {
        if (name.isNullOrBlank()) return ""
        val clean = name.lowercase().trim()
            .replace(' ', '-')
            .replace('_', '-')
            .replace("á", "a")
            .replace("é", "e")
            .replace("í", "i")
            .replace("ó", "o")
            .replace("ú", "u")

        return when (clean) {
            // Items
            "cinta-elegida", "choice-band" -> "choice-band"
            "gafas-elegidas", "choice-specs" -> "choice-specs"
            "panuelo-elegido", "choice-scarf" -> "choice-scarf"
            "vidasfera", "life-orb" -> "life-orb"
            "cinturon-experto", "expert-belt" -> "expert-belt"
            "chaleco-asalto", "assault-vest" -> "assault-vest"
            "sin-objeto", "none" -> ""

            // Abilities
            "potencia", "potencia-bruta", "huge-power" -> "huge-power"
            "energia-pura", "pure-power" -> "pure-power"
            "experto", "technician" -> "technician"
            "adaptable", "adaptability" -> "adaptability"
            "agallas", "guts" -> "guts"
            "compensacion", "multiscale" -> "multiscale"
            "guardia-espectro", "shadow-shield" -> "shadow-shield"
            "levitacion", "levitate" -> "levitate"
            "absorbe-fuego", "flash-fire" -> "flash-fire"
            "absorbe-agua", "water-absorb" -> "water-absorb"
            "colector", "storm-drain" -> "storm-drain"
            "piel-seca", "dry-skin" -> "dry-skin"
            "absorbe-electr", "absorbe-electricidad", "volt-absorb" -> "volt-absorb"
            "pararrayos", "lightning-rod" -> "lightning-rod"
            "electromotor", "motor-drive" -> "motor-drive"

            // Moves
            "desarme", "knock-off" -> "knock-off"
            "imagen", "facade" -> "facade"
            "infortunio", "hex" -> "hex"
            "carga-toxica", "cargatoxica", "venoshock" -> "venoshock"
            "acrobata", "acrobatics" -> "acrobatics"
            "plancha-corporal", "body-press" -> "body-press"
            "psicocarga", "psyshock" -> "psyshock"
            "onda-mental", "psystrike" -> "psystrike"
            "espada-santa", "secret-sword" -> "secret-sword"

            else -> clean
        }
    }

    fun getTypeMultiplier(moveType: String, defenderType: String): Double {
        val m = mapSpanishTypeToEnglish(moveType)
        val d = mapSpanishTypeToEnglish(defenderType)
        return when (m) {
            "normal" -> when (d) {
                "rock", "steel" -> 0.5
                "ghost" -> 0.0
                else -> 1.0
            }
            "fire" -> when (d) {
                "grass", "ice", "bug", "steel" -> 2.0
                "fire", "water", "rock", "dragon" -> 0.5
                else -> 1.0
            }
            "water" -> when (d) {
                "fire", "ground", "rock" -> 2.0
                "water", "grass", "dragon" -> 0.5
                else -> 1.0
            }
            "electric" -> when (d) {
                "water", "flying" -> 2.0
                "electric", "grass", "dragon" -> 0.5
                "ground" -> 0.0
                else -> 1.0
            }
            "grass" -> when (d) {
                "water", "ground", "rock" -> 2.0
                "fire", "grass", "poison", "flying", "bug", "dragon", "steel" -> 0.5
                else -> 1.0
            }
            "ice" -> when (d) {
                "grass", "ground", "flying", "dragon" -> 2.0
                "fire", "water", "ice", "steel" -> 0.5
                else -> 1.0
            }
            "fighting" -> when (d) {
                "normal", "ice", "rock", "dark", "steel" -> 2.0
                "poison", "flying", "psychic", "bug", "fairy" -> 0.5
                "ghost" -> 0.0
                else -> 1.0
            }
            "poison" -> when (d) {
                "grass", "fairy" -> 2.0
                "poison", "ground", "rock", "ghost" -> 0.5
                "steel" -> 0.0
                else -> 1.0
            }
            "ground" -> when (d) {
                "fire", "electric", "poison", "rock", "steel" -> 2.0
                "grass", "bug" -> 0.5
                "flying" -> 0.0
                else -> 1.0
            }
            "flying" -> when (d) {
                "grass", "fighting", "bug" -> 2.0
                "electric", "rock", "steel" -> 0.5
                else -> 1.0
            }
            "psychic" -> when (d) {
                "fighting", "poison" -> 2.0
                "psychic", "steel" -> 0.5
                "dark" -> 0.0
                else -> 1.0
            }
            "bug" -> when (d) {
                "grass", "psychic", "dark" -> 2.0
                "fire", "fighting", "poison", "flying", "ghost", "steel", "fairy" -> 0.5
                else -> 1.0
            }
            "rock" -> when (d) {
                "fire", "ice", "flying", "bug" -> 2.0
                "fighting", "ground", "steel" -> 0.5
                else -> 1.0
            }
            "ghost" -> when (d) {
                "psychic", "ghost" -> 2.0
                "dark" -> 0.5
                "normal" -> 0.0
                else -> 1.0
            }
            "dragon" -> when (d) {
                "dragon" -> 2.0
                "steel" -> 0.5
                "fairy" -> 0.0
                else -> 1.0
            }
            "dark" -> when (d) {
                "psychic", "ghost" -> 2.0
                "fighting", "dark", "fairy" -> 0.5
                else -> 1.0
            }
            "steel" -> when (d) {
                "ice", "rock", "fairy" -> 2.0
                "fire", "water", "electric", "steel" -> 0.5
                else -> 1.0
            }
            "fairy" -> when (d) {
                "fighting", "dragon", "dark" -> 2.0
                "fire", "poison", "steel" -> 0.5
                else -> 1.0
            }
            else -> 1.0
        }
    }

    fun getTotalTypeEffectiveness(moveType: String, defenderTypes: List<String>): Double {
        var total = 1.0
        for (t in defenderTypes) {
            total *= getTypeMultiplier(moveType, t)
        }
        return total
    }

    fun calculateStats(
        baseStats: Map<String, Int>,
        level: Int,
        ivs: Stats,
        evs: Stats,
        nature: NatureEntry?,
        item: String? = null,
        speBoost: Int = 0
    ): CalculatedStats {
        fun calcHp(base: Int, iv: Int, ev: Int): Int {
            if (base == 1) return 1
            return Math.floor(((2 * base + iv + Math.floor(ev / 4.0)) * level) / 100.0).toInt() + level + 10
        }

        fun calcOther(statKey: String, base: Int, iv: Int, ev: Int): Int {
            val raw = Math.floor(((2 * base + iv + Math.floor(ev / 4.0)) * level) / 100.0).toInt() + 5
            var mult = 1.0
            if (nature != null) {
                val inc = nature.increasedStat ?: ""
                val dec = nature.decreasedStat ?: ""
                if (inc.equals(statKey, ignoreCase = true) && !dec.equals(statKey, ignoreCase = true)) {
                    mult = 1.1
                } else if (dec.equals(statKey, ignoreCase = true) && !inc.equals(statKey, ignoreCase = true)) {
                    mult = 0.9
                }
            }
            return Math.floor(raw * mult).toInt()
        }

        val baseHP = baseStats["hp"] ?: 80
        val baseAtk = baseStats["attack"] ?: 80
        val baseDef = baseStats["defense"] ?: 80
        val baseSpa = baseStats["special-attack"] ?: 80
        val baseSpd = baseStats["special-defense"] ?: 80
        val baseSpe = baseStats["speed"] ?: 80

        fun boostMultiplier(stage: Int): Double = when {
            stage >= 0 -> (2 + stage) / 2.0
            else -> 2.0 / (2 - stage)
        }

        val speMultiplier = if (normalize(item) == "choice-scarf") 1.5 else 1.0
        val speBoostMult = boostMultiplier(speBoost)
        val finalSpe = Math.floor(calcOther("speed", baseSpe, ivs.spe, evs.spe) * speMultiplier * speBoostMult).toInt()

        return CalculatedStats(
            hp = calcHp(baseHP, ivs.hp, evs.hp),
            atk = calcOther("attack", baseAtk, ivs.atk, evs.atk),
            def = calcOther("defense", baseDef, ivs.def, evs.def),
            spa = calcOther("special-attack", baseSpa, ivs.spa, evs.spa),
            spd = calcOther("special-defense", baseSpd, ivs.spd, evs.spd),
            spe = finalSpe
        )
    }

    fun calculateDamage(
        attackerLevel: Int,
        attackerStats: CalculatedStats,
        attackerTypes: List<String>,
        attackerStatus: String = "Normal",
        attackerAtkBoost: Int = 0,
        defenderStats: CalculatedStats,
        defenderTypes: List<String>,
        defenderDefBoost: Int = 0,
        moveType: String,
        moveCategory: String,
        movePower: Int?,
        clima: String = "None",
        esGolpeCritico: Boolean = false,
        moveName: String? = null,
        attackerItem: String? = null,
        attackerAbility: String? = null,
        defenderItem: String? = null,
        defenderAbility: String? = null,
        defenderStatus: String = "Normal",
        attackerSpABoost: Int = attackerAtkBoost,
        attackerDefBoost: Int = 0,
        defenderSpDBoost: Int = defenderDefBoost
    ): DamageResult {
        val cat = moveCategory.lowercase().trim()
        val power = movePower ?: 0

        val normMoveType = mapSpanishTypeToEnglish(moveType)
        val normDefAbility = normalize(defenderAbility)

        // Inmunidades por habilidad
        val isImmuneByAbility = when (normDefAbility) {
            "levitate" -> normMoveType == "ground"
            "flash-fire" -> normMoveType == "fire"
            "water-absorb", "storm-drain", "dry-skin" -> normMoveType == "water"
            "volt-absorb", "lightning-rod", "motor-drive" -> normMoveType == "electric"
            else -> false
        }

        val typeEff = if (isImmuneByAbility) 0.0 else getTotalTypeEffectiveness(moveType, defenderTypes)

        val normAtkAbility = normalize(attackerAbility)
        val isStab = attackerTypes.any { it.equals(moveType, ignoreCase = true) || mapSpanishTypeToEnglish(it) == normMoveType }
        val stabMult = if (isStab) {
            if (normAtkAbility == "adaptability") 2.0 else 1.5
        } else 1.0

        if (cat == "status" || power == 0 || typeEff == 0.0) {
            val statusLabel = if (cat == "status") "Status" else "Immune"
            return DamageResult(
                minDamage = 0,
                maxDamage = 0,
                minPercent = 0.0,
                maxPercent = 0.0,
                stabMultiplier = stabMult,
                typeEffectiveness = typeEff,
                koBadgeTitle = "0 PS",
                koBadgeSubtitle = statusLabel,
                damageRangeText = "0 PS",
                percentRangeText = "0,0 % · $statusLabel"
            )
        }

        val normMoveName = normalize(moveName)
        val normAtkItem = normalize(attackerItem)
        val normDefItem = normalize(defenderItem)

        // Modificadores de potencia base de movimientos
        var modifiedPower = power.toDouble()

        when (normMoveName) {
            "knock-off" -> {
                val defHasItem = normDefItem.isNotBlank() && normDefItem != "sin-objeto" && normDefItem != "none"
                if (defHasItem) {
                    modifiedPower = Math.floor(modifiedPower * 1.5)
                }
            }
            "facade" -> {
                val hasStatus = !attackerStatus.equals("Normal", ignoreCase = true) && attackerStatus.isNotBlank()
                if (hasStatus) {
                    modifiedPower = Math.floor(modifiedPower * 2.0)
                }
            }
            "hex" -> {
                val defHasStatus = !defenderStatus.equals("Normal", ignoreCase = true) && defenderStatus.isNotBlank()
                if (defHasStatus) {
                    modifiedPower = Math.floor(modifiedPower * 2.0)
                }
            }
            "venoshock" -> {
                val isPoisoned = defenderStatus.contains("envenenado", ignoreCase = true) ||
                    defenderStatus.contains("poison", ignoreCase = true) ||
                    defenderStatus.contains("toxic", ignoreCase = true)
                if (isPoisoned) {
                    modifiedPower = Math.floor(modifiedPower * 2.0)
                }
            }
            "acrobatics" -> {
                val atkHasNoItem = normAtkItem.isBlank() || normAtkItem == "sin-objeto" || normAtkItem == "none"
                if (atkHasNoItem) {
                    modifiedPower = Math.floor(modifiedPower * 2.0)
                }
            }
        }

        // Habilidad Technician
        if (normAtkAbility == "technician" && modifiedPower in 1.0..60.0) {
            modifiedPower = Math.floor(modifiedPower * 1.5)
        }

        val isPhysical = cat == "physical" || cat == "físico" || cat == "fisico"
        val isBodyPress = normMoveName == "body-press"
        val isSpecialAgainstPhysicalDef = normMoveName in listOf("psyshock", "psystrike", "secret-sword")

        val rawAtk: Double
        val atkBoostStage: Int

        if (isBodyPress) {
            rawAtk = attackerStats.def.toDouble()
            atkBoostStage = attackerDefBoost
        } else if (isPhysical) {
            rawAtk = attackerStats.atk.toDouble()
            atkBoostStage = attackerAtkBoost
        } else {
            rawAtk = attackerStats.spa.toDouble()
            atkBoostStage = attackerSpABoost
        }

        val rawDef: Double
        val defBoostStage: Int

        if (isSpecialAgainstPhysicalDef || isPhysical || isBodyPress) {
            rawDef = defenderStats.def.toDouble()
            defBoostStage = defenderDefBoost
        } else {
            rawDef = defenderStats.spd.toDouble()
            defBoostStage = defenderSpDBoost
        }

        fun boostMultiplier(stage: Int): Double = when {
            stage >= 0 -> (2 + stage) / 2.0
            else -> 2.0 / (2 - stage)
        }

        var atkBoostMult = boostMultiplier(atkBoostStage)
        var defBoostMult = boostMultiplier(defBoostStage)

        if (esGolpeCritico) {
            if (atkBoostStage < 0) atkBoostMult = 1.0
            if (defBoostStage > 0) defBoostMult = 1.0
        }

        var effectiveAtk = Math.max(1, Math.floor(rawAtk * atkBoostMult).toInt())
        var effectiveDef = Math.max(1, Math.floor(rawDef * defBoostMult).toInt())

        // Habilidades modificadoras de Ataque
        if (isPhysical) {
            if (normAtkAbility == "huge-power" || normAtkAbility == "pure-power") {
                effectiveAtk = Math.floor(effectiveAtk * 2.0).toInt()
            }
            if (normAtkAbility == "guts") {
                val hasStatus = !attackerStatus.equals("Normal", ignoreCase = true) && attackerStatus.isNotBlank()
                if (hasStatus) {
                    effectiveAtk = Math.floor(effectiveAtk * 1.5).toInt()
                }
            }
        }

        // Objetos modificadores de Ataque / Ataque Especial
        if (isPhysical && normAtkItem == "choice-band") {
            effectiveAtk = Math.floor(effectiveAtk * 1.5).toInt()
        } else if (!isPhysical && !isBodyPress && normAtkItem == "choice-specs") {
            effectiveAtk = Math.floor(effectiveAtk * 1.5).toInt()
        }

        // Objeto Assault Vest (Defensa Especial del defensor)
        val isTargetingSpD = !isPhysical && !isBodyPress && !isSpecialAgainstPhysicalDef
        if (isTargetingSpD && normDefItem == "assault-vest") {
            effectiveDef = Math.floor(effectiveDef * 1.5).toInt()
        }

        // Efectos del clima en estadísticas del defensor
        val normClima = normalize(clima)
        val defTypesNormalized = defenderTypes.map { mapSpanishTypeToEnglish(it) }
        val isSandstorm = normClima in listOf("tormenta-arena", "tormenta-de-arena", "sandstorm")
        val isSnow = normClima in listOf("nieve", "granizo", "snow", "hail")

        // Tormenta de Arena: x1.5 a la Defensa Especial de Pokémon de tipo Roca
        if (isSandstorm && isTargetingSpD && defTypesNormalized.contains("rock")) {
            effectiveDef = Math.floor(effectiveDef * 1.5).toInt()
        }
        // Nieve / Granizo: x1.5 a la Defensa física de Pokémon de tipo Hielo
        if (isSnow && !isTargetingSpD && defTypesNormalized.contains("ice")) {
            effectiveDef = Math.floor(effectiveDef * 1.5).toInt()
        }

        val finalPower = Math.max(1, modifiedPower.toInt())

        val baseDamage = Math.floor(
            Math.floor(
                Math.floor((2.0 * attackerLevel / 5.0) + 2.0) * finalPower * effectiveAtk / effectiveDef
            ) / 50.0
        ).toInt() + 2

        var weatherMult = 1.0
        when (normClima) {
            "sol", "sun" -> {
                if (normMoveType == "fire") weatherMult = 1.5
                if (normMoveType == "water") weatherMult = 0.5
            }
            "lluvia", "rain" -> {
                if (normMoveType == "water") weatherMult = 1.5
                if (normMoveType == "fire") weatherMult = 0.5
            }
        }

        val critMult = if (esGolpeCritico) 1.5 else 1.0

        var burnMult = 1.0
        val isBurned = attackerStatus.equals("Quemado", ignoreCase = true) || attackerStatus.equals("Burn", ignoreCase = true) || attackerStatus.equals("Burned", ignoreCase = true)
        if (isPhysical && isBurned) {
            val ignoresBurn = normAtkAbility == "guts" || normMoveName == "facade"
            if (!ignoresBurn) {
                burnMult = 0.5
            }
        }

        var itemDamageMult = 1.0
        if (normAtkItem == "life-orb") {
            itemDamageMult *= 1.3
        } else if (normAtkItem == "expert-belt" && typeEff > 1.0) {
            itemDamageMult *= 1.2
        }

        var abilityDamageReduction = 1.0
        if (normDefAbility == "multiscale" || normDefAbility == "shadow-shield") {
            abilityDamageReduction *= 0.5
        }

        val combinedModifier = weatherMult * critMult * stabMult * typeEff * burnMult * itemDamageMult * abilityDamageReduction

        val minRollDamage = Math.max(1, Math.floor(Math.floor(baseDamage * 0.85) * combinedModifier).toInt())
        val maxRollDamage = Math.max(1, Math.floor(Math.floor(baseDamage * 1.00) * combinedModifier).toInt())

        val defenderHp = Math.max(1, defenderStats.hp)
        val minPct = (minRollDamage.toDouble() / defenderHp) * 100.0
        val maxPct = (maxRollDamage.toDouble() / defenderHp) * 100.0

        val (koTitle, koSubtitle) = when {
            minRollDamage >= defenderHp -> "OHKO" to "100% guaranteed"
            maxRollDamage >= defenderHp -> "OHKO" to "Chance"
            2 * minRollDamage >= defenderHp -> "2HKO" to "100% guaranteed"
            2 * maxRollDamage >= defenderHp -> "2HKO" to "Chance"
            3 * maxRollDamage >= defenderHp -> "3HKO" to "Chance"
            else -> "4HKO+" to "Not very effective"
        }

        fun formatPct(v: Double): String = String.format("%.1f", v).replace('.', ',')

        return DamageResult(
            minDamage = minRollDamage,
            maxDamage = maxRollDamage,
            minPercent = minPct,
            maxPercent = maxPct,
            stabMultiplier = stabMult,
            typeEffectiveness = typeEff,
            koBadgeTitle = koTitle,
            koBadgeSubtitle = koSubtitle,
            damageRangeText = "$minRollDamage–$maxRollDamage PS",
            percentRangeText = "${formatPct(minPct)}–${formatPct(maxPct)} % · low–high roll"
        )
    }
}

data class DomainTypeInfo(
    val nombreEs: String,
    val nombreEn: String
)

data class TeamWeaknessItem(
    val typeInfo: DomainTypeInfo,
    val multipliers: List<Double>,
    val weakCount: Int
)

data class TeamWeaknessAnalysis(
    val matrix: List<TeamWeaknessItem> = emptyList(),
    val maxWeakCount: Int = 0,
    val topWeakItems: List<TeamWeaknessItem> = emptyList(),
    val topWeakText: String = "",
    val topSubtitle: String = ""
)

fun DamageCalculator.calculateTeamWeaknesses(teamMemberTypes: List<List<String>>): TeamWeaknessAnalysis {
    val domainTypesList = listOf(
        DomainTypeInfo("Normal", "normal"),
        DomainTypeInfo("Fuego", "fire"),
        DomainTypeInfo("Agua", "water"),
        DomainTypeInfo("Planta", "grass"),
        DomainTypeInfo("Eléctrico", "electric"),
        DomainTypeInfo("Hielo", "ice"),
        DomainTypeInfo("Lucha", "fighting"),
        DomainTypeInfo("Veneno", "poison"),
        DomainTypeInfo("Tierra", "ground"),
        DomainTypeInfo("Volador", "flying"),
        DomainTypeInfo("Psíquico", "psychic"),
        DomainTypeInfo("Bicho", "bug"),
        DomainTypeInfo("Roca", "rock"),
        DomainTypeInfo("Fantasma", "ghost"),
        DomainTypeInfo("Dragón", "dragon"),
        DomainTypeInfo("Siniestro", "dark"),
        DomainTypeInfo("Acero", "steel"),
        DomainTypeInfo("Hada", "fairy")
    )

    val matrix = domainTypesList.map { atkType ->
        val multipliers = teamMemberTypes.map { memberTypes ->
            val memberTypesEn = memberTypes.map { mapSpanishTypeToEnglish(it) }
            getTotalTypeEffectiveness(atkType.nombreEn, memberTypesEn)
        }
        val weakCount = multipliers.count { it >= 2.0 }
        TeamWeaknessItem(atkType, multipliers, weakCount)
    }

    val maxWeakCount = matrix.maxOfOrNull { it.weakCount } ?: 0
    val topWeakItems = if (maxWeakCount >= 2) {
        matrix.filter { it.weakCount == maxWeakCount }
    } else emptyList()

    val topWeakText = if (topWeakItems.isNotEmpty()) {
        val names = topWeakItems.joinToString(" y ") { it.typeInfo.nombreEs }
        "$names · $maxWeakCount/${teamMemberTypes.size} débiles"
    } else {
        "Equipo equilibrado sin debilidades críticas"
    }

    val topSubtitle = if (topWeakItems.isNotEmpty()) {
        "Revisa estas amenazas antes de combatir."
    } else {
        "No hay debilidades acumuladas en tu equipo."
    }

    return TeamWeaknessAnalysis(matrix, maxWeakCount, topWeakItems, topWeakText, topSubtitle)
}

