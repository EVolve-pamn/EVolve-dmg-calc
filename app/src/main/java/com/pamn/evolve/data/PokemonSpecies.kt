package com.pamn.evolve.data

data class PokemonSpecies(
    val id: Int,
    val name: String,
    val types: List<String>,
    val moves: List<String>,
    val abilities: List<String>,
    val possibleGenders: List<String>,
    val baseStats: Map<String, Int>,
    /** Relative paths within the app's files directory. */
    val boxSpritePath: String?,
    val battleFrontSpritePath: String?,
    val battleBackSpritePath: String?,
    /** Runtime-only URIs for Coil; relative paths above are what the catalog persists. */
    val boxSpriteUri: String? = null,
    val battleFrontSpriteUri: String? = null,
    val battleBackSpriteUri: String? = null,
)

