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
        val typePlanta = Color(0xFF7AC74C)
        val typeVeneno = Color(0xFFA33EA1)
        val typeFuego = Color(0xFFEE8130)
        val typeAgua = Color(0xFF6390F0)
        val typeVolador = Color(0xFFA98FF3)
        val typeElectrico = Color(0xFFF7D02C)
        val typeLucha = Color(0xFFC22E28)
        val typeAcero = Color(0xFFB7B7CE)
        val typeRoca = Color(0xFFB6A136)
        val typeSiniestro = Color(0xFF705746)
        val typePsiquico = Color(0xFFF95587)
        val typeHada = Color(0xFFD685AD)
        val typeFantasma = Color(0xFF735797)
        val typeNormal = Color(0xFFA8A878)
        val typeBicho = Color(0xFFA6B91A)
        val typeDragon = Color(0xFF6F35FC)
        val typeTierra = Color(0xFFE2BF65)

        val catalog = listOf(
            PokemonCajaUiItem(
                id = 1,
                numeroPokedex = "#0001",
                nombre = "Bulbasaur",
                nivel = 5,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Planta", typePlanta), PokemonTipo("Veneno", typeVeneno)),
                habilidad = "Espesura",
                naturaleza = "Modesta",
                notaStat = "3V (Sin Atq)",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/1.png",
                movimientos = listOf(MovimientoUi("Látigo Cepa", typePlanta), MovimientoUi("Bomba Lodo", typeVeneno), MovimientoUi("Somnífero", typePlanta), MovimientoUi("Placaje", typeNormal))
            ),
            PokemonCajaUiItem(
                id = 2,
                numeroPokedex = "#0002",
                nombre = "Ivysaur",
                nivel = 16,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Planta", typePlanta), PokemonTipo("Veneno", typeVeneno)),
                habilidad = "Espesura",
                naturaleza = "Modesta",
                notaStat = "4V Perfectos",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/2.png",
                movimientos = listOf(MovimientoUi("Látigo Cepa", typePlanta), MovimientoUi("Bomba Lodo", typeVeneno), MovimientoUi("Polvo Veneno", typeVeneno), MovimientoUi("Derribo", typeNormal))
            ),
            PokemonCajaUiItem(
                id = 3,
                numeroPokedex = "#0003",
                nombre = "Venusaur",
                nivel = 36,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Planta", typePlanta), PokemonTipo("Veneno", typeVeneno)),
                habilidad = "Espesura",
                naturaleza = "Modesta",
                notaStat = "5V Perfectos",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/3.png",
                movimientos = listOf(MovimientoUi("Rayo Solar", typePlanta), MovimientoUi("Bomba Lodo", typeVeneno), MovimientoUi("Terremoto", typeTierra), MovimientoUi("Síntesis", typePlanta))
            ),
            PokemonCajaUiItem(
                id = 4,
                numeroPokedex = "#0004",
                nombre = "Charmander",
                nivel = 5,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Fuego", typeFuego)),
                habilidad = "Mar llamas",
                naturaleza = "Miedosa",
                notaStat = "4V (Sin Atq. Esp)",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/4.png",
                movimientos = listOf(MovimientoUi("Ascuas", typeFuego), MovimientoUi("Garra Dragón", typeDragon), MovimientoUi("Lanzallamas", typeFuego), MovimientoUi("Ataque Rápido", typeNormal))
            ),
            PokemonCajaUiItem(
                id = 5,
                numeroPokedex = "#0005",
                nombre = "Charmeleon",
                nivel = 16,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Fuego", typeFuego)),
                habilidad = "Mar llamas",
                naturaleza = "Miedosa",
                notaStat = "5V Perfectos",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/5.png",
                movimientos = listOf(MovimientoUi("Lanzallamas", typeFuego), MovimientoUi("Garra Dragón", typeDragon), MovimientoUi("Colmillo Ígneo", typeFuego), MovimientoUi("Cuchillada", typeNormal))
            ),
            PokemonCajaUiItem(
                id = 6,
                numeroPokedex = "#0006",
                nombre = "Charizard",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Fuego", typeFuego), PokemonTipo("Volador", typeVolador)),
                habilidad = "Mar llamas",
                naturaleza = "Miedosa",
                notaStat = "252 Atq. Esp / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/6.png",
                item = "Gafas Elegidas",
                movimientos = listOf(MovimientoUi("Lanzallamas", typeFuego), MovimientoUi("Tajo Aéreo", typeVolador), MovimientoUi("Pulso Dragón", typeDragon), MovimientoUi("Rayo Solar", typePlanta))
            ),
            PokemonCajaUiItem(
                id = 25,
                numeroPokedex = "#0025",
                nombre = "Pikachu",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Eléctrico", typeElectrico)),
                habilidad = "Electricidad estática",
                naturaleza = "Miedosa",
                notaStat = "5V Perfectos (Sin Atq)",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/25.png",
                item = "Banda Focus",
                movimientos = listOf(MovimientoUi("Rayo", typeElectrico), MovimientoUi("Surf", typeAgua), MovimientoUi("Cola Férrea", typeAcero), MovimientoUi("Ataque Rápido", typeNormal))
            ),
            PokemonCajaUiItem(
                id = 143,
                numeroPokedex = "#0143",
                nombre = "Snorlax",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Normal", typeNormal)),
                habilidad = "Sebo",
                naturaleza = "Agitada",
                notaStat = "252 PS / 252 Def / 4 Def. Esp",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/143.png",
                item = "Restos",
                movimientos = listOf(MovimientoUi("Golpe Cuerpo", typeNormal), MovimientoUi("Triturar", typeSiniestro), MovimientoUi("Terremoto", typeTierra), MovimientoUi("Descanso", typePsiquico))
            ),
            PokemonCajaUiItem(
                id = 212,
                numeroPokedex = "#0212",
                nombre = "Scizor",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Bicho", typeBicho), PokemonTipo("Acero", typeAcero)),
                habilidad = "Experto",
                naturaleza = "Firme",
                notaStat = "252 PS / 252 Atq / 4 Vel",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/212.png",
                item = "Banda Focus",
                movimientos = listOf(MovimientoUi("Puño Bullet", typeAcero), MovimientoUi("Tijera X", typeBicho), MovimientoUi("Desarme", typeSiniestro), MovimientoUi("Danza Espada", typeNormal))
            ),
            PokemonCajaUiItem(
                id = 248,
                numeroPokedex = "#0248",
                nombre = "Tyranitar",
                nivel = 50,
                genero = "Hembra",
                tipos = listOf(PokemonTipo("Roca", typeRoca), PokemonTipo("Siniestro", typeSiniestro)),
                habilidad = "Chorro arena",
                naturaleza = "Cauta",
                notaStat = "252 PS / 252 Def. Esp / 4 Atq",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/248.png",
                item = "Restos",
                movimientos = listOf(MovimientoUi("Roca Afilada", typeRoca), MovimientoUi("Triturar", typeSiniestro), MovimientoUi("Terremoto", typeTierra), MovimientoUi("Puño Fuego", typeFuego))
            ),
            PokemonCajaUiItem(
                id = 282,
                numeroPokedex = "#0282",
                nombre = "Gardevoir",
                nivel = 50,
                genero = "Hembra",
                tipos = listOf(PokemonTipo("Psíquico", typePsiquico), PokemonTipo("Hada", typeHada)),
                habilidad = "Rastro",
                naturaleza = "Modesta",
                notaStat = "252 Atq. Esp / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/282.png",
                item = "Pañuelo Elegido",
                movimientos = listOf(MovimientoUi("Fuerza Lunar", typeHada), MovimientoUi("Psíquico", typePsiquico), MovimientoUi("Rayo Carga", typeElectrico), MovimientoUi("Bola Sombra", typeFantasma))
            ),
            PokemonCajaUiItem(
                id = 350,
                numeroPokedex = "#0350",
                nombre = "Milotic",
                nivel = 50,
                genero = "Hembra",
                tipos = listOf(PokemonTipo("Agua", typeAgua)),
                habilidad = "Escama especial",
                naturaleza = "Osada",
                notaStat = "252 PS / 252 Def / 4 Atq. Esp",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/350.png",
                item = "Restos",
                movimientos = listOf(MovimientoUi("Surf", typeAgua), MovimientoUi("Rayo Hielo", typeAgua), MovimientoUi("Recuperación", typeNormal), MovimientoUi("Tóxico", typeNormal))
            ),
            PokemonCajaUiItem(
                id = 376,
                numeroPokedex = "#0376",
                nombre = "Metagross",
                nivel = 50,
                genero = "Sin género",
                tipos = listOf(PokemonTipo("Acero", typeAcero), PokemonTipo("Psíquico", typePsiquico)),
                habilidad = "Cuerpo puro",
                naturaleza = "Firme",
                notaStat = "252 Atq / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/376.png",
                item = "Casco Rokoso",
                movimientos = listOf(MovimientoUi("Puño Meteoro", typeAcero), MovimientoUi("Cabezazo Zen", typePsiquico), MovimientoUi("Terremoto", typeTierra), MovimientoUi("Puño Hielo", typeHada))
            ),
            PokemonCajaUiItem(
                id = 392,
                numeroPokedex = "#0392",
                nombre = "Infernape",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Fuego", typeFuego), PokemonTipo("Lucha", typeLucha)),
                habilidad = "Mar llamas",
                naturaleza = "Activa",
                notaStat = "252 Atq / 252 Vel / 4 Atq. Esp",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/392.png",
                item = "Vidasfera",
                movimientos = listOf(MovimientoUi("A Bocajarro", typeLucha), MovimientoUi("Envite Ígneo", typeFuego), MovimientoUi("Puño Trueno", typeElectrico), MovimientoUi("Ida y Vuelta", typeBicho))
            ),
            PokemonCajaUiItem(
                id = 445,
                numeroPokedex = "#0445",
                nombre = "Garchomp",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Dragón", typeDragon), PokemonTipo("Tierra", typeTierra)),
                habilidad = "Piel tosca",
                naturaleza = "Alegre",
                notaStat = "252 Atq / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/445.png",
                item = "Vidasfera",
                movimientos = listOf(MovimientoUi("Terremoto", typeTierra), MovimientoUi("Garra Dragón", typeDragon), MovimientoUi("Danza Dragón", typeDragon), MovimientoUi("Roca Afilada", typeRoca))
            ),
            PokemonCajaUiItem(
                id = 448,
                numeroPokedex = "#0448",
                nombre = "Lucario",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Lucha", typeLucha), PokemonTipo("Acero", typeAcero)),
                habilidad = "Foco interno",
                naturaleza = "Pícara",
                notaStat = "252 Atq / 252 Atq. Esp / 4 Vel",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/448.png",
                item = "Vidasfera",
                movimientos = listOf(MovimientoUi("A Bocajarro", typeLucha), MovimientoUi("Puño Bala", typeAcero), MovimientoUi("Velocidad Extrema", typeNormal), MovimientoUi("Esfera Aural", typeLucha))
            ),
            PokemonCajaUiItem(
                id = 468,
                numeroPokedex = "#0468",
                nombre = "Togekiss",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Hada", typeHada), PokemonTipo("Volador", typeVolador)),
                habilidad = "Dicha",
                naturaleza = "Modesta",
                notaStat = "252 PS / 252 Atq. Esp / 4 Vel",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/468.png",
                item = "Restos",
                movimientos = listOf(MovimientoUi("Tajo Aéreo", typeVolador), MovimientoUi("Brillo Mágico", typeHada), MovimientoUi("Onda Certera", typeLucha), MovimientoUi("Respiro", typeNormal))
            ),
            PokemonCajaUiItem(
                id = 598,
                numeroPokedex = "#0598",
                nombre = "Ferrothorn",
                nivel = 50,
                genero = "Hembra",
                tipos = listOf(PokemonTipo("Planta", typePlanta), PokemonTipo("Acero", typeAcero)),
                habilidad = "Punta acero",
                naturaleza = "Plácida",
                notaStat = "252 PS / 88 Def / 168 Def. Esp",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/598.png",
                item = "Restos",
                movimientos = listOf(MovimientoUi("Giro Bola", typeAcero), MovimientoUi("Látigo Cepa", typePlanta), MovimientoUi("Tramparroca", typeRoca), MovimientoUi("Drenadoras", typePlanta))
            ),
            PokemonCajaUiItem(
                id = 635,
                numeroPokedex = "#0635",
                nombre = "Hydreigon",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Siniestro", typeSiniestro), PokemonTipo("Dragón", typeDragon)),
                habilidad = "Levitación",
                naturaleza = "Miedosa",
                notaStat = "252 Atq. Esp / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/635.png",
                item = "Gafas Elegidas",
                movimientos = listOf(MovimientoUi("Pulso Umbrío", typeSiniestro), MovimientoUi("Cometa Draco", typeDragon), MovimientoUi("Lanzallamas", typeFuego), MovimientoUi("Foco Esplendor", typeAcero))
            ),
            PokemonCajaUiItem(
                id = 658,
                numeroPokedex = "#0658",
                nombre = "Greninja",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Agua", typeAgua), PokemonTipo("Siniestro", typeSiniestro)),
                habilidad = "Mutatipo",
                naturaleza = "Miedosa",
                notaStat = "252 Atq. Esp / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/658.png",
                item = "Vidasfera",
                movimientos = listOf(MovimientoUi("Hidrobomba", typeAgua), MovimientoUi("Pulso Umbrío", typeSiniestro), MovimientoUi("Rayo Hielo", typeAgua), MovimientoUi("Ida y Vuelta", typeBicho))
            ),
            PokemonCajaUiItem(
                id = 778,
                numeroPokedex = "#0778",
                nombre = "Mimikyu",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Fantasma", typeFantasma), PokemonTipo("Hada", typeHada)),
                habilidad = "Disfraz",
                naturaleza = "Firme",
                notaStat = "252 Atq / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/778.png",
                item = "Banda Focus",
                movimientos = listOf(MovimientoUi("Carantoña", typeHada), MovimientoUi("Garra Umbría", typeFantasma), MovimientoUi("Sombra Vil", typeFantasma), MovimientoUi("Danza Espada", typeNormal))
            ),
            PokemonCajaUiItem(
                id = 823,
                numeroPokedex = "#0823",
                nombre = "Corviknight",
                nivel = 50,
                genero = "Macho",
                tipos = listOf(PokemonTipo("Acero", typeAcero), PokemonTipo("Volador", typeVolador)),
                habilidad = "Presión",
                naturaleza = "Agitada",
                notaStat = "252 PS / 252 Def / 4 Def. Esp",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/823.png",
                item = "Casco Rokoso",
                movimientos = listOf(MovimientoUi("Pájaro Osado", typeVolador), MovimientoUi("Plancha Corporal", typeLucha), MovimientoUi("Respiro", typeNormal), MovimientoUi("Despejar", typeNormal))
            ),
            PokemonCajaUiItem(
                id = 887,
                numeroPokedex = "#0887",
                nombre = "Dragapult",
                nivel = 50,
                genero = "Hembra",
                tipos = listOf(PokemonTipo("Dragón", typeDragon), PokemonTipo("Fantasma", typeFantasma)),
                habilidad = "Infiltrador",
                naturaleza = "Miedosa",
                notaStat = "252 Atq. Esp / 252 Vel / 4 PS",
                spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/887.png",
                item = "Pañuelo Elegido",
                movimientos = listOf(MovimientoUi("Cometa Draco", typeDragon), MovimientoUi("Bola Sombra", typeFantasma), MovimientoUi("Lanzallamas", typeFuego), MovimientoUi("Rayo", typeElectrico))
            )
        )

        val initialBox = catalog.take(18)

        _uiState.update {
            it.copy(
                pokemonList = initialBox,
                pokedexNacional = catalog,
                pokemonSeleccionado = initialBox.firstOrNull(),
                contador = initialBox.size
            )
        }
    }

    val pokedexFiltrada: List<PokemonCajaUiItem>
        get() {
            val state = _uiState.value
            val query = state.textoBusqueda.trim().lowercase()
            if (query.isEmpty()) return state.pokedexNacional
            return state.pokedexNacional.filter { pokemon ->
                when (state.filtroSeleccionado) {
                    FiltroBusqueda.NOMBRE -> pokemon.nombre.lowercase().contains(query) || pokemon.apodo.lowercase().contains(query)
                    FiltroBusqueda.TIPO -> pokemon.tipos.any { it.nombre.lowercase().contains(query) }
                    FiltroBusqueda.HABILIDAD -> pokemon.habilidad.lowercase().contains(query)
                    FiltroBusqueda.MOVIMIENTO -> pokemon.movimientos.any { it.nombre.lowercase().contains(query) }
                }
            }
        }

    fun seleccionarPokemon(id: Int) {
        val selected = _uiState.value.pokemonList.find { it.id == id }
        _uiState.update {
            it.copy(pokemonSeleccionado = selected)
        }
    }

    fun actualizarPokemon(pokemonEditado: PokemonCajaUiItem) {
        _uiState.update { state ->
            val updatedList = state.pokemonList.map { p ->
                if (p.id == pokemonEditado.id) pokemonEditado else p
            }
            state.copy(
                pokemonList = updatedList,
                pokemonSeleccionado = if (state.pokemonSeleccionado?.id == pokemonEditado.id) pokemonEditado else state.pokemonSeleccionado
            )
        }
    }

    fun onTextoBusquedaChanged(texto: String) {
        _uiState.update { it.copy(textoBusqueda = texto) }
    }

    fun onFiltroSelected(filtro: FiltroBusqueda) {
        _uiState.update { it.copy(filtroSeleccionado = filtro) }
    }

    fun setAnadirModalOpen(open: Boolean) {
        _uiState.update { it.copy(isAnadirModalOpen = open) }
    }

    fun anadirPokemonACaja(especie: PokemonCajaUiItem) {
        val newId = (_uiState.value.pokemonList.maxOfOrNull { it.id } ?: 0) + 1
        val nuevoPokemon = especie.copy(id = newId)
        _uiState.update { state ->
            val updatedList = state.pokemonList + nuevoPokemon
            state.copy(
                pokemonList = updatedList,
                pokemonSeleccionado = nuevoPokemon,
                contador = updatedList.size,
                isAnadirModalOpen = false
            )
        }
    }
}
