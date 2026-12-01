package com.pamn.evolve.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pamn.evolve.data.local.catalog.dao.CatalogDao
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
import com.pamn.evolve.data.local.converter.DatabaseConverters
import com.pamn.evolve.data.local.user.dao.UserDataDao
import com.pamn.evolve.data.local.user.entity.PokeBoxEntity
import com.pamn.evolve.data.local.user.entity.PokeBoxPokemonCrossRef
import com.pamn.evolve.data.local.user.entity.PokemonEntity
import com.pamn.evolve.data.local.user.entity.PokemonMoveCrossRef
import com.pamn.evolve.data.local.user.entity.TeamEntity
import com.pamn.evolve.data.local.user.entity.TeamPokemonCrossRef

@Database(
    entities = [
        SpeciesEntity::class, MoveEntity::class, AbilityEntity::class, ItemEntity::class, NatureEntity::class,
        SpeciesTypeCrossRef::class, SpeciesMoveCrossRef::class, SpeciesAbilityCrossRef::class,
        SpeciesGenderCrossRef::class, CatalogSyncEntity::class,
        PokemonEntity::class, PokemonMoveCrossRef::class, TeamEntity::class,
        TeamPokemonCrossRef::class, PokeBoxEntity::class, PokeBoxPokemonCrossRef::class,
    ],
    version = 4,
    exportSchema = false,
)
@TypeConverters(DatabaseConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao
    abstract fun userDataDao(): UserDataDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS species (id INTEGER NOT NULL, name TEXT NOT NULL, base_hp INTEGER NOT NULL, base_atk INTEGER NOT NULL, base_def INTEGER NOT NULL, base_spa INTEGER NOT NULL, base_spd INTEGER NOT NULL, base_spe INTEGER NOT NULL, boxSpritePath TEXT, battleFrontSpritePath TEXT, battleBackSpritePath TEXT, PRIMARY KEY(id))")
                db.execSQL("CREATE TABLE IF NOT EXISTS moves (id INTEGER NOT NULL, name TEXT NOT NULL, type TEXT NOT NULL, category TEXT NOT NULL, basePower INTEGER, accuracy INTEGER, pp INTEGER, priority INTEGER NOT NULL, flags TEXT NOT NULL, effect TEXT NOT NULL, PRIMARY KEY(id))")
                db.execSQL("CREATE TABLE IF NOT EXISTS abilities (id INTEGER NOT NULL, name TEXT NOT NULL, effect TEXT NOT NULL, PRIMARY KEY(id))")
                db.execSQL("CREATE TABLE IF NOT EXISTS items (id INTEGER NOT NULL, name TEXT NOT NULL, category TEXT NOT NULL, flags TEXT NOT NULL, effect TEXT NOT NULL, PRIMARY KEY(id))")
                db.execSQL("CREATE TABLE IF NOT EXISTS natures (id INTEGER NOT NULL, name TEXT NOT NULL, increasedStat TEXT, decreasedStat TEXT, PRIMARY KEY(id))")
                db.execSQL("CREATE TABLE IF NOT EXISTS species_types (speciesId INTEGER NOT NULL, type TEXT NOT NULL, PRIMARY KEY(speciesId, type), FOREIGN KEY(speciesId) REFERENCES species(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_species_types_speciesId ON species_types (speciesId)")
                db.execSQL("CREATE TABLE IF NOT EXISTS species_moves (speciesId INTEGER NOT NULL, moveId INTEGER NOT NULL, PRIMARY KEY(speciesId, moveId), FOREIGN KEY(speciesId) REFERENCES species(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(moveId) REFERENCES moves(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_species_moves_speciesId ON species_moves (speciesId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_species_moves_moveId ON species_moves (moveId)")
                db.execSQL("CREATE TABLE IF NOT EXISTS species_abilities (speciesId INTEGER NOT NULL, abilityId INTEGER NOT NULL, PRIMARY KEY(speciesId, abilityId), FOREIGN KEY(speciesId) REFERENCES species(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(abilityId) REFERENCES abilities(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_species_abilities_speciesId ON species_abilities (speciesId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_species_abilities_abilityId ON species_abilities (abilityId)")
                db.execSQL("CREATE TABLE IF NOT EXISTS species_genders (speciesId INTEGER NOT NULL, gender TEXT NOT NULL, PRIMARY KEY(speciesId, gender), FOREIGN KEY(speciesId) REFERENCES species(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_species_genders_speciesId ON species_genders (speciesId)")
                db.execSQL("CREATE TABLE IF NOT EXISTS catalog_sync (id INTEGER NOT NULL, syncedAtMillis INTEGER NOT NULL, dataVersion INTEGER NOT NULL, PRIMARY KEY(id))")
                db.execSQL("CREATE TABLE IF NOT EXISTS pokemon (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nickname TEXT NOT NULL, level INTEGER NOT NULL, speciesId INTEGER NOT NULL, abilityId INTEGER NOT NULL, itemId INTEGER, natureId INTEGER NOT NULL, gender TEXT NOT NULL, iv_hp INTEGER NOT NULL, iv_atk INTEGER NOT NULL, iv_def INTEGER NOT NULL, iv_spa INTEGER NOT NULL, iv_spd INTEGER NOT NULL, iv_spe INTEGER NOT NULL, ev_hp INTEGER NOT NULL, ev_atk INTEGER NOT NULL, ev_def INTEGER NOT NULL, ev_spa INTEGER NOT NULL, ev_spd INTEGER NOT NULL, ev_spe INTEGER NOT NULL, FOREIGN KEY(speciesId) REFERENCES species(id) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(abilityId) REFERENCES abilities(id) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(itemId) REFERENCES items(id) ON UPDATE NO ACTION ON DELETE SET NULL, FOREIGN KEY(natureId) REFERENCES natures(id) ON UPDATE NO ACTION ON DELETE RESTRICT)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_pokemon_speciesId ON pokemon (speciesId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_pokemon_abilityId ON pokemon (abilityId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_pokemon_itemId ON pokemon (itemId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_pokemon_natureId ON pokemon (natureId)")
                db.execSQL("CREATE TABLE IF NOT EXISTS pokemon_moves (pokemonId INTEGER NOT NULL, moveId INTEGER NOT NULL, slot INTEGER NOT NULL, PRIMARY KEY(pokemonId, slot), FOREIGN KEY(pokemonId) REFERENCES pokemon(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(moveId) REFERENCES moves(id) ON UPDATE NO ACTION ON DELETE RESTRICT)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_pokemon_moves_pokemonId ON pokemon_moves (pokemonId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_pokemon_moves_moveId ON pokemon_moves (moveId)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_pokemon_moves_pokemonId_moveId ON pokemon_moves (pokemonId, moveId)")
                db.execSQL("CREATE TABLE IF NOT EXISTS teams (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS team_pokemon (teamId INTEGER NOT NULL, pokemonId INTEGER NOT NULL, slot INTEGER NOT NULL, PRIMARY KEY(teamId, pokemonId), FOREIGN KEY(teamId) REFERENCES teams(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(pokemonId) REFERENCES pokemon(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_team_pokemon_teamId ON team_pokemon (teamId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_team_pokemon_pokemonId ON team_pokemon (pokemonId)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_team_pokemon_teamId_slot ON team_pokemon (teamId, slot)")
                db.execSQL("CREATE TABLE IF NOT EXISTS poke_box (id INTEGER NOT NULL, name TEXT NOT NULL, PRIMARY KEY(id))")
                db.execSQL("CREATE TABLE IF NOT EXISTS poke_box_pokemon (boxId INTEGER NOT NULL, pokemonId INTEGER NOT NULL, position INTEGER NOT NULL, PRIMARY KEY(boxId, pokemonId), FOREIGN KEY(boxId) REFERENCES poke_box(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(pokemonId) REFERENCES pokemon(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_poke_box_pokemon_boxId ON poke_box_pokemon (boxId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_poke_box_pokemon_pokemonId ON poke_box_pokemon (pokemonId)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_poke_box_pokemon_boxId_position ON poke_box_pokemon (boxId, position)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE items_new (id INTEGER NOT NULL, name TEXT NOT NULL, category TEXT NOT NULL, attributes TEXT NOT NULL, effect TEXT NOT NULL, PRIMARY KEY(id))")
                db.execSQL("INSERT INTO items_new (id, name, category, attributes, effect) SELECT id, name, category, flags, effect FROM items")
                db.execSQL("DROP TABLE items")
                db.execSQL("ALTER TABLE items_new RENAME TO items")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS pokemons_caja")
                db.execSQL("DROP TABLE IF EXISTS usuarios")
            }
        }

        fun getInstance(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "evolve_database")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
                .also { INSTANCE = it }
        }
    }
}
