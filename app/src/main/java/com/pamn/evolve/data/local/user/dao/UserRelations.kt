package com.pamn.evolve.data.local.user.dao

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.pamn.evolve.data.local.catalog.entity.AbilityEntity
import com.pamn.evolve.data.local.catalog.entity.ItemEntity
import com.pamn.evolve.data.local.catalog.entity.MoveEntity
import com.pamn.evolve.data.local.catalog.entity.NatureEntity
import com.pamn.evolve.data.local.catalog.entity.SpeciesEntity
import com.pamn.evolve.data.local.user.entity.PokeBoxEntity
import com.pamn.evolve.data.local.user.entity.PokeBoxPokemonCrossRef
import com.pamn.evolve.data.local.user.entity.PokemonEntity
import com.pamn.evolve.data.local.user.entity.PokemonMoveCrossRef
import com.pamn.evolve.data.local.user.entity.TeamEntity
import com.pamn.evolve.data.local.user.entity.TeamPokemonCrossRef

data class PokemonWithRelations(
    @Embedded val pokemon: PokemonEntity,
    @Relation(parentColumn = "speciesId", entityColumn = "id") val species: SpeciesEntity,
    @Relation(parentColumn = "abilityId", entityColumn = "id") val ability: AbilityEntity,
    @Relation(parentColumn = "itemId", entityColumn = "id") val item: ItemEntity?,
    @Relation(parentColumn = "natureId", entityColumn = "id") val nature: NatureEntity,
    @Relation(
        entity = MoveEntity::class,
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(value = PokemonMoveCrossRef::class, parentColumn = "pokemonId", entityColumn = "moveId"),
    ) val moves: List<MoveEntity>,
)

data class TeamWithPokemon(
    @Embedded val team: TeamEntity,
    @Relation(
        entity = PokemonEntity::class,
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(value = TeamPokemonCrossRef::class, parentColumn = "teamId", entityColumn = "pokemonId"),
    ) val pokemon: List<PokemonEntity>,
)

data class PokeBoxWithPokemon(
    @Embedded val box: PokeBoxEntity,
    @Relation(
        entity = PokemonEntity::class,
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(value = PokeBoxPokemonCrossRef::class, parentColumn = "boxId", entityColumn = "pokemonId"),
    ) val pokemon: List<PokemonEntity>,
)
