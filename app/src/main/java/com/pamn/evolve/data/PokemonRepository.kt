package com.pamn.evolve.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/** PokeAPI importer and JSON file store. No Room database is used here. */
class PokemonRepository(context: Context) {
    private val contextFilesDir = context.filesDir
    private val root = File(context.filesDir, "pokemon_catalog")
    private val catalog = File(root, "species.json")
    private val showdownIconSheet = File(root, "pokemonicons-sheet.png")
    private val movesFile = File(root, "moves.json")
    private val abilitiesFile = File(root, "abilities.json")
    private val itemsFile = File(root, "held_items.json")
    private val naturesFile = File(root, "natures.json")
    private val requestLimit = Semaphore(6)
    private val speciesLimit = Semaphore(6)

    fun localSpriteUri(relativePath: String?): String? = relativePath
        ?.let { if (it.startsWith("https://") || it.startsWith("http://")) it else Uri.fromFile(File(contextFilesDir, it)).toString() }

    suspend fun ensureShowdownIconSheet(): String? = withContext(Dispatchers.IO) {
        if (showdownIconSheet.isFile && showdownIconSheet.length() > MIN_ICON_SHEET_BYTES) {
            return@withContext showdownIconSheet.absolutePath
        }
        try {
            requestLimit.withPermit {
                root.mkdirs()
                val temporary = File(root, "pokemonicons-sheet.png.tmp")
                val connection = URL(SHOWDOWN_ICON_SHEET_URL).openConnection() as HttpURLConnection
                connection.connectTimeout = 15_000
                connection.readTimeout = 30_000
                connection.setRequestProperty("User-Agent", "EVolve-Android/1.0")
                try {
                    if (connection.responseCode !in 200..299) return@withPermit null
                    connection.inputStream.use { input -> temporary.outputStream().use { output -> input.copyTo(output) } }
                    if (temporary.length() <= MIN_ICON_SHEET_BYTES) {
                        temporary.delete()
                        return@withPermit null
                    }
                    try {
                        Files.move(temporary.toPath(), showdownIconSheet.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
                    } catch (_: AtomicMoveNotSupportedException) {
                        Files.move(temporary.toPath(), showdownIconSheet.toPath(), StandardCopyOption.REPLACE_EXISTING)
                    }
                    showdownIconSheet.absolutePath
                } finally {
                    connection.disconnect()
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun loadCached(): List<PokemonSpecies> = withContext(Dispatchers.IO) {
        if (!catalog.exists()) return@withContext emptyList()
        decodeCatalog(catalog.readText()).takeIf { species ->
            species.all { item ->
                listOfNotNull(item.boxSpritePath, item.battleFrontSpritePath, item.battleBackSpritePath)
                    .all { it.startsWith("http://") || it.startsWith("https://") || File(contextFilesDir, it).isFile }
            }
        }.orEmpty().map(::attachSpriteUris)
    }

    suspend fun needsPokemonCatalogRefresh(): Boolean = withContext(Dispatchers.IO) {
        if (!catalog.exists()) return@withContext true
        val saved = JSONArray(catalog.readText())
        saved.length() == 0 || !saved.getJSONObject(0).has("spriteCombateFrontal") ||
            !saved.getJSONObject(0).has("spriteCombateTrasero") ||
            saved.getJSONObject(0).optString("spriteCajaTipo") != "showdown-icons-sheet-v1"
    }

    suspend fun haveFreshLocalCatalogs(maxAgeMillis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean =
        withContext(Dispatchers.IO) {
            listOf(catalog, movesFile, abilitiesFile, itemsFile, naturesFile).all { file ->
                file.isFile && nowMillis - file.lastModified() in 0 until maxAgeMillis
            }
        }

    suspend fun loadMoves(): List<MoveEntry> = withContext(Dispatchers.IO) {
        if (!movesFile.isFile) return@withContext emptyList()
        try {
            val array = JSONArray(movesFile.readText())
            (0 until array.length()).map { index ->
                val json = array.getJSONObject(index)
                MoveEntry(json.getInt("id"), json.getString("name"), json.getString("type"),
                    json.getString("damageCategory"), json.nullableInt("power"), json.nullableInt("accuracy"),
                    json.nullableInt("pp"), json.getInt("priority"), json.optString("effect", ""), json.optJSONArray("flags").stringsOrEmpty())
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun loadAbilities(): List<AbilityEntry> = readArray(abilitiesFile) { json ->
        AbilityEntry(json.getInt("id"), json.getString("name"), json.getString("effect"))
    }

    suspend fun loadHeldItems(): List<HeldItemEntry> = withContext(Dispatchers.IO) {
        if (!itemsFile.isFile) return@withContext emptyList()
        try {
            val array = JSONArray(itemsFile.readText())
            if ((0 until array.length()).any {
                    val json = array.getJSONObject(it)
                    !json.optBoolean("battleRelevant", false) ||
                        json.optInt("battleDataVersion", 0) != BATTLE_ITEM_DATA_VERSION
                }) {
                return@withContext emptyList()
            }
            (0 until array.length()).map { index ->
                val json = array.getJSONObject(index)
                HeldItemEntry(json.getInt("id"), json.getString("name"), json.getString("category"), json.optString("effect", ""),
                    (json.optJSONArray("attributes") ?: json.optJSONArray("flags")).stringsOrEmpty())
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun loadNatures(): List<NatureEntry> = readArray(naturesFile) { json ->
        NatureEntry(json.getInt("id"), json.getString("name"), json.nullableString("increasedStat"), json.nullableString("decreasedStat"))
    }

    suspend fun refreshMoves(onEntry: (MoveEntry, Int, Int) -> Unit): List<MoveEntry> =
        refreshNamedCatalog("move", movesFile, onEntry, { it.toJson() }) { json ->
            MoveEntry(
                id = json.getInt("id"), name = json.getString("name"),
                type = json.getJSONObject("type").getString("name"),
                damageCategory = json.getJSONObject("damage_class").getString("name"),
                power = json.nullableInt("power"), accuracy = json.nullableInt("accuracy"),
                pp = json.nullableInt("pp"), priority = json.getInt("priority"), effect = json.englishEffect(),
                flags = json.optJSONArray("flags")?.let { flags ->
                    (0 until flags.length()).map { flags.getJSONObject(it).getString("name") }
                }.orEmpty(),
            )
        }

    suspend fun refreshAbilities(onEntry: (AbilityEntry, Int, Int) -> Unit): List<AbilityEntry> =
        refreshNamedCatalog("ability", abilitiesFile, onEntry, { it.toJson() }) { json ->
            AbilityEntry(json.getInt("id"), json.getString("name"), json.englishEffect())
        }

    suspend fun refreshNatures(onEntry: (NatureEntry, Int, Int) -> Unit): List<NatureEntry> =
        refreshNamedCatalog("nature", naturesFile, onEntry, { it.toJson() }) { json ->
            val englishName = json.optJSONArray("names")?.let { names ->
                (0 until names.length()).map { names.getJSONObject(it) }
                    .firstOrNull { it.getJSONObject("language").getString("name") == "en" }
                    ?.getString("name")
            } ?: json.getString("name")
            NatureEntry(
                json.getInt("id"), englishName,
                json.optJSONObject("increased_stat")?.getString("name"),
                json.optJSONObject("decreased_stat")?.getString("name"),
            )
        }

    suspend fun refreshHeldItems(onEntry: (HeldItemEntry, Int, Int) -> Unit): List<HeldItemEntry> =
        withContext(Dispatchers.IO) {
            root.mkdirs()
            // Only request items explicitly marked for battle use or Pokémon holding.
            // Berry items are included through their holdable attribute when applicable.
            val battleAttributes = setOf("holdable", "usable-in-battle", "holdable-active", "holdable-passive")
            val attributeNames = resourceNames("item-attribute").filter { it in battleAttributes }
            val names = coroutineScope {
                attributeNames.chunked(6).flatMap { batch ->
                    batch.map { attributeName -> async {
                        getJson("https://pokeapi.co/api/v2/item-attribute/$attributeName/")
                            .getJSONArray("items").let { resources ->
                                (0 until resources.length()).map { resources.getJSONObject(it).getString("name") }
                            }
                    } }.awaitAll().flatten()
                }
            }.distinct()
            val found = ConcurrentHashMap<Int, HeldItemEntry>()
            coroutineScope {
                names.chunked(6).forEach { batch ->
                    batch.map { name -> async {
                        val json = getJson("https://pokeapi.co/api/v2/item/$name/")
                        val entry = HeldItemEntry(
                            id = json.getInt("id"), name = json.getString("name"),
                            category = json.getJSONObject("category").getString("name"), effect = json.englishEffect(),
                            attributes = json.optJSONArray("attributes").let { attributes ->
                                if (attributes == null) emptyList() else
                                (0 until attributes.length()).map { attributes.getJSONObject(it).getString("name") }
                            },
                        )
                        found[entry.id] = entry
                        onEntry(entry, found.size, names.size)
                    } }.awaitAll()
                }
            }
            val ordered = found.values.sortedBy { it.id }
            writeArray(itemsFile, JSONArray().apply { ordered.forEach { put(it.toJson()) } })
            ordered
        }

    private suspend fun <T> refreshNamedCatalog(
        endpoint: String,
        destination: File,
        onEntry: (T, Int, Int) -> Unit,
        encode: (T) -> JSONObject,
        decode: (JSONObject) -> T,
    ): List<T> = withContext(Dispatchers.IO) {
        root.mkdirs()
        val names = resourceNames(endpoint)
        val found = ConcurrentHashMap<Int, T>()
        coroutineScope {
            names.chunked(6).forEach { batch ->
                batch.map { name -> async {
                    val json = getJson("https://pokeapi.co/api/v2/$endpoint/$name/")
                    val entry = decode(json)
                    found[json.getInt("id")] = entry
                    onEntry(entry, found.size, names.size)
                } }.awaitAll()
            }
        }
        val ordered = found.entries.sortedBy { it.key }.map { it.value }
        writeArray(destination, JSONArray().apply { ordered.forEach { put(encode(it)) } })
        ordered
    }

    private suspend fun resourceNames(endpoint: String, resultKey: String = "results"): List<String> {
        val names = mutableListOf<String>()
        var pageUrl: String? = "https://pokeapi.co/api/v2/$endpoint/?limit=1000&offset=0"
        while (pageUrl != null) {
            val page = getJson(pageUrl)
            val results = page.getJSONArray(resultKey)
            for (index in 0 until results.length()) names += results.getJSONObject(index).getString("name")
            pageUrl = page.opt("next")?.takeUnless { it == JSONObject.NULL }
                ?.toString()?.takeIf { it.isNotBlank() && it != "null" }
        }
        return names
    }

    private suspend fun <T> readArray(file: File, parse: (JSONObject) -> T): List<T> = withContext(Dispatchers.IO) {
        if (!file.isFile) return@withContext emptyList()
        try {
            val data = JSONArray(file.readText())
            (0 until data.length()).map { parse(data.getJSONObject(it)) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeArray(file: File, data: JSONArray) {
        val temporary = File(file.parentFile, "${file.name}.tmp")
        temporary.writeText(data.toString())
        try {
            Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }

    private fun MoveEntry.toJson() = JSONObject().apply {
        put("id", id); put("name", name); put("type", type); put("damageCategory", damageCategory)
        put("power", power ?: JSONObject.NULL); put("accuracy", accuracy ?: JSONObject.NULL)
        put("pp", pp ?: JSONObject.NULL); put("priority", priority); put("effect", effect); put("flags", JSONArray(flags))
    }

    private fun AbilityEntry.toJson() = JSONObject().apply {
        put("id", id); put("name", name); put("effect", effect)
    }

    private fun HeldItemEntry.toJson() = JSONObject().apply {
        put("id", id); put("name", name); put("category", category); put("effect", effect)
        put("battleRelevant", true); put("battleDataVersion", BATTLE_ITEM_DATA_VERSION); put("attributes", JSONArray(attributes))
    }

    private fun NatureEntry.toJson() = JSONObject().apply {
        put("id", id); put("name", name)
        put("increasedStat", increasedStat ?: JSONObject.NULL)
        put("decreasedStat", decreasedStat ?: JSONObject.NULL)
    }

    private fun JSONObject.nullableInt(key: String): Int? = opt(key)
        ?.takeUnless { it == JSONObject.NULL }
        ?.let { (it as? Number)?.toInt() }

    private fun JSONObject.nullableString(key: String): String? = opt(key)
        ?.takeUnless { it == JSONObject.NULL }
        ?.toString()

    private fun JSONObject.englishEffect(): String {
        val entries = optJSONArray("effect_entries") ?: return ""
        for (index in 0 until entries.length()) {
            val entry = entries.getJSONObject(index)
            if (entry.getJSONObject("language").getString("name") == "en") {
                return entry.optString("effect", "").replace('\u000c', '\n').replace("\\f", "\n")
            }
        }
        return ""
    }

    suspend fun refresh(
        onPokemonProcessed: suspend (pokemon: PokemonSpecies, completed: Int, total: Int) -> Unit,
    ): List<PokemonSpecies> =
        withContext(Dispatchers.IO) {
            root.mkdirs()

            val names = mutableListOf<String>()
            var nextPage: String? = "https://pokeapi.co/api/v2/pokemon-species/?limit=1000&offset=0"
            while (nextPage != null) {
                val page = getJson(nextPage)
                val results = page.getJSONArray("results")
                for (index in 0 until results.length()) names += results.getJSONObject(index).getString("name")
                // Android's JSONObject.optString() can stringify JSONObject.NULL as "null".
                // Keep the JSON null as Kotlin null so it ends pagination instead of becoming
                // URL("null") and failing with "no protocol: null".
                nextPage = page.opt("next")
                    ?.takeUnless { it == JSONObject.NULL }
                    ?.toString()
                    ?.takeIf { it.isNotBlank() && it != "null" }
            }
            val found = coroutineScope {
                val channel = Channel<PokemonSpecies>(capacity = 6)
                val completed = AtomicInteger()
                val workers = names.map { name -> async {
                    val pokemonSpecies = speciesLimit.withPermit {
                val speciesJson = getJson("https://pokeapi.co/api/v2/pokemon-species/$name/")
                val id = speciesJson.getInt("id")
                val genderRate = speciesJson.getInt("gender_rate")
                val possibleGenders = when (genderRate) {
                    -1 -> listOf("Genderless")
                    0 -> listOf("Male")
                    8 -> listOf("Female")
                    else -> listOf("Male", "Female")
                }
                val defaultVariety = speciesJson.getJSONArray("varieties").let { varieties ->
                    (0 until varieties.length()).map { varieties.getJSONObject(it) }
                        .firstOrNull { it.getBoolean("is_default") }
                        ?.getJSONObject("pokemon")?.getString("url")
                        ?: "https://pokeapi.co/api/v2/pokemon/$id/"
                }
                val pokemon = getJson(defaultVariety)
                val types = pokemon.getJSONArray("types").let { array ->
                    (0 until array.length()).map { array.getJSONObject(it).getJSONObject("type").getString("name") }
                }
                val abilities = pokemon.getJSONArray("abilities").let { array ->
                    (0 until array.length()).map { array.getJSONObject(it).getJSONObject("ability").getString("name") }
                }
                val stats = linkedMapOf<String, Int>().apply {
                    val array = pokemon.getJSONArray("stats")
                    for (i in 0 until array.length()) {
                        val stat = array.getJSONObject(i)
                        put(stat.getJSONObject("stat").getString("name"), stat.getInt("base_stat"))
                    }
                }
                val moves = pokemon.getJSONArray("moves").let { array ->
                    (0 until array.length()).map { array.getJSONObject(it).getJSONObject("move").getString("name") }
                }
                val blackWhite = pokemon.getJSONObject("sprites").optJSONObject("versions")
                    ?.optJSONObject("generation-v")?.optJSONObject("black-white")
                val animatedBlackWhite = blackWhite?.optJSONObject("animated")
                val battleFrontUrl = animatedBlackWhite?.optionalString("front_default")
                    ?: blackWhite?.optionalString("front_default")
                val battleBackUrl = animatedBlackWhite?.optionalString("back_default")
                    ?: blackWhite?.optionalString("back_default")
                attachSpriteUris(PokemonSpecies(
                    id = id,
                    name = speciesJson.getJSONArray("names").let { localized ->
                        (0 until localized.length()).map { localized.getJSONObject(it) }
                            .firstOrNull { it.getJSONObject("language").getString("name") == "en" }
                            ?.getString("name") ?: speciesJson.getString("name")
                    },
                    types = types,
                    moves = moves,
                    abilities = abilities,
                    possibleGenders = possibleGenders,
                    baseStats = stats,
                    boxSpritePath = null,
                    battleFrontSpritePath = battleFrontUrl,
                    battleBackSpritePath = battleBackUrl,
                ))
                    }
                    channel.send(pokemonSpecies)
                } }
                val collected = ArrayList<PokemonSpecies>(names.size)
                repeat(names.size) {
                    val species = channel.receive()
                    collected += species
                    onPokemonProcessed(species, completed.incrementAndGet(), names.size)
                }
                workers.awaitAll()
                channel.close()
                collected
            }
            writeArray(catalog, encodeCatalog(found))
            found.sortedBy { it.id }
        }

    private suspend fun getJson(url: String): JSONObject = requestLimit.withPermit {
        withContext(Dispatchers.IO) {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            connection.setRequestProperty("User-Agent", "EVolve-Android/1.0")
            try {
                val status = connection.responseCode
                if (status !in 200..299) error("PokeAPI returned HTTP $status for $url")
                JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            } finally {
                connection.disconnect()
            }
        }
    }

    private fun encodeCatalog(items: List<PokemonSpecies>) = JSONArray().apply {
        items.forEach { item ->
            put(JSONObject().apply {
                put("id", item.id)
                put("nombre", item.name)
                put("tipos", JSONArray(item.types))
                put("movimientos", JSONArray(item.moves))
                put("habilidades", JSONArray(item.abilities))
                put("generosPosibles", JSONArray(item.possibleGenders))
                put("estadisticasBase", JSONObject(item.baseStats))
                put("spriteCaja", item.boxSpritePath ?: JSONObject.NULL)
                put("spriteCajaTipo", "showdown-icons-sheet-v1")
                put("spriteCombateFrontal", item.battleFrontSpritePath ?: JSONObject.NULL)
                put("spriteCombateTrasero", item.battleBackSpritePath ?: JSONObject.NULL)
            })
        }
    }

    private fun decodeCatalog(json: String): List<PokemonSpecies> {
        val array = JSONArray(json)
        return (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            val stats = item.getJSONObject("estadisticasBase")
            PokemonSpecies(
                id = item.getInt("id"), name = item.getString("nombre"),
                types = item.getJSONArray("tipos").strings(),
                moves = item.getJSONArray("movimientos").strings(),
                abilities = item.getJSONArray("habilidades").strings(),
                possibleGenders = item.optJSONArray("generosPosibles")?.strings()
                    ?.map(::genderLabelInEnglish).orEmpty(),
                baseStats = stats.keys().asSequence().associateWith { stats.getInt(it) },
                boxSpritePath = item.optString("spriteCaja").takeIf { it.isNotBlank() && it != "null" },
                battleFrontSpritePath = item.optString("spriteCombateFrontal").takeIf { it.isNotBlank() && it != "null" },
                battleBackSpritePath = item.optString("spriteCombateTrasero").takeIf { it.isNotBlank() && it != "null" },
            )
        }
    }

    private fun attachSpriteUris(species: PokemonSpecies) = species.copy(
        boxSpriteUri = localSpriteUri(species.boxSpritePath),
        battleFrontSpriteUri = localSpriteUri(species.battleFrontSpritePath),
        battleBackSpriteUri = localSpriteUri(species.battleBackSpritePath),
    )

    private fun JSONArray.strings() = (0 until length()).map { getString(it) }
    private fun JSONArray?.stringsOrEmpty() = this?.strings().orEmpty()

    private fun JSONObject.optionalString(key: String): String? = opt(key)
        ?.takeUnless { it == JSONObject.NULL }
        ?.toString()
        ?.takeIf { it.isNotBlank() && it != "null" }

    private fun genderLabelInEnglish(label: String): String = when (label.lowercase()) {
        "macho", "male" -> "Male"
        "hembra", "female" -> "Female"
        "sin género", "genderless" -> "Genderless"
        else -> label
    }

    private companion object {
        const val BATTLE_ITEM_DATA_VERSION = 2
        const val SHOWDOWN_ICON_SHEET_URL = "https://play.pokemonshowdown.com/sprites/pokemonicons-sheet.png?v23"
        const val MIN_ICON_SHEET_BYTES = 50_000L
    }
}
