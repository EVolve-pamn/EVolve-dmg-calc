package com.pamn.evolve.ui.caja

import androidx.compose.ui.graphics.Color

data class PokemonTipo(
    val nombre: String,
    val color: Color
)

data class MovimientoUi(
    val nombre: String,
    val colorTipo: Color
)

data class PokemonCajaUiItem(
    val id: Int,
    val numeroPokedex: String, // formateado como #0445
    val nombre: String,
    val nivel: Int,
    val genero: String,
    val tipos: List<PokemonTipo>,
    val habilidad: String,
    val naturaleza: String,
    val notaStat: String,
    val spriteUrl: String,
    val item: String? = null,
    val apodo: String = nombre,
    val movimientos: List<MovimientoUi> = emptyList()
)

enum class FiltroBusqueda {
    NOMBRE, TIPO, HABILIDAD, MOVIMIENTO
}

data class CajaUiState(
    val pokemonList: List<PokemonCajaUiItem> = emptyList(),
    val pokedexNacional: List<PokemonCajaUiItem> = emptyList(),
    val pokemonSeleccionado: PokemonCajaUiItem? = null,
    val contador: Int = 0,
    val textoBusqueda: String = "",
    val filtroSeleccionado: FiltroBusqueda = FiltroBusqueda.NOMBRE,
    val isAnadirModalOpen: Boolean = false
)
