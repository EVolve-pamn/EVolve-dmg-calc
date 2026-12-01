package com.pamn.evolve.data

data class MoveEntry(
    val id: Int, val name: String, val type: String, val damageCategory: String,
    val power: Int?, val accuracy: Int?, val pp: Int?, val priority: Int, val effect: String,
    val flags: List<String> = emptyList(),
)

data class AbilityEntry(val id: Int, val name: String, val effect: String)

data class HeldItemEntry(val id: Int, val name: String, val category: String, val effect: String, val attributes: List<String> = emptyList())

data class NatureEntry(val id: Int, val name: String, val increasedStat: String?, val decreasedStat: String?)

enum class CatalogTab(val title: String) {
    POKEMON("Pokémon"), ABILITIES("Abilities"), MOVES("Moves"), ITEMS("Items")
}

data class CatalogProgress(
    val loading: Boolean = false,
    val completed: Int = 0,
    val total: Int = 0,
    val error: String? = null,
)
