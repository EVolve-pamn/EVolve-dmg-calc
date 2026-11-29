package com.pamn.evolve.data.repository

import com.pamn.evolve.data.local.dao.PokemonCajaDao
import com.pamn.evolve.data.local.entity.PokemonCajaEntity
import com.pamn.evolve.data.local.entity.UsuarioEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PokemonCajaRepository(
    private val dao: PokemonCajaDao,
) {

    suspend fun registrarUsuario(nombreUsuario: String, email: String): Long {
        return withContext(Dispatchers.IO) {
            val usuario = UsuarioEntity(
                nombreUsuario = nombreUsuario,
                email = email,
            )
            dao.insertUsuario(usuario)
        }
    }

    suspend fun obtenerUsuarioPorEmail(email: String): UsuarioEntity? {
        return withContext(Dispatchers.IO) {
            dao.getUsuarioPorEmail(email)
        }
    }

    suspend fun eliminarUsuario(usuario: UsuarioEntity) {
        withContext(Dispatchers.IO) {
            dao.deleteUsuario(usuario)
        }
    }

    fun observarCajaDeUsuario(usuarioId: Int): Flow<List<PokemonCajaEntity>> {
        return dao.getPokemonsPorUsuario(usuarioId)
    }

    suspend fun guardarPokemonEnCaja(pokemon: PokemonCajaEntity) {
        withContext(Dispatchers.IO) {
            dao.upsertPokemon(pokemon)
        }
    }

    suspend fun eliminarPokemonDeCaja(pokemon: PokemonCajaEntity) {
        withContext(Dispatchers.IO) {
            dao.deletePokemon(pokemon)
        }
    }
}
