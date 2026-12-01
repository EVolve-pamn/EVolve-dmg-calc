package com.pamn.evolve.data.local.catalog.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pamn.evolve.data.model.Category
import com.pamn.evolve.data.model.Gender
import com.pamn.evolve.data.model.Type
import com.pamn.evolve.data.model.StatKey
import com.pamn.evolve.data.model.Stats

@Entity(tableName = "species")
data class SpeciesEntity(
    @PrimaryKey val id: Int,
    val name: String,
    @Embedded(prefix = "base_") val baseStats: Stats,
    val boxSpritePath: String?,
    val battleFrontSpritePath: String?,
    val battleBackSpritePath: String?,
)

@Entity(tableName = "moves")
data class MoveEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val type: Type,
    val category: Category,
    val basePower: Int?,
    val accuracy: Int?,
    val pp: Int?,
    val priority: Int,
    val flags: List<String>,
    val effect: String,
)

@Entity(tableName = "abilities")
data class AbilityEntity(@PrimaryKey val id: Int, val name: String, val effect: String)

@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val category: String,
    val attributes: List<String>,
    val effect: String,
)

@Entity(tableName = "natures")
data class NatureEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val increasedStat: StatKey?,
    val decreasedStat: StatKey?,
)

@Entity(
    tableName = "species_types",
    primaryKeys = ["speciesId", "type"],
    foreignKeys = [ForeignKey(entity = SpeciesEntity::class, parentColumns = ["id"], childColumns = ["speciesId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("speciesId")],
)
data class SpeciesTypeCrossRef(val speciesId: Int, val type: Type)

@Entity(
    tableName = "species_moves",
    primaryKeys = ["speciesId", "moveId"],
    foreignKeys = [
        ForeignKey(entity = SpeciesEntity::class, parentColumns = ["id"], childColumns = ["speciesId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = MoveEntity::class, parentColumns = ["id"], childColumns = ["moveId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("speciesId"), Index("moveId")],
)
data class SpeciesMoveCrossRef(val speciesId: Int, val moveId: Int)

@Entity(
    tableName = "species_abilities",
    primaryKeys = ["speciesId", "abilityId"],
    foreignKeys = [
        ForeignKey(entity = SpeciesEntity::class, parentColumns = ["id"], childColumns = ["speciesId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = AbilityEntity::class, parentColumns = ["id"], childColumns = ["abilityId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("speciesId"), Index("abilityId")],
)
data class SpeciesAbilityCrossRef(val speciesId: Int, val abilityId: Int)

@Entity(
    tableName = "species_genders",
    primaryKeys = ["speciesId", "gender"],
    foreignKeys = [ForeignKey(entity = SpeciesEntity::class, parentColumns = ["id"], childColumns = ["speciesId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("speciesId")],
)
data class SpeciesGenderCrossRef(val speciesId: Int, val gender: Gender)
