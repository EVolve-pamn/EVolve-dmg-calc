package com.pamn.evolve.ui.calculadora

import com.pamn.evolve.ui.tools.CalculatedStats
import com.pamn.evolve.ui.tools.DamageCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DamageCalculatorTest {

    private val defaultAttackerStats = CalculatedStats(
        hp = 180,
        atk = 150,
        def = 100,
        spa = 120,
        spd = 100,
        spe = 100
    )

    private val defaultDefenderStats = CalculatedStats(
        hp = 200,
        atk = 100,
        def = 100,
        spa = 100,
        spd = 100,
        spe = 100
    )

    @Test
    fun testChoiceBandIncreasesPhysicalDamage() {
        val normalDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Normal",
            moveCategory = "physical",
            movePower = 100,
            attackerItem = null
        )

        val bandDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Normal",
            moveCategory = "physical",
            movePower = 100,
            attackerItem = "choice-band"
        )

        assertTrue("Choice Band should increase minimum damage", bandDamage.minDamage > normalDamage.minDamage)
        assertTrue("Choice Band should increase maximum damage", bandDamage.maxDamage > normalDamage.maxDamage)
    }

    @Test
    fun testLifeOrbIncreasesFinalDamage() {
        val normalDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Normal",
            moveCategory = "physical",
            movePower = 100,
            attackerItem = null
        )

        val lifeOrbDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Normal",
            moveCategory = "physical",
            movePower = 100,
            attackerItem = "life-orb"
        )

        assertTrue("Life Orb should increase damage", lifeOrbDamage.minDamage > normalDamage.minDamage)
    }

    @Test
    fun testTechnicianBoostsMovesWithPower60OrLess() {
        val normalDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Normal",
            moveCategory = "physical",
            movePower = 60,
            attackerAbility = null
        )

        val techDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Normal",
            moveCategory = "physical",
            movePower = 60,
            attackerAbility = "technician"
        )

        assertTrue("Technician should boost power <= 60 moves", techDamage.minDamage > normalDamage.minDamage)
    }

    @Test
    fun testLevitateGrantsGroundImmunity() {
        val damageAgainstLevitate = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Ground"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Electric"),
            moveType = "Ground",
            moveCategory = "physical",
            movePower = 100,
            defenderAbility = "levitate"
        )

        assertEquals("Ground move against Levitate should deal 0 damage", 0, damageAgainstLevitate.minDamage)
        assertEquals(0.0, damageAgainstLevitate.typeEffectiveness, 0.001)
        assertEquals("Inmune", damageAgainstLevitate.koBadgeSubtitle)
    }

    @Test
    fun testKnockOffDealsMoreDamageWhenDefenderHoldsItem() {
        val damageWithoutItem = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Dark"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Dark",
            moveCategory = "physical",
            movePower = 65,
            moveName = "knock-off",
            defenderItem = null
        )

        val damageWithItem = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Dark"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Dark",
            moveCategory = "physical",
            movePower = 65,
            moveName = "knock-off",
            defenderItem = "leftovers"
        )

        assertTrue("Knock Off should deal more damage if defender holds item", damageWithItem.minDamage > damageWithoutItem.minDamage)
    }

    @Test
    fun testFacadeDoublesPowerAndIgnoresBurnPenaltyWhenBurned() {
        val normalDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            attackerStatus = "Normal",
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Normal",
            moveCategory = "physical",
            movePower = 70,
            moveName = "facade"
        )

        val burnedDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            attackerStatus = "Quemado",
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Normal",
            moveCategory = "physical",
            movePower = 70,
            moveName = "facade"
        )

        assertTrue("Facade should deal roughly double damage when burned without penalty", burnedDamage.minDamage > normalDamage.minDamage * 1.8)
    }

    @Test
    fun testBodyPressUsesDefenseStat() {
        val highDefLowAtkStats = CalculatedStats(
            hp = 180,
            atk = 50,
            def = 200,
            spa = 50,
            spd = 100,
            spe = 50
        )

        val normalMoveDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = highDefLowAtkStats,
            attackerTypes = listOf("Fighting"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Fighting",
            moveCategory = "physical",
            movePower = 80,
            moveName = "brick-break"
        )

        val bodyPressDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = highDefLowAtkStats,
            attackerTypes = listOf("Fighting"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Fighting",
            moveCategory = "physical",
            movePower = 80,
            moveName = "body-press"
        )

        assertTrue("Body Press should deal significantly more damage due to 200 Def vs 50 Atk", bodyPressDamage.minDamage > normalMoveDamage.minDamage * 2)
    }

    @Test
    fun testMultiscaleHalvesDamageTaken() {
        val normalDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Normal",
            moveCategory = "physical",
            movePower = 100,
            defenderAbility = null
        )

        val multiscaleDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Normal",
            moveCategory = "physical",
            movePower = 100,
            defenderAbility = "multiscale"
        )

        assertTrue("Multiscale should halve damage taken", multiscaleDamage.maxDamage < normalDamage.maxDamage * 0.6)
    }

    @Test
    fun testWeatherSunAndRainMultipliers() {
        val fireNeutral = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Fire",
            moveCategory = "special",
            movePower = 90,
            clima = "Ninguno"
        )

        val fireInSun = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Fire",
            moveCategory = "special",
            movePower = 90,
            clima = "Sol"
        )

        val fireInRain = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Normal"),
            moveType = "Fire",
            moveCategory = "special",
            movePower = 90,
            clima = "Lluvia"
        )

        assertTrue("Fire in Sun should deal ~1.5x damage", fireInSun.minDamage > fireNeutral.minDamage * 1.4)
        assertTrue("Fire in Rain should deal ~0.5x damage", fireInRain.maxDamage < fireNeutral.maxDamage * 0.6)
    }

    @Test
    fun testSandstormBoostsSpecialDefenseForRockType() {
        val normalWeatherSpecialDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Rock"),
            moveType = "Normal",
            moveCategory = "special",
            movePower = 80,
            clima = "Ninguno"
        )

        val sandstormSpecialDamage = DamageCalculator.calculateDamage(
            attackerLevel = 50,
            attackerStats = defaultAttackerStats,
            attackerTypes = listOf("Normal"),
            defenderStats = defaultDefenderStats,
            defenderTypes = listOf("Rock"),
            moveType = "Normal",
            moveCategory = "special",
            movePower = 80,
            clima = "Tormenta Arena"
        )

        assertTrue(
            "Rock-type should take reduced special damage in Sandstorm due to 1.5x SpD",
            sandstormSpecialDamage.maxDamage < normalWeatherSpecialDamage.maxDamage
        )
    }
}
