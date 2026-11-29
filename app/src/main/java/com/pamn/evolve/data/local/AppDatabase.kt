package com.pamn.evolve.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.pamn.evolve.data.local.dao.PokemonCajaDao
import com.pamn.evolve.data.local.entity.PokemonCajaEntity
import com.pamn.evolve.data.local.entity.UsuarioEntity

@Database(
    entities = [
        UsuarioEntity::class,
        PokemonCajaEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun pokemonCajaDao(): PokemonCajaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "evolve_database",
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
