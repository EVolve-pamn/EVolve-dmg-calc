package com.pamn.evolve.data.repository

import com.pamn.evolve.data.local.catalog.dao.CatalogDao
import com.pamn.evolve.data.local.user.dao.UserDataDao
import com.pamn.evolve.data.local.user.entity.PokeBoxPokemonCrossRef
import com.pamn.evolve.data.local.user.entity.PokemonEntity
import com.pamn.evolve.data.local.user.entity.TeamEntity
import com.pamn.evolve.data.PokemonSpecies
import com.pamn.evolve.data.model.Gender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.Flow

/** User-owned Pokémon, teams and box data stay separate from the downloadable base catalog. */
class UserDataRepository(
    private val userDao: UserDataDao,
    private val catalogDao: CatalogDao,
) {
    data class PokemonEditData(val pokemon: PokemonEntity, val moveIds: List<Int>)

    /** Emits the user's Pokémon whenever the Room table changes. */
    fun observePokemon(): Flow<List<PokemonEntity>> = userDao.observePokemon()
    fun observePokemonWithRelations() = userDao.observePokemonWithRelations()
    fun observePokeBoxEntries() = userDao.observePokeBoxEntries()

    suspend fun getPokemonForEdit(id: Int): PokemonEditData? = withContext(Dispatchers.IO) {
        val pokemon = userDao.getPokemon(id) ?: return@withContext null
        PokemonEditData(pokemon, userDao.getPokemonMoveIds(id))
    }

    suspend fun savePokemon(pokemon: PokemonEntity, moveIds: List<Int>): Int = withContext(Dispatchers.IO) {
        require(pokemon.id == 0) { "New Pokémon must not have an existing id" }
        validatePokemon(pokemon, moveIds)
        userDao.savePokemonWithMoves(pokemon, moveIds)
    }

    /** Creates a basic level 5 Pokémon for the selected species and inserts it into the box. */
    suspend fun createPokemonInBox(species: PokemonSpecies): Int = withContext(Dispatchers.IO) {
        require(catalogDao.speciesExists(species.id) != null) { "Species does not exist in the catalog" }
        val abilityId = userDao.possibleAbilities(species.id).firstOrNull()
            ?: error("This species has no available ability")
        val gender = userDao.possibleGenders(species.id).firstOrNull()?.let { value ->
            Gender.entries.firstOrNull { it.name == value }
        } ?: error("This species has no available gender")
        val natureId = catalogDao.firstNatureId() ?: error("The nature catalog is empty")
        val moveIds = userDao.learnset(species.id).take(4)
        require(moveIds.isNotEmpty()) { "This species has no available moves" }
        val pokemon = PokemonEntity(
            nickname = species.name,
            level = 5,
            speciesId = species.id,
            abilityId = abilityId,
            itemId = null,
            natureId = natureId,
            gender = gender,
        )
        userDao.insertPokemonIntoPokeBox(pokemon, moveIds)
    }

    suspend fun updatePokemon(pokemon: PokemonEntity, moveIds: List<Int>): Int = withContext(Dispatchers.IO) {
        require(pokemon.id > 0) { "An existing Pokémon id is required" }
        validatePokemon(pokemon, moveIds)
        userDao.updatePokemonWithMoves(pokemon, moveIds)
    }

    suspend fun duplicatePokemon(pokemonId: Int): Int = withContext(Dispatchers.IO) {
        require(pokemonId > 0) { "A valid Pokémon id is required" }
        userDao.duplicatePokemon(pokemonId)
    }

    private suspend fun validatePokemon(pokemon: PokemonEntity, moveIds: List<Int>) {
        require(pokemon.level in 1..100) { "Pokémon level must be between 1 and 100" }
        require(pokemon.nickname.isNotBlank()) { "Pokémon nickname cannot be empty" }
        require(moveIds.size in 1..4 && moveIds.distinct().size == moveIds.size) { "A Pokémon must have one to four different moves" }
        val ivValues = listOf(pokemon.ivs.hp, pokemon.ivs.atk, pokemon.ivs.def, pokemon.ivs.spa, pokemon.ivs.spd, pokemon.ivs.spe)
        require(ivValues.all { it in 0..31 }) { "IVs must be between 0 and 31" }
        val evValues = listOf(pokemon.evs.hp, pokemon.evs.atk, pokemon.evs.def, pokemon.evs.spa, pokemon.evs.spd, pokemon.evs.spe)
        require(evValues.all { it in 0..252 } && evValues.sum() <= 510) { "EVs must be at most 252 per stat and 510 total" }
        require(catalogDao.speciesExists(pokemon.speciesId) != null) { "Species does not exist in the catalog" }
        require(catalogDao.natureExists(pokemon.natureId) != null) { "Nature does not exist in the catalog" }
        require(pokemon.itemId == null || catalogDao.itemExists(pokemon.itemId) != null) { "Item does not exist in the catalog" }
        require(pokemon.abilityId in userDao.possibleAbilities(pokemon.speciesId)) { "Ability is not available for this species" }
        require(pokemon.gender.name in userDao.possibleGenders(pokemon.speciesId)) { "Gender is not available for this species" }
        val learnset = userDao.learnset(pokemon.speciesId).toSet()
        require(moveIds.all { it in learnset }) { "Every selected move must belong to this species' learnset" }
    }

    suspend fun createTeam(name: String): Long = withContext(Dispatchers.IO) {
        require(name.isNotBlank()) { "Team name cannot be empty" }
        userDao.insertTeam(TeamEntity(name = name.trim()))
    }

    suspend fun addPokemonToTeam(teamId: Int, pokemonId: Int): Boolean = withContext(Dispatchers.IO) {
        userDao.addPokemonToTeam(teamId, pokemonId)
    }

    suspend fun removePokemonFromTeam(teamId: Int, pokemonId: Int) = withContext(Dispatchers.IO) {
        userDao.removePokemonFromTeam(teamId, pokemonId)
    }

    suspend fun deletePokemon(pokemonId: Int) = withContext(Dispatchers.IO) {
        require(pokemonId > 0) { "A valid Pokémon id is required" }
        check(userDao.deletePokemonById(pokemonId) == 1) { "Pokémon was not found" }
    }

    suspend fun deleteTeam(team: TeamEntity) = withContext(Dispatchers.IO) {
        userDao.deleteTeam(team)
    }

    fun observeTeams() = userDao.observeTeamsWithPokemon()
    fun observeTeamPokemonOrder() = userDao.observeTeamPokemonOrder()
    fun observePokeBox() = userDao.observePokeBox()

    suspend fun reorderTeamPokemon(teamId: Int, pokemonIds: List<Int>) = withContext(Dispatchers.IO) {
        require(teamId > 0) { "A valid team id is required" }
        userDao.reorderTeamPokemon(teamId, pokemonIds)
    }

    suspend fun reorderPokeBox(pokemonIds: List<Int>) = withContext(Dispatchers.IO) {
        userDao.reorderPokeBox(pokemonIds)
    }

    suspend fun addPokemonToBox(pokemonId: Int) = withContext(Dispatchers.IO) {
        userDao.addPokemonToPokeBox(pokemonId)
    }

    suspend fun removePokemonFromBox(pokemonId: Int) = withContext(Dispatchers.IO) {
        userDao.removePokemonFromBox(pokemonId)
    }
}
