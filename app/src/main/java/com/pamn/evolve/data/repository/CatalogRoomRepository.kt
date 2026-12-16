package com.pamn.evolve.data.repository

import com.pamn.evolve.data.AbilityEntry
import com.pamn.evolve.data.HeldItemEntry
import com.pamn.evolve.data.MoveEntry
import com.pamn.evolve.data.NatureEntry
import com.pamn.evolve.data.PokemonRepository
import com.pamn.evolve.data.PokemonSpecies
import com.pamn.evolve.data.local.catalog.dao.CatalogDao
import com.pamn.evolve.data.local.catalog.dao.SpeciesWithRelations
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
import com.pamn.evolve.data.model.Category
import com.pamn.evolve.data.model.Gender
import com.pamn.evolve.data.model.Stats
import com.pamn.evolve.data.model.Type
import com.pamn.evolve.data.model.toStatKey
import com.pamn.evolve.data.model.toStatName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class CatalogRoomRepository(
    private val catalogDao: CatalogDao,
    private val apiRepository: PokemonRepository,
) {
    fun observeSpecies(): Flow<List<PokemonSpecies>> = catalogDao.observeSpeciesWithRelations()
        .map { entries -> entries.map { it.toModel() } }.flowOn(Dispatchers.IO)
    fun observeMoves(): Flow<List<MoveEntry>> = catalogDao.observeMoves()
        .map { entries -> entries.map { it.toModel() } }.flowOn(Dispatchers.IO)
    fun observeAbilities(): Flow<List<AbilityEntry>> = catalogDao.observeAbilities()
        .map { entries -> entries.map { AbilityEntry(it.id, it.name, it.effect) } }.flowOn(Dispatchers.IO)
    fun observeItems(): Flow<List<HeldItemEntry>> = catalogDao.observeItems()
        .map { entries -> entries.map { HeldItemEntry(it.id, it.name, it.category, it.effect, it.attributes) } }.flowOn(Dispatchers.IO)
    fun observeNatures(): Flow<List<NatureEntry>> = catalogDao.observeNatures().map { entries ->
        entries.map { NatureEntry(it.id, it.name, it.increasedStat?.toStatName(), it.decreasedStat?.toStatName()) }
    }.flowOn(Dispatchers.IO)

    suspend fun isCatalogComplete(): Boolean = withContext(Dispatchers.IO) {
        catalogDao.speciesCount() > 0 && catalogDao.moveCount() > 0 &&
            catalogDao.abilityCount() > 0 && catalogDao.itemCount() > 0 && catalogDao.natureCount() > 0
    }

    suspend fun currentCatalogCount(): Int = withContext(Dispatchers.IO) {
        catalogDao.speciesCount() + catalogDao.moveCount() +
            catalogDao.abilityCount() + catalogDao.itemCount() + catalogDao.natureCount()
    }

    suspend fun synchronizeIfNeeded(onProgress: (completed: Int, total: Int) -> Unit = { _, _ -> }) = withContext(Dispatchers.IO) {
        apiRepository.ensureShowdownIconSheet()
        val now = System.currentTimeMillis()
        val sync = catalogDao.syncInfo()
        val complete = catalogDao.speciesCount() > 0 && catalogDao.moveCount() > 0 &&
            catalogDao.abilityCount() > 0 && catalogDao.itemCount() > 0 && catalogDao.natureCount() > 0
        val expired = sync == null || sync.dataVersion != DATA_VERSION || now - sync.syncedAtMillis >= TTL_MILLIS
        val refreshSpecies = apiRepository.needsPokemonCatalogRefresh()
        if (complete && !expired && !refreshSpecies) return@withContext

        // A missing database is seeded from the downloaded JSON files first. API calls are only
        // needed for missing local catalogs or when an existing Room catalog has expired.
        val localFilesFresh = apiRepository.haveFreshLocalCatalogs(TTL_MILLIS, now)
        val forceApiRefresh = (expired && (complete || sync != null)) ||
            (sync == null && !complete && !localFilesFresh)
        val cachedSpecies = if (forceApiRefresh) emptyList() else apiRepository.loadCached()
        val cachedMoves = if (forceApiRefresh) emptyList() else apiRepository.loadMoves()
        val cachedAbilities = if (forceApiRefresh) emptyList() else apiRepository.loadAbilities()
        val cachedItems = if (forceApiRefresh) emptyList() else apiRepository.loadHeldItems()
        val cachedNatures = if (forceApiRefresh) emptyList() else apiRepository.loadNatures()
        val shouldRefreshSpecies = forceApiRefresh || cachedSpecies.isEmpty() || refreshSpecies
        val progressByCatalog = mutableMapOf<String, Pair<Int, Int>>()
        fun reportProgress(catalog: String, completed: Int, total: Int) {
            val aggregate = synchronized(progressByCatalog) {
                val previous = progressByCatalog[catalog]
                progressByCatalog[catalog] = maxOf(previous?.first ?: 0, completed) to total
                progressByCatalog.values.fold(0 to 0) { sum, value ->
                    (sum.first + value.first) to (sum.second + value.second)
                }
            }
            onProgress(aggregate.first, aggregate.second)
        }
        val loaded = coroutineScope {
            val movesTask = async { if (forceApiRefresh || cachedMoves.isEmpty()) apiRepository.refreshMoves { _, done, total -> reportProgress("moves", done, total) } else cachedMoves }
            val abilitiesTask = async { if (forceApiRefresh || cachedAbilities.isEmpty()) apiRepository.refreshAbilities { _, done, total -> reportProgress("abilities", done, total) } else cachedAbilities }
            val itemsTask = async { if (forceApiRefresh || cachedItems.isEmpty()) apiRepository.refreshHeldItems { _, done, total -> reportProgress("items", done, total) } else cachedItems }
            val naturesTask = async { if (forceApiRefresh || cachedNatures.isEmpty()) apiRepository.refreshNatures { _, done, total -> reportProgress("natures", done, total) } else cachedNatures }
            val speciesTask = async {
                if (!shouldRefreshSpecies) return@async cachedSpecies
                val batch = mutableListOf<PokemonSpecies>()
                var supportCatalog: Triple<List<MoveEntry>, List<AbilityEntry>, List<NatureEntry>>? = null
                apiRepository.refresh { pokemon, done, total ->
                    batch += pokemon
                    reportProgress("species", done, total)
                    if (batch.size >= SPECIES_BATCH_SIZE || done == total) {
                        val support = supportCatalog ?: Triple(movesTask.await(), abilitiesTask.await(), naturesTask.await())
                            .also { loadedSupport ->
                                catalogDao.upsertMoves(loadedSupport.first.map { it.toEntity() })
                                catalogDao.upsertAbilities(loadedSupport.second.map { AbilityEntity(it.id, it.name, it.effect) })
                                catalogDao.upsertNatures(loadedSupport.third.map {
                                    NatureEntity(it.id, it.name, it.increasedStat?.toStatKey(), it.decreasedStat?.toStatKey())
                                })
                                supportCatalog = loadedSupport
                            }
                        persistSpeciesBatch(batch, support.first, support.second, support.third)
                        batch.clear()
                    }
                }
            }
            ApiCatalogData(speciesTask.await(), movesTask.await(), abilitiesTask.await(), itemsTask.await(), naturesTask.await())
        }
        require(loaded.species.isNotEmpty() && loaded.moves.isNotEmpty() && loaded.abilities.isNotEmpty() &&
            loaded.items.isNotEmpty() && loaded.natures.isNotEmpty()) { "One or more local catalogs are empty" }
        persistCatalog(loaded.species, loaded.moves, loaded.abilities, loaded.items, loaded.natures, System.currentTimeMillis())
    }

    private suspend fun persistCatalog(
        species: List<PokemonSpecies>, moves: List<MoveEntry>, abilities: List<AbilityEntry>,
        items: List<HeldItemEntry>, natures: List<NatureEntry>, syncedAt: Long,
    ) {
        val moveIds = moves.associate { it.name to it.id }
        val abilityIds = abilities.associate { it.name to it.id }
        val speciesEntities = species.map { it.toEntity() }
        val speciesTypes = species.flatMap { item -> item.types.map { SpeciesTypeCrossRef(item.id, Type.fromApi(it)) } }
        val speciesMoves = species.flatMap { item -> item.moves.mapNotNull { name -> moveIds[name]?.let { SpeciesMoveCrossRef(item.id, it) } } }
        val speciesAbilities = species.flatMap { item -> item.abilities.mapNotNull { name -> abilityIds[name]?.let { SpeciesAbilityCrossRef(item.id, it) } } }
        val genders = species.flatMap { item -> item.possibleGenders.map { SpeciesGenderCrossRef(item.id, it.asGender()) } }
        catalogDao.replaceCatalog(
            species = speciesEntities,
            moves = moves.map { it.toEntity() },
            abilities = abilities.map { AbilityEntity(it.id, it.name, it.effect) },
            items = items.map { ItemEntity(it.id, it.name, it.category, it.attributes, it.effect) },
            natures = natures.map { NatureEntity(it.id, it.name, it.increasedStat?.toStatKey(), it.decreasedStat?.toStatKey()) },
            types = speciesTypes,
            speciesMoves = speciesMoves,
            speciesAbilities = speciesAbilities,
            genders = genders,
            sync = CatalogSyncEntity(syncedAtMillis = syncedAt, dataVersion = DATA_VERSION),
        )
    }

    private suspend fun persistSpeciesBatch(
        species: List<PokemonSpecies>,
        moves: List<MoveEntry>,
        abilities: List<AbilityEntry>,
        natures: List<NatureEntry>,
    ) {
        catalogDao.upsertSpecies(species.map { it.toEntity() })

        val moveIds = moves.associate { it.name to it.id }
        val abilityIds = abilities.associate { it.name to it.id }
        val types = species.flatMap { entry -> entry.types.map { SpeciesTypeCrossRef(entry.id, Type.fromApi(it)) } }
        val speciesMoves = species.flatMap { entry -> entry.moves.mapNotNull { name -> moveIds[name]?.let { SpeciesMoveCrossRef(entry.id, it) } } }
        val speciesAbilities = species.flatMap { entry -> entry.abilities.mapNotNull { name -> abilityIds[name]?.let { SpeciesAbilityCrossRef(entry.id, it) } } }
        val genders = species.flatMap { entry -> entry.possibleGenders.map { SpeciesGenderCrossRef(entry.id, it.asGender()) } }
        if (types.isNotEmpty()) catalogDao.insertSpeciesTypes(types)
        if (speciesMoves.isNotEmpty()) catalogDao.insertSpeciesMoves(speciesMoves)
        if (speciesAbilities.isNotEmpty()) catalogDao.insertSpeciesAbilities(speciesAbilities)
        if (genders.isNotEmpty()) catalogDao.insertSpeciesGenders(genders)
    }

    private fun PokemonSpecies.toEntity() = SpeciesEntity(
        id = id, name = name,
        baseStats = Stats(
            hp = baseStats["hp"] ?: 0, atk = baseStats["attack"] ?: 0,
            def = baseStats["defense"] ?: 0, spa = baseStats["special-attack"] ?: 0,
            spd = baseStats["special-defense"] ?: 0, spe = baseStats["speed"] ?: 0,
        ),
        boxSpritePath = boxSpritePath,
        battleFrontSpritePath = battleFrontSpritePath,
        battleBackSpritePath = battleBackSpritePath,
    )

    private fun MoveEntry.toEntity() = MoveEntity(
        id = id, name = name, type = Type.fromApi(type),
        category = Category.entries.first { it.name.equals(damageCategory, ignoreCase = true) },
        basePower = power, accuracy = accuracy, pp = pp, priority = priority, flags = flags, effect = effect,
    )

    private fun MoveEntity.toModel() = MoveEntry(
        id, name, type.name.lowercase(), category.name.lowercase(), basePower, accuracy, pp, priority, effect, flags,
    )

    private fun SpeciesWithRelations.toModel(): PokemonSpecies {
        val stats = species.baseStats
        return PokemonSpecies(
            id = species.id,
            name = species.name,
            types = types.map { it.type.name.lowercase() },
            moves = learnset.map { it.name },
            abilities = abilities.map { it.name },
            possibleGenders = genders.map { when (it.gender) {
                Gender.Male -> "Male"
                Gender.Female -> "Female"
                Gender.NoGender -> "Genderless"
            } },
            baseStats = mapOf(
                "hp" to stats.hp, "attack" to stats.atk, "defense" to stats.def,
                "special-attack" to stats.spa, "special-defense" to stats.spd, "speed" to stats.spe,
            ),
            boxSpritePath = species.boxSpritePath,
            battleFrontSpritePath = species.battleFrontSpritePath,
            battleBackSpritePath = species.battleBackSpritePath,
            boxSpriteUri = apiRepository.localSpriteUri(species.boxSpritePath),
            battleFrontSpriteUri = apiRepository.localSpriteUri(species.battleFrontSpritePath),
            battleBackSpriteUri = apiRepository.localSpriteUri(species.battleBackSpritePath),
        )
    }

    private fun String.asGender(): Gender = when (lowercase()) {
        "male", "macho" -> Gender.Male
        "female", "hembra" -> Gender.Female
        else -> Gender.NoGender
    }

    companion object {
        const val DATA_VERSION = 2
        private const val SPECIES_BATCH_SIZE = 40
        private const val TTL_MILLIS = 30L * 24L * 60L * 60L * 1000L
    }
}

private data class ApiCatalogData(
    val species: List<PokemonSpecies>, val moves: List<MoveEntry>, val abilities: List<AbilityEntry>,
    val items: List<HeldItemEntry>, val natures: List<NatureEntry>,
)
