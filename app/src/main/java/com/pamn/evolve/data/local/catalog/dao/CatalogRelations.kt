package com.pamn.evolve.data.local.catalog.dao

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.pamn.evolve.data.local.catalog.entity.AbilityEntity
import com.pamn.evolve.data.local.catalog.entity.MoveEntity
import com.pamn.evolve.data.local.catalog.entity.SpeciesAbilityCrossRef
import com.pamn.evolve.data.local.catalog.entity.SpeciesEntity
import com.pamn.evolve.data.local.catalog.entity.SpeciesGenderCrossRef
import com.pamn.evolve.data.local.catalog.entity.SpeciesMoveCrossRef
import com.pamn.evolve.data.local.catalog.entity.SpeciesTypeCrossRef
import com.pamn.evolve.data.model.Gender
import com.pamn.evolve.data.model.Type

data class SpeciesWithRelations(
    @Embedded val species: SpeciesEntity,
    @Relation(entity = SpeciesTypeCrossRef::class, parentColumn = "id", entityColumn = "speciesId")
    val types: List<SpeciesTypeCrossRef>,
    @Relation(entity = MoveEntity::class, parentColumn = "id", entityColumn = "id", associateBy = Junction(
        value = SpeciesMoveCrossRef::class, parentColumn = "speciesId", entityColumn = "moveId",
    )) val learnset: List<MoveEntity>,
    @Relation(entity = AbilityEntity::class, parentColumn = "id", entityColumn = "id", associateBy = Junction(
        value = SpeciesAbilityCrossRef::class, parentColumn = "speciesId", entityColumn = "abilityId",
    )) val abilities: List<AbilityEntity>,
    @Relation(entity = SpeciesGenderCrossRef::class, parentColumn = "id", entityColumn = "speciesId")
    val genders: List<SpeciesGenderCrossRef>,
)

val SpeciesWithRelations.typeValues: List<Type> get() = types.map { it.type }
val SpeciesWithRelations.genderValues: List<Gender> get() = genders.map { it.gender }
