package com.pamn.evolve.data.model

enum class Type {
    Bug, Dark, Dragon, Electric, Fairy, Fighting, Fire, Flying, Ghost, Grass,
    Ground, Ice, Normal, Poison, Psychic, Rock, Steel, Water, Shadow, Stellar, Unknown;

    companion object {
        fun fromApi(value: String): Type = entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
            ?: throw IllegalArgumentException("Unsupported type received from PokéAPI: $value")
    }
}

enum class Category { Physical, Special, Status }
enum class Gender { Male, Female, NoGender }
enum class StatKey { Hp, Atk, Def, Spa, Spd, Spe }

data class Stats(
    val hp: Int = 0,
    val atk: Int = 0,
    val def: Int = 0,
    val spa: Int = 0,
    val spd: Int = 0,
    val spe: Int = 0,
)

fun String.toStatKey(): StatKey? = when (this) {
    "hp" -> StatKey.Hp
    "attack" -> StatKey.Atk
    "defense" -> StatKey.Def
    "special-attack" -> StatKey.Spa
    "special-defense" -> StatKey.Spd
    "speed" -> StatKey.Spe
    else -> null
}

fun StatKey.toStatName(): String = when (this) {
    StatKey.Hp -> "hp"
    StatKey.Atk -> "attack"
    StatKey.Def -> "defense"
    StatKey.Spa -> "special-attack"
    StatKey.Spd -> "special-defense"
    StatKey.Spe -> "speed"
}
