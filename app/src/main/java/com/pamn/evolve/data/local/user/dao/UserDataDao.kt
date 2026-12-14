package com.pamn.evolve.data.local.user.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.pamn.evolve.data.local.user.entity.PokeBoxEntity
import com.pamn.evolve.data.local.user.entity.PokeBoxPokemonCrossRef
import com.pamn.evolve.data.local.user.entity.PokemonEntity
import com.pamn.evolve.data.local.user.entity.PokemonMoveCrossRef
import com.pamn.evolve.data.local.user.entity.TeamEntity
import com.pamn.evolve.data.local.user.entity.TeamPokemonCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDataDao {
    @Query("SELECT * FROM pokemon ORDER BY id DESC") fun observePokemon(): Flow<List<PokemonEntity>>
    @Transaction
    @Query("SELECT * FROM pokemon ORDER BY id DESC")
    fun observePokemonWithRelations(): Flow<List<PokemonWithRelations>>
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertPokemon(pokemon: PokemonEntity): Long
    @Update suspend fun updatePokemon(pokemon: PokemonEntity): Int
    @Delete suspend fun deletePokemon(pokemon: PokemonEntity)
    @Query("DELETE FROM pokemon WHERE id = :pokemonId") suspend fun deletePokemonById(pokemonId: Int): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun savePokemonMoves(moves: List<PokemonMoveCrossRef>)
    @Query("DELETE FROM pokemon_moves WHERE pokemonId = :pokemonId") suspend fun clearPokemonMoves(pokemonId: Int)
    @Query("SELECT moveId FROM pokemon_moves WHERE pokemonId = :pokemonId ORDER BY slot") suspend fun getPokemonMoveIds(pokemonId: Int): List<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertTeam(team: TeamEntity): Long
    @Delete suspend fun deleteTeam(team: TeamEntity)
    @Query("SELECT * FROM teams ORDER BY name") fun observeTeams(): Flow<List<TeamEntity>>
    @Transaction
    @Query("SELECT * FROM teams ORDER BY name")
    fun observeTeamsWithPokemon(): Flow<List<TeamWithPokemon>>
    @Query("SELECT COUNT(*) FROM team_pokemon WHERE teamId = :teamId") suspend fun teamPokemonCount(teamId: Int): Int
    @Query("SELECT EXISTS(SELECT 1 FROM team_pokemon WHERE teamId = :teamId AND pokemonId = :pokemonId)")
    suspend fun isPokemonInTeam(teamId: Int, pokemonId: Int): Boolean
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun saveTeamPokemon(refs: List<TeamPokemonCrossRef>)
    @Query("SELECT * FROM team_pokemon WHERE teamId = :teamId ORDER BY slot")
    suspend fun getTeamPokemonOrder(teamId: Int): List<TeamPokemonCrossRef>
    @Query("SELECT * FROM team_pokemon ORDER BY teamId, slot")
    fun observeTeamPokemonOrder(): Flow<List<TeamPokemonCrossRef>>
    @Query("UPDATE team_pokemon SET slot = slot + 100000 WHERE teamId = :teamId")
    suspend fun moveTeamSlotsToTemporaryRange(teamId: Int)
    @Query("UPDATE team_pokemon SET slot = :slot WHERE teamId = :teamId AND pokemonId = :pokemonId")
    suspend fun setTeamPokemonSlot(teamId: Int, pokemonId: Int, slot: Int)
    @Transaction
    suspend fun reorderTeamPokemon(teamId: Int, pokemonIds: List<Int>) {
        val currentIds = getTeamPokemonOrder(teamId).map { it.pokemonId }
        require(currentIds.size == pokemonIds.size && currentIds.toSet() == pokemonIds.toSet()) {
            "The reordered team must contain each current Pokémon exactly once"
        }
        moveTeamSlotsToTemporaryRange(teamId)
        pokemonIds.forEachIndexed { slot, pokemonId -> setTeamPokemonSlot(teamId, pokemonId, slot) }
    }
    @Query("DELETE FROM team_pokemon WHERE teamId = :teamId") suspend fun clearTeam(teamId: Int)
    @Query("DELETE FROM team_pokemon WHERE teamId = :teamId AND pokemonId = :pokemonId")
    suspend fun removePokemonFromTeam(teamId: Int, pokemonId: Int)

    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun ensurePokeBox(box: PokeBoxEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addPokemonToBox(ref: PokeBoxPokemonCrossRef)
    @Delete suspend fun removePokemonFromBox(ref: PokeBoxPokemonCrossRef)
    @Query("DELETE FROM poke_box_pokemon WHERE boxId = 1 AND pokemonId = :pokemonId")
    suspend fun removePokemonFromBox(pokemonId: Int)
    @Query("SELECT * FROM poke_box WHERE id = 1") suspend fun getPokeBox(): PokeBoxEntity?
    @Transaction
    @Query("SELECT * FROM poke_box WHERE id = 1")
    fun observePokeBox(): Flow<PokeBoxWithPokemon?>
    @Query("SELECT * FROM poke_box_pokemon WHERE boxId = 1 ORDER BY position")
    fun observePokeBoxEntries(): Flow<List<PokeBoxPokemonCrossRef>>
    @Query("SELECT * FROM poke_box_pokemon WHERE boxId = 1 ORDER BY position")
    suspend fun getPokeBoxOrder(): List<PokeBoxPokemonCrossRef>
    @Query("UPDATE poke_box_pokemon SET position = position + 100000 WHERE boxId = 1")
    suspend fun moveBoxPositionsToTemporaryRange()
    @Query("UPDATE poke_box_pokemon SET position = :position WHERE boxId = 1 AND pokemonId = :pokemonId")
    suspend fun setPokeBoxPokemonPosition(pokemonId: Int, position: Int)
    @Transaction
    suspend fun reorderPokeBox(pokemonIds: List<Int>) {
        require(pokemonIds.distinct().size == pokemonIds.size) { "A Pokémon cannot appear twice in the box order" }
        ensurePokeBox(PokeBoxEntity())
        val existingIds = getPokeBoxOrder().map { it.pokemonId }.toSet()
        var nextPosition = nextBoxPosition()
        pokemonIds.filterNot { it in existingIds }.forEach { pokemonId ->
            addPokemonToBox(PokeBoxPokemonCrossRef(pokemonId = pokemonId, position = nextPosition++))
        }
        val currentIds = getPokeBoxOrder().map { it.pokemonId }
        require(currentIds.size == pokemonIds.size && currentIds.toSet() == pokemonIds.toSet()) {
            "The reordered box must contain each current Pokémon exactly once"
        }
        moveBoxPositionsToTemporaryRange()
        pokemonIds.forEachIndexed { position, pokemonId -> setPokeBoxPokemonPosition(pokemonId, position) }
    }

    @Query("SELECT * FROM pokemon WHERE id = :id LIMIT 1") suspend fun getPokemon(id: Int): PokemonEntity?
    @Transaction
    @Query("SELECT * FROM pokemon WHERE id = :id LIMIT 1")
    suspend fun getPokemonWithRelations(id: Int): PokemonWithRelations?

    @Query("SELECT moveId FROM species_moves WHERE speciesId = :speciesId ORDER BY moveId") suspend fun learnset(speciesId: Int): List<Int>
    @Query("SELECT abilityId FROM species_abilities WHERE speciesId = :speciesId") suspend fun possibleAbilities(speciesId: Int): List<Int>
    @Query("SELECT gender FROM species_genders WHERE speciesId = :speciesId") suspend fun possibleGenders(speciesId: Int): List<String>

    @Transaction
    suspend fun savePokemonWithMoves(pokemon: PokemonEntity, moveIds: List<Int>): Int {
        val pokemonId = if (pokemon.id == 0) insertPokemon(pokemon).toInt() else {
            check(updatePokemon(pokemon) == 1) { "Pokémon was not found" }
            pokemon.id
        }
        clearPokemonMoves(pokemonId)
        if (moveIds.isNotEmpty()) savePokemonMoves(moveIds.mapIndexed { slot, moveId -> PokemonMoveCrossRef(pokemonId, moveId, slot) })
        return pokemonId
    }

    @Transaction
    suspend fun updatePokemonWithMoves(pokemon: PokemonEntity, moveIds: List<Int>): Int {
        require(pokemon.id > 0) { "An existing Pokémon id is required" }
        check(updatePokemon(pokemon) == 1) { "Pokémon was not found" }
        clearPokemonMoves(pokemon.id)
        if (moveIds.isNotEmpty()) {
            savePokemonMoves(moveIds.mapIndexed { slot, moveId -> PokemonMoveCrossRef(pokemon.id, moveId, slot) })
        }
        return pokemon.id
    }

    @Transaction
    suspend fun duplicatePokemon(pokemonId: Int): Int {
        val original = checkNotNull(getPokemon(pokemonId)) { "Pokémon was not found" }
        val originalMoveIds = getPokemonMoveIds(pokemonId)
        val newPokemonId = insertPokemon(original.copy(id = 0)).toInt()
        if (originalMoveIds.isNotEmpty()) {
            savePokemonMoves(originalMoveIds.mapIndexed { slot, moveId ->
                PokemonMoveCrossRef(pokemonId = newPokemonId, moveId = moveId, slot = slot)
            })
        }
        return newPokemonId
    }

    @Transaction
    suspend fun addPokemonToTeam(teamId: Int, pokemonId: Int): Boolean {
        if (isPokemonInTeam(teamId, pokemonId)) return false
        if (teamPokemonCount(teamId) >= 6) return false
        val slot = nextTeamSlot(teamId)
        saveTeamPokemon(listOf(TeamPokemonCrossRef(teamId, pokemonId, slot)))
        return true
    }

    @Query("SELECT COALESCE(MAX(slot), -1) + 1 FROM team_pokemon WHERE teamId = :teamId")
    suspend fun nextTeamSlot(teamId: Int): Int

    @Transaction
    suspend fun addPokemonToPokeBox(pokemonId: Int) {
        ensurePokeBox(PokeBoxEntity())
        val position = nextBoxPosition()
        addPokemonToBox(PokeBoxPokemonCrossRef(pokemonId = pokemonId, position = position))
    }

    @Transaction
    suspend fun insertPokemonIntoPokeBox(pokemon: PokemonEntity, moveIds: List<Int>): Int {
        val pokemonId = savePokemonWithMoves(pokemon, moveIds)
        addPokemonToPokeBox(pokemonId)
        return pokemonId
    }

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM poke_box_pokemon WHERE boxId = 1")
    suspend fun nextBoxPosition(): Int
}
