package com.pamn.evolve.ui.caja

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CajaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CajaUiState())
    val uiState: StateFlow<CajaUiState> = _uiState.asStateFlow()

    init {
        val mockPokemonList = listOf(
            PokemonCajaUiItem(
                id = 445,
                numeroPokedex = "#0445",
                nombre = "Garchomp",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(
                    PokemonTipo("Dragón", Color(0xFF6F35FC)),
                    PokemonTipo("Tierra", Color(0xFFE2BF65))
                ),
                habilidad = "Piel tosca",
                naturaleza = "Alegre",
                notaStat = "252 Atq / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/445.png",
                item = "Vidasfera"
            ),
            PokemonCajaUiItem(
                id = 6,
                numeroPokedex = "#0006",
                nombre = "Charizard",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(
                    PokemonTipo("Fuego", Color(0xFFEE8130)),
                    PokemonTipo("Volador", Color(0xFFA98FF3))
                ),
                habilidad = "Mar llamas",
                naturaleza = "Miedosa",
                notaStat = "252 Atq. Esp / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/6.png",
                item = "Gafas Elegidas"
            ),
            PokemonCajaUiItem(
                id = 25,
                numeroPokedex = "#0025",
                nombre = "Pikachu",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(
                    PokemonTipo("Eléctrico", Color(0xFFF7D02C))
                ),
                habilidad = "Electricidad estática",
                naturaleza = "Miedosa",
                notaStat = "5V Perfectos (Sin Atq)",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/25.png",
                item = "Banda Focus"
            ),
            PokemonCajaUiItem(
                id = 448,
                numeroPokedex = "#0448",
                nombre = "Lucario",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(
                    PokemonTipo("Lucha", Color(0xFFC22E28)),
                    PokemonTipo("Acero", Color(0xFFB7B7CE))
                ),
                habilidad = "Foco interno",
                naturaleza = "Pícara",
                notaStat = "252 Atq / 252 Atq. Esp / 4 Vel",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/448.png",
                item = "Vidasfera"
            ),
            PokemonCajaUiItem(
                id = 248,
                numeroPokedex = "#0248",
                nombre = "Tyranitar",
                nivel = 50,
                genero = "Hembra",
                tipos = listOf(
                    PokemonTipo("Roca", Color(0xFFB6A136)),
                    PokemonTipo("Siniestro", Color(0xFF705746))
                ),
                habilidad = "Chorro arena",
                naturaleza = "Cauta",
                notaStat = "252 PS / 252 Def. Esp / 4 Atq",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/248.png",
                item = "Restos"
            ),
            PokemonCajaUiItem(
                id = 282,
                numeroPokedex = "#0282",
                nombre = "Gardevoir",
                nivel = 50,
                genero = "Hembra",
                tipos = listOf(
                    PokemonTipo("Psíquico", Color(0xFFF95587)),
                    PokemonTipo("Hada", Color(0xFFD685AD))
                ),
                habilidad = "Rastro",
                naturaleza = "Modesta",
                notaStat = "252 Atq. Esp / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/282.png",
                item = "Pañuelo Elegido"
            ),
            PokemonCajaUiItem(
                id = 658,
                numeroPokedex = "#0658",
                nombre = "Greninja",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(
                    PokemonTipo("Agua", Color(0xFF6390F0)),
                    PokemonTipo("Siniestro", Color(0xFF705746))
                ),
                habilidad = "Mutatipo",
                naturaleza = "Miedosa",
                notaStat = "252 Atq. Esp / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/658.png",
                item = "Vidasfera"
            ),
            PokemonCajaUiItem(
                id = 778,
                numeroPokedex = "#0778",
                nombre = "Mimikyu",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(
                    PokemonTipo("Fantasma", Color(0xFF735797)),
                    PokemonTipo("Hada", Color(0xFFD685AD))
                ),
                habilidad = "Disfraz",
                naturaleza = "Firme",
                notaStat = "252 Atq / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/778.png",
                item = "Banda Focus"
            ),
            PokemonCajaUiItem(
                id = 887,
                numeroPokedex = "#0887",
                nombre = "Dragapult",
                nivel = 50,
                genero = "Hembra",
                tipos = listOf(
                    PokemonTipo("Dragón", Color(0xFF6F35FC)),
                    PokemonTipo("Fantasma", Color(0xFF735797))
                ),
                habilidad = "Infiltrador",
                naturaleza = "Miedosa",
                notaStat = "252 Atq. Esp / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/887.png",
                item = "Pañuelo Elegido"
            ),
            PokemonCajaUiItem(
                id = 143,
                numeroPokedex = "#0143",
                nombre = "Snorlax",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(
                    PokemonTipo("Normal", Color(0xFFA8A878))
                ),
                habilidad = "Sebo",
                naturaleza = "Agitada",
                notaStat = "252 PS / 252 Def / 4 Def. Esp",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/143.png",
                item = "Restos"
            ),
            PokemonCajaUiItem(
                id = 212,
                numeroPokedex = "#0212",
                nombre = "Scizor",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(
                    PokemonTipo("Bicho", Color(0xFFA6B91A)),
                    PokemonTipo("Acero", Color(0xFFB7B7CE))
                ),
                habilidad = "Experto",
                naturaleza = "Firme",
                notaStat = "252 PS / 252 Atq / 4 Vel",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/212.png",
                item = "Banda Focus"
            ),
            PokemonCajaUiItem(
                id = 350,
                numeroPokedex = "#0350",
                nombre = "Milotic",
                nivel = 50,
                genero = "Hembra",
                tipos = listOf(
                    PokemonTipo("Agua", Color(0xFF6390F0))
                ),
                habilidad = "Escama especial",
                naturaleza = "Osada",
                notaStat = "252 PS / 252 Def / 4 Atq. Esp",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/350.png",
                item = "Restos"
            ),
            PokemonCajaUiItem(
                id = 376,
                numeroPokedex = "#0376",
                nombre = "Metagross",
                nivel = 50,
                genero = "Sin género",
                tipos = listOf(
                    PokemonTipo("Acero", Color(0xFFB7B7CE)),
                    PokemonTipo("Psíquico", Color(0xFFF95587))
                ),
                habilidad = "Cuerpo puro",
                naturaleza = "Firme",
                notaStat = "252 Atq / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/376.png",
                item = "Casco Rokoso"
            ),
            PokemonCajaUiItem(
                id = 392,
                numeroPokedex = "#0392",
                nombre = "Infernape",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(
                    PokemonTipo("Fuego", Color(0xFFEE8130)),
                    PokemonTipo("Lucha", Color(0xFFC22E28))
                ),
                habilidad = "Mar llamas",
                naturaleza = "Activa",
                notaStat = "252 Atq / 252 Vel / 4 Atq. Esp",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/392.png",
                item = "Vidasfera"
            ),
            PokemonCajaUiItem(
                id = 468,
                numeroPokedex = "#0468",
                nombre = "Togekiss",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(
                    PokemonTipo("Hada", Color(0xFFD685AD)),
                    PokemonTipo("Volador", Color(0xFFA98FF3))
                ),
                habilidad = "Dicha",
                naturaleza = "Modesta",
                notaStat = "252 PS / 252 Atq. Esp / 4 Vel",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/468.png",
                item = "Restos"
            ),
            PokemonCajaUiItem(
                id = 598,
                numeroPokedex = "#0598",
                nombre = "Ferrothorn",
                nivel = 50,
                genero = "Hembra",
                tipos = listOf(
                    PokemonTipo("Planta", Color(0xFF7AC74C)),
                    PokemonTipo("Acero", Color(0xFFB7B7CE))
                ),
                habilidad = "Punta acero",
                naturaleza = "Plácida",
                notaStat = "252 PS / 88 Def / 168 Def. Esp",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/598.png",
                item = "Restos"
            ),
            PokemonCajaUiItem(
                id = 823,
                numeroPokedex = "#0823",
                nombre = "Corviknight",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(
                    PokemonTipo("Acero", Color(0xFFB7B7CE)),
                    PokemonTipo("Volador", Color(0xFFA98FF3))
                ),
                habilidad = "Presión",
                naturaleza = "Agitada",
                notaStat = "252 PS / 252 Def / 4 Def. Esp",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/823.png",
                item = "Casco Rokoso"
            ),
            PokemonCajaUiItem(
                id = 635,
                numeroPokedex = "#0635",
                nombre = "Hydreigon",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(
                    PokemonTipo("Siniestro", Color(0xFF705746)),
                    PokemonTipo("Dragón", Color(0xFF6F35FC))
                ),
                habilidad = "Levitación",
                naturaleza = "Miedosa",
                notaStat = "252 Atq. Esp / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/635.png",
                item = "Gafas Elegidas"
            )
        )

        _uiState.update {
            it.copy(
                pokemonList = mockPokemonList,
                pokemonSeleccionado = mockPokemonList.firstOrNull(),
                contador = mockPokemonList.size
            )
        }
    }

    fun seleccionarPokemon(id: Int) {
        val selected = _uiState.value.pokemonList.find { it.id == id }
        _uiState.update {
            it.copy(pokemonSeleccionado = selected)
        }
    }
}
