package com.pamn.evolve.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.pamn.evolve.data.local.entity.PokemonCajaEntity
import com.pamn.evolve.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonCajaDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUsuario(usuario: UsuarioEntity): Long

    @Delete
    suspend fun deleteUsuario(usuario: UsuarioEntity)

    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun getUsuarioPorEmail(email: String): UsuarioEntity?

    @Upsert
    suspend fun upsertPokemon(pokemon: PokemonCajaEntity)

    @Delete
    suspend fun deletePokemon(pokemon: PokemonCajaEntity)

    @Query("SELECT * FROM pokemons_caja WHERE usuarioId = :usuarioId")
    fun getPokemonsPorUsuario(usuarioId: Int): Flow<List<PokemonCajaEntity>>
}
