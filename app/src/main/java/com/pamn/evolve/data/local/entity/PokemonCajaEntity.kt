package com.pamn.evolve.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pokemons_caja",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["usuarioId"]),
    ],
)
data class PokemonCajaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val usuarioId: Int,
    val pokemonApiId: Int,
    val nombreEspecie: String,
    val mote: String? = null,
    val nivel: Int,
    val naturaleza: String,
    val habilidad: String,
    val objeto: String? = null,

    // Valores de Esfuerzo (EVs)
    val evHp: Int = 0,
    val evAtk: Int = 0,
    val evDef: Int = 0,
    val evSpa: Int = 0,
    val evSpd: Int = 0,
    val evSpe: Int = 0,

    // Valores Individuales (IVs, por defecto 31)
    val ivHp: Int = 31,
    val ivAtk: Int = 31,
    val ivDef: Int = 31,
    val ivSpa: Int = 31,
    val ivSpd: Int = 31,
    val ivSpe: Int = 31,

    // Movimientos (movimiento1 obligatorio; 2, 3 y 4 opcionales)
    val movimiento1: String,
    val movimiento2: String? = null,
    val movimiento3: String? = null,
    val movimiento4: String? = null,
)
