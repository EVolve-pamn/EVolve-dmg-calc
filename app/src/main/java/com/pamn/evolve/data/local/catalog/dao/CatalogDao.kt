package com.pamn.evolve.data.local.catalog.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.pamn.evolve.data.local.catalog.entity.AbilityEntity
import com.pamn.evolve.data.local.catalog.entity.CatalogSyncEntity
import com.pamn.evolve.data.local.catalog.entity.ItemEntity
import com.pamn.evolve.data.local.catalog.entity.MoveEntity
import com.pamn.evolve.data.local.catalog.entity.NatureEntity
import com.pamn.evolve.data.local.catalog.entity.SpeciesAbilityCrossRef
import com.pamn.evolve.data.local.catalog.entity.SpeciesEntity
import com.pamn.evolve.data.local.catalog.entity.SpeciesGenderCrossRef
import com.pamn.evolve.data.local.catalog.entity.SpeciesMoveCrossRef
import com.pamn.evolve.data.local.catalog.entity.SpeciesTypeCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogDao {
    @Query("SELECT * FROM species ORDER BY id") fun observeSpecies(): Flow<List<SpeciesEntity>>
    @Transaction
    @Query("SELECT * FROM species ORDER BY id")
    fun observeSpeciesWithRelations(): Flow<List<SpeciesWithRelations>>
    @Query("SELECT * FROM moves ORDER BY id") fun observeMoves(): Flow<List<MoveEntity>>
    @Query("SELECT * FROM abilities ORDER BY id") fun observeAbilities(): Flow<List<AbilityEntity>>
    @Query("SELECT * FROM items ORDER BY id") fun observeItems(): Flow<List<ItemEntity>>
    @Query("SELECT * FROM natures ORDER BY id") fun observeNatures(): Flow<List<NatureEntity>>

    @Query("SELECT COUNT(*) FROM species") suspend fun speciesCount(): Int
    @Query("SELECT COUNT(*) FROM moves") suspend fun moveCount(): Int
    @Query("SELECT COUNT(*) FROM abilities") suspend fun abilityCount(): Int
    @Query("SELECT COUNT(*) FROM items") suspend fun itemCount(): Int
    @Query("SELECT COUNT(*) FROM natures") suspend fun natureCount(): Int
    @Query("SELECT * FROM catalog_sync WHERE id = 1") suspend fun syncInfo(): CatalogSyncEntity?
    @Query("SELECT id FROM moves WHERE name = :name LIMIT 1") suspend fun moveIdByName(name: String): Int?
    @Query("SELECT id FROM abilities WHERE name = :name LIMIT 1") suspend fun abilityIdByName(name: String): Int?
    @Query("SELECT id FROM species WHERE id = :id LIMIT 1") suspend fun speciesExists(id: Int): Int?
    @Query("SELECT id FROM natures WHERE id = :id LIMIT 1") suspend fun natureExists(id: Int): Int?
    @Query("SELECT id FROM natures ORDER BY id LIMIT 1") suspend fun firstNatureId(): Int?
    @Query("SELECT id FROM items WHERE id = :id LIMIT 1") suspend fun itemExists(id: Int): Int?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun saveSyncInfo(sync: CatalogSyncEntity)

    @Upsert suspend fun upsertSpecies(values: List<SpeciesEntity>)
    @Upsert suspend fun upsertMoves(values: List<MoveEntity>)
    @Upsert suspend fun upsertAbilities(values: List<AbilityEntity>)
    @Upsert suspend fun upsertItems(values: List<ItemEntity>)
    @Upsert suspend fun upsertNatures(values: List<NatureEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertSpeciesTypes(values: List<SpeciesTypeCrossRef>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertSpeciesMoves(values: List<SpeciesMoveCrossRef>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertSpeciesAbilities(values: List<SpeciesAbilityCrossRef>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertSpeciesGenders(values: List<SpeciesGenderCrossRef>)

    @Query("DELETE FROM species_types") suspend fun clearSpeciesTypes()
    @Query("DELETE FROM species_moves") suspend fun clearSpeciesMoves()
    @Query("DELETE FROM species_abilities") suspend fun clearSpeciesAbilities()
    @Query("DELETE FROM species_genders") suspend fun clearSpeciesGenders()

    @Transaction
    suspend fun replaceSpeciesRelations(
        types: List<SpeciesTypeCrossRef>, moves: List<SpeciesMoveCrossRef>,
        abilities: List<SpeciesAbilityCrossRef>, genders: List<SpeciesGenderCrossRef>,
    ) {
        clearSpeciesTypes(); clearSpeciesMoves(); clearSpeciesAbilities(); clearSpeciesGenders()
        if (types.isNotEmpty()) insertSpeciesTypes(types)
        if (moves.isNotEmpty()) insertSpeciesMoves(moves)
        if (abilities.isNotEmpty()) insertSpeciesAbilities(abilities)
        if (genders.isNotEmpty()) insertSpeciesGenders(genders)
    }

    @Transaction
    suspend fun replaceCatalog(
        species: List<SpeciesEntity>, moves: List<MoveEntity>, abilities: List<AbilityEntity>,
        items: List<ItemEntity>, natures: List<NatureEntity>,
        types: List<SpeciesTypeCrossRef>, speciesMoves: List<SpeciesMoveCrossRef>,
        speciesAbilities: List<SpeciesAbilityCrossRef>, genders: List<SpeciesGenderCrossRef>,
        sync: CatalogSyncEntity,
    ) {
        upsertMoves(moves)
        upsertAbilities(abilities)
        upsertItems(items)
        upsertNatures(natures)
        upsertSpecies(species)
        replaceSpeciesRelations(types, speciesMoves, speciesAbilities, genders)
        saveSyncInfo(sync)
    }
}
