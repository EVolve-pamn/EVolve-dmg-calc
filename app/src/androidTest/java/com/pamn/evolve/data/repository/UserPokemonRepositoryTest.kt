package com.pamn.evolve.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pamn.evolve.data.local.AppDatabase
import com.pamn.evolve.data.local.catalog.entity.AbilityEntity
import com.pamn.evolve.data.local.catalog.entity.ItemEntity
import com.pamn.evolve.data.local.catalog.entity.MoveEntity
import com.pamn.evolve.data.local.catalog.entity.NatureEntity
import com.pamn.evolve.data.local.catalog.entity.SpeciesAbilityCrossRef
import com.pamn.evolve.data.local.catalog.entity.SpeciesEntity
import com.pamn.evolve.data.local.catalog.entity.SpeciesGenderCrossRef
import com.pamn.evolve.data.local.catalog.entity.SpeciesMoveCrossRef
import com.pamn.evolve.data.model.Category
import com.pamn.evolve.data.model.Gender
import com.pamn.evolve.data.model.Stats
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UserPokemonRepositoryTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: UserDataRepository

    @Before
    fun setUp() = runBlocking {
        val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = UserDataRepository(database.userDataDao(), database.catalogDao())
        seedCatalog()
    }

    @After
    fun tearDown() {
        if (::database.isInitialized) database.close()
    }

    @Test
    fun create_savesPokemonWithGeneratedIdAndSelectedMoves() = runBlocking {
        val pokemonId = repository.savePokemon(newPokemon(), listOf(MOVE_ID))

        assertTrue(pokemonId > 0)
        val saved = repository.observePokemon().first().single()
        assertEquals(pokemonId, saved.id)
        assertEquals(newPokemon(), saved.copy(id = 0))
        assertEquals(listOf(MOVE_ID), database.userDataDao().getPokemonMoveIds(pokemonId))
    }

    @Test
    fun edit_updatesOnlyTargetRecordAndReplacesItsFieldsAndMoves() = runBlocking {
        val targetId = repository.savePokemon(newPokemon(), listOf(MOVE_ID))
        val otherId = repository.savePokemon(newPokemon().copy(nickname = "Otro"), listOf(OTHER_MOVE_ID))
        val originalOther = database.userDataDao().getPokemon(otherId)
        val changed = database.userDataDao().getPokemon(targetId)!!.copy(
            nickname = "Apodo cambiado",
            level = 72,
            itemId = ITEM_ID,
            ivs = Stats(hp = 0, atk = 1, def = 2, spa = 3, spd = 4, spe = 5),
            evs = Stats(hp = 252, atk = 100, def = 0, spa = 0, spd = 0, spe = 0),
        )

        assertEquals(targetId, repository.updatePokemon(changed, listOf(OTHER_MOVE_ID)))

        val saved = repository.observePokemon().first().associateBy { it.id }
        assertEquals(2, saved.size)
        assertEquals(changed, saved[targetId])
        assertEquals(originalOther, saved[otherId])
        assertEquals(listOf(OTHER_MOVE_ID), database.userDataDao().getPokemonMoveIds(targetId))
        assertEquals(listOf(OTHER_MOVE_ID), database.userDataDao().getPokemonMoveIds(otherId))
    }

    @Test
    fun edit_missingIdFailsWithoutCreatingRecord() = runBlocking {
        val originalId = repository.savePokemon(newPokemon(), listOf(MOVE_ID))
        val missing = newPokemon().copy(id = 999_999)

        val failure = runCatching { repository.updatePokemon(missing, listOf(MOVE_ID)) }.exceptionOrNull()

        assertNotNull(failure)
        assertEquals(listOf(originalId), repository.observePokemon().first().map { it.id })
    }

    @Test
    fun delete_removesTargetAndCascadesTeamAndBoxReferences() = runBlocking {
        val targetId = repository.savePokemon(newPokemon(), listOf(MOVE_ID))
        val otherId = repository.savePokemon(newPokemon().copy(nickname = "Se queda"), listOf(OTHER_MOVE_ID))
        val teamId = database.userDataDao().insertTeam(com.pamn.evolve.data.local.user.entity.TeamEntity(name = "Equipo")).toInt()
        database.userDataDao().addPokemonToTeam(teamId, targetId)
        database.userDataDao().addPokemonToTeam(teamId, otherId)
        database.userDataDao().addPokemonToPokeBox(targetId)
        database.userDataDao().addPokemonToPokeBox(otherId)

        repository.deletePokemon(targetId)

        assertEquals(listOf(otherId), repository.observePokemon().first().map { it.id })
        val team = database.userDataDao().observeTeamsWithPokemon().first().single()
        assertEquals(listOf(otherId), team.pokemon.map { it.id })
        val box = database.userDataDao().observePokeBox().first()
        assertNotNull(box)
        assertEquals(listOf(otherId), box!!.pokemon.map { it.id })
        assertTrue(database.userDataDao().getPokemonMoveIds(targetId).isEmpty())
    }

    @Test
    fun delete_missingIdReportsErrorAndLeavesOtherRecords() = runBlocking {
        val remainingId = repository.savePokemon(newPokemon(), listOf(MOVE_ID))

        val failure = runCatching { repository.deletePokemon(999_999) }.exceptionOrNull()

        assertNotNull(failure)
        assertEquals(listOf(remainingId), repository.observePokemon().first().map { it.id })
    }

    @Test
    fun duplicate_copiesAllPokemonFieldsAndMovesWithNewId() = runBlocking {
        val originalInput = newPokemon().copy(
            nickname = "Copia exacta",
            level = 83,
            itemId = ITEM_ID,
            gender = Gender.Female,
            ivs = Stats(hp = 7, atk = 11, def = 13, spa = 17, spd = 19, spe = 23),
            evs = Stats(hp = 252, atk = 128, def = 64, spa = 0, spd = 0, spe = 0),
        )
        val originalId = repository.savePokemon(originalInput, listOf(MOVE_ID, OTHER_MOVE_ID))
        val originalBefore = database.userDataDao().getPokemon(originalId)

        val duplicateId = repository.duplicatePokemon(originalId)

        assertNotEquals(originalId, duplicateId)
        val all = repository.observePokemon().first().associateBy { it.id }
        assertEquals(2, all.size)
        val originalAfter = all[originalId]
        val duplicate = all[duplicateId]
        assertEquals(originalBefore, originalAfter)
        assertEquals(originalAfter, duplicate?.copy(id = originalId))
        assertEquals(listOf(MOVE_ID, OTHER_MOVE_ID), database.userDataDao().getPokemonMoveIds(originalId))
        assertEquals(listOf(MOVE_ID, OTHER_MOVE_ID), database.userDataDao().getPokemonMoveIds(duplicateId))
    }

    @Test
    fun duplicate_missingIdFailsWithoutChangingCollection() = runBlocking {
        val existingId = repository.savePokemon(newPokemon(), listOf(MOVE_ID))

        val failure = runCatching { repository.duplicatePokemon(999_999) }.exceptionOrNull()

        assertNotNull(failure)
        assertEquals(listOf(existingId), repository.observePokemon().first().map { it.id })
    }

    private suspend fun seedCatalog() {
        val catalog = database.catalogDao()
        catalog.upsertSpecies(listOf(SpeciesEntity(
            id = SPECIES_ID,
            name = "Testmon",
            baseStats = Stats(50, 50, 50, 50, 50, 50),
            boxSpritePath = null,
            battleFrontSpritePath = null,
            battleBackSpritePath = null,
        )))
        catalog.upsertMoves(listOf(
            MoveEntity(MOVE_ID, "Test move", com.pamn.evolve.data.model.Type.Normal, Category.Physical, 40, 100, 20, 0, emptyList(), ""),
            MoveEntity(OTHER_MOVE_ID, "Other move", com.pamn.evolve.data.model.Type.Water, Category.Special, 60, 100, 15, 0, emptyList(), ""),
        ))
        catalog.upsertAbilities(listOf(AbilityEntity(ABILITY_ID, "Test ability", "")))
        catalog.upsertItems(listOf(ItemEntity(ITEM_ID, "Test item", "held-item", emptyList(), "")))
        catalog.upsertNatures(listOf(NatureEntity(NATURE_ID, "Serious", null, null)))
        catalog.insertSpeciesMoves(listOf(
            SpeciesMoveCrossRef(SPECIES_ID, MOVE_ID),
            SpeciesMoveCrossRef(SPECIES_ID, OTHER_MOVE_ID),
        ))
        catalog.insertSpeciesAbilities(listOf(SpeciesAbilityCrossRef(SPECIES_ID, ABILITY_ID)))
        catalog.insertSpeciesGenders(listOf(
            SpeciesGenderCrossRef(SPECIES_ID, Gender.Male),
            SpeciesGenderCrossRef(SPECIES_ID, Gender.Female),
        ))
    }

    private fun newPokemon() = com.pamn.evolve.data.local.user.entity.PokemonEntity(
        nickname = "Testmon",
        level = 50,
        speciesId = SPECIES_ID,
        abilityId = ABILITY_ID,
        itemId = null,
        natureId = NATURE_ID,
        gender = Gender.Male,
        ivs = Stats(31, 31, 31, 31, 31, 31),
        evs = Stats(),
    )

    private companion object {
        const val SPECIES_ID = 25
        const val MOVE_ID = 101
        const val OTHER_MOVE_ID = 102
        const val ABILITY_ID = 201
        const val ITEM_ID = 301
        const val NATURE_ID = 401
    }
}
