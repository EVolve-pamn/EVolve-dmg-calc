package com.pamn.evolve.data.local.user.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pamn.evolve.data.local.catalog.entity.AbilityEntity
import com.pamn.evolve.data.local.catalog.entity.ItemEntity
import com.pamn.evolve.data.local.catalog.entity.MoveEntity
import com.pamn.evolve.data.local.catalog.entity.NatureEntity
import com.pamn.evolve.data.local.catalog.entity.SpeciesEntity
import com.pamn.evolve.data.model.Gender
import com.pamn.evolve.data.model.Stats

@Entity(
    tableName = "pokemon",
    foreignKeys = [
        ForeignKey(entity = SpeciesEntity::class, parentColumns = ["id"], childColumns = ["speciesId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = AbilityEntity::class, parentColumns = ["id"], childColumns = ["abilityId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = ItemEntity::class, parentColumns = ["id"], childColumns = ["itemId"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = NatureEntity::class, parentColumns = ["id"], childColumns = ["natureId"], onDelete = ForeignKey.RESTRICT),
    ],
    indices = [Index("speciesId"), Index("abilityId"), Index("itemId"), Index("natureId")],
)
data class PokemonEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nickname: String,
    val level: Int,
    val speciesId: Int,
    val abilityId: Int,
    val itemId: Int?,
    val natureId: Int,
    val gender: Gender,
    @Embedded(prefix = "iv_") val ivs: Stats = Stats(31, 31, 31, 31, 31, 31),
    @Embedded(prefix = "ev_") val evs: Stats = Stats(),
)

@Entity(
    tableName = "pokemon_moves",
    primaryKeys = ["pokemonId", "slot"],
    foreignKeys = [
        ForeignKey(entity = PokemonEntity::class, parentColumns = ["id"], childColumns = ["pokemonId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = MoveEntity::class, parentColumns = ["id"], childColumns = ["moveId"], onDelete = ForeignKey.RESTRICT),
    ],
    indices = [Index("pokemonId"), Index("moveId"), Index(value = ["pokemonId", "moveId"], unique = true)],
)
data class PokemonMoveCrossRef(val pokemonId: Int, val moveId: Int, val slot: Int)

@Entity(tableName = "teams")
data class TeamEntity(@PrimaryKey(autoGenerate = true) val id: Int = 0, val name: String)

@Entity(
    tableName = "team_pokemon",
    primaryKeys = ["teamId", "pokemonId"],
    foreignKeys = [
        ForeignKey(entity = TeamEntity::class, parentColumns = ["id"], childColumns = ["teamId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = PokemonEntity::class, parentColumns = ["id"], childColumns = ["pokemonId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("teamId"), Index("pokemonId"), Index(value = ["teamId", "slot"], unique = true)],
)
data class TeamPokemonCrossRef(val teamId: Int, val pokemonId: Int, val slot: Int)

@Entity(tableName = "poke_box")
data class PokeBoxEntity(@PrimaryKey val id: Int = 1, val name: String = "Pokémon Box")

@Entity(
    tableName = "poke_box_pokemon",
    primaryKeys = ["boxId", "pokemonId"],
    foreignKeys = [
        ForeignKey(entity = PokeBoxEntity::class, parentColumns = ["id"], childColumns = ["boxId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = PokemonEntity::class, parentColumns = ["id"], childColumns = ["pokemonId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("boxId"), Index("pokemonId"), Index(value = ["boxId", "position"], unique = true)],
)
data class PokeBoxPokemonCrossRef(val boxId: Int = 1, val pokemonId: Int, val position: Int)
