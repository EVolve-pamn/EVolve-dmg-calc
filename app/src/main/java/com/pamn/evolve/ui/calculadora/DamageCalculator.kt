package com.pamn.evolve.ui.calculadora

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

    fun getTypeMultiplier(moveType: String, defenderType: String): Double {
        val m = moveType.lowercase().trim()
        val d = defenderType.lowercase().trim()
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
        nature: NatureEntry?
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

        return CalculatedStats(
            hp = calcHp(baseHP, ivs.hp, evs.hp),
            atk = calcOther("attack", baseAtk, ivs.atk, evs.atk),
            def = calcOther("defense", baseDef, ivs.def, evs.def),
            spa = calcOther("special-attack", baseSpa, ivs.spa, evs.spa),
            spd = calcOther("special-defense", baseSpd, ivs.spd, evs.spd),
            spe = calcOther("speed", baseSpe, ivs.spe, evs.spe)
        )
    }

    fun calculateDamage(
        attackerLevel: Int,
        attackerStats: CalculatedStats,
        attackerTypes: List<String>,
        attackerStatus: String,
        attackerAtkBoost: Int,
        defenderStats: CalculatedStats,
        defenderTypes: List<String>,
        defenderDefBoost: Int,
        moveType: String,
        moveCategory: String,
        movePower: Int?,
        clima: String,
        esGolpeCritico: Boolean
    ): DamageResult {
        val cat = moveCategory.lowercase().trim()
        val power = movePower ?: 0

        val typeEff = getTotalTypeEffectiveness(moveType, defenderTypes)
        val isStab = attackerTypes.any { it.equals(moveType, ignoreCase = true) }
        val stabMult = if (isStab) 1.5 else 1.0

        if (cat == "status" || power == 0 || typeEff == 0.0) {
            val statusLabel = if (cat == "status") "Estado" else "Inmune"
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

        val isPhysical = cat == "physical" || cat == "físico" || cat == "fisico"
        val rawAtk = if (isPhysical) attackerStats.atk else attackerStats.spa
        val rawDef = if (isPhysical) defenderStats.def else defenderStats.spd

        fun boostMultiplier(stage: Int): Double = when {
            stage >= 0 -> (2 + stage) / 2.0
            else -> 2.0 / (2 - stage)
        }

        var atkBoostMult = boostMultiplier(attackerAtkBoost)
        var defBoostMult = boostMultiplier(defenderDefBoost)

        if (esGolpeCritico) {
            if (attackerAtkBoost < 0) atkBoostMult = 1.0
            if (defenderDefBoost > 0) defBoostMult = 1.0
        }

        val effectiveAtk = Math.max(1, Math.floor(rawAtk * atkBoostMult).toInt())
        val effectiveDef = Math.max(1, Math.floor(rawDef * defBoostMult).toInt())

        val baseDamage = Math.floor(
            Math.floor(
                Math.floor((2.0 * attackerLevel / 5.0) + 2.0) * power * effectiveAtk / effectiveDef
            ) / 50.0
        ).toInt() + 2

        var weatherMult = 1.0
        val normMoveType = moveType.lowercase().trim()
        if (clima.equals("Sol", ignoreCase = true)) {
            if (normMoveType == "fire") weatherMult = 1.5
            if (normMoveType == "water") weatherMult = 0.5
        } else if (clima.equals("Lluvia", ignoreCase = true)) {
            if (normMoveType == "water") weatherMult = 1.5
            if (normMoveType == "fire") weatherMult = 0.5
        }

        val critMult = if (esGolpeCritico) 1.5 else 1.0
        val burnMult = if (isPhysical && attackerStatus.equals("Quemado", ignoreCase = true)) 0.5 else 1.0

        val combinedModifier = weatherMult * critMult * stabMult * typeEff * burnMult

        val minRollDamage = Math.max(1, Math.floor(Math.floor(baseDamage * 0.85) * combinedModifier).toInt())
        val maxRollDamage = Math.max(1, Math.floor(Math.floor(baseDamage * 1.00) * combinedModifier).toInt())

        val defenderHp = Math.max(1, defenderStats.hp)
        val minPct = (minRollDamage.toDouble() / defenderHp) * 100.0
        val maxPct = (maxRollDamage.toDouble() / defenderHp) * 100.0

        val (koTitle, koSubtitle) = when {
            minRollDamage >= defenderHp -> "OHKO" to "100 % seguro"
            maxRollDamage >= defenderHp -> "OHKO" to "Probabilidad"
            2 * minRollDamage >= defenderHp -> "2HKO" to "100 % seguro"
            2 * maxRollDamage >= defenderHp -> "2HKO" to "Probabilidad"
            3 * maxRollDamage >= defenderHp -> "3HKO" to "Probabilidad"
            else -> "4HKO+" to "Poco efectivo"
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
