package com.pamn.evolve.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** PokeAPI importer and JSON file store. No Room database is used here. */
class PokemonRepository(context: Context) {
    private val root = File(context.filesDir, "pokemon_catalog")
    private val catalog = File(root, "species.json")
    private val boxDir = File(root, "sprites/box")
    private val battleDir = File(root, "sprites/battle")

    suspend fun loadCached(): List<PokemonSpecies> = withContext(Dispatchers.IO) {
        if (!catalog.exists()) return@withContext emptyList()
        decodeCatalog(catalog.readText())
    }

    suspend fun needsGenderDataRefresh(): Boolean = withContext(Dispatchers.IO) {
        if (!catalog.exists()) return@withContext true
        val saved = JSONArray(catalog.readText())
        saved.length() == 0 || !saved.getJSONObject(0).has("generosPosibles")
    }

    suspend fun refresh(
        onPokemonProcessed: (pokemon: PokemonSpecies, completed: Int, total: Int) -> Unit,
    ): List<PokemonSpecies> =
        withContext(Dispatchers.IO) {
            root.mkdirs()
            boxDir.mkdirs()
            battleDir.mkdirs()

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
            val found = ArrayList<PokemonSpecies>(names.size)
            names.forEachIndexed { index, name ->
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
                val safeName = name.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                val sprites = pokemon.getJSONObject("sprites")
                val boxUrl = sprites.optionalString("front_default")
                val battleUrl = sprites.optJSONObject("other")?.optJSONObject("showdown")
                    ?.optionalString("front_default") ?: boxUrl
                val boxPath = boxUrl?.let { downloadSprite(it, File(boxDir, "$id-$safeName.png")) }
                val battlePath = battleUrl?.let { downloadSprite(it, File(battleDir, "$id-$safeName.png")) }
                found += PokemonSpecies(
                    id = id,
                    name = speciesJson.getJSONArray("names").let { localized ->
                        (0 until localized.length()).map { localized.getJSONObject(it) }
                            .firstOrNull { it.getJSONObject("language").getString("name") == "es" }
                            ?.getString("name") ?: speciesJson.getString("name")
                    },
                    types = types,
                    moves = moves,
                    abilities = abilities,
                    possibleGenders = possibleGenders,
                    baseStats = stats,
                    boxSpritePath = boxPath,
                    battleSpritePath = battlePath,
                )
                onPokemonProcessed(found.last(), index + 1, names.size)
            }
            val temporaryCatalog = File(root, "species.json.tmp")
            temporaryCatalog.writeText(encodeCatalog(found).toString())
            if (catalog.exists() && !catalog.delete()) error("Could not replace the previous catalog")
            if (!temporaryCatalog.renameTo(catalog)) error("Could not save the downloaded catalog")
            found
        }

    private fun getJson(url: String): JSONObject {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 30_000
        connection.setRequestProperty("User-Agent", "EVolve-Android/1.0")
        return try {
            val status = connection.responseCode
            if (status !in 200..299) error("PokeAPI returned HTTP $status")
            JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }

    private fun downloadSprite(url: String, destination: File): String? = try {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 30_000
        try {
            if (connection.responseCode in 200..299) {
                connection.inputStream.use { input -> destination.outputStream().use { output -> input.copyTo(output) } }
                "pokemon_catalog/sprites/${destination.parentFile!!.name}/${destination.name}"
            } else null
        } finally {
            connection.disconnect()
        }
    } catch (_: Exception) {
        null // Missing optional artwork does not invalidate otherwise complete species data.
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
                put("spriteCombate", item.battleSpritePath ?: JSONObject.NULL)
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
                battleSpritePath = item.optString("spriteCombate").takeIf { it.isNotBlank() && it != "null" },
            )
        }
    }

    private fun JSONArray.strings() = (0 until length()).map { getString(it) }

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
}
