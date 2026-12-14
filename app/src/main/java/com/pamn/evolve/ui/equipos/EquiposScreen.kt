package com.pamn.evolve.ui.equipos

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.caja.BackArrowIcon
import com.pamn.evolve.ui.caja.CloseXMarkIcon
import com.pamn.evolve.ui.caja.CopyIcon
import com.pamn.evolve.ui.caja.DraggedPokemonOverlay
import com.pamn.evolve.ui.caja.PokePasteExporter
import com.pamn.evolve.ui.caja.PokemonCajaUiItem
import com.pamn.evolve.ui.caja.ReorderDragController
import com.pamn.evolve.ui.caja.parsePokemonTipo
import com.pamn.evolve.ui.calculadora.DamageCalculator
import com.pamn.evolve.ui.theme.EVolveTheme

data class AttackerTypeInfo(
    val nombreEs: String,
    val nombreEn: String,
    val color: Color
)

val allTypesList = listOf(
    AttackerTypeInfo("Normal", "normal", Color(0xFFA8A878)),
    AttackerTypeInfo("Fuego", "fire", Color(0xFFEE8130)),
    AttackerTypeInfo("Agua", "water", Color(0xFF6390F0)),
    AttackerTypeInfo("Planta", "grass", Color(0xFF7AC74C)),
    AttackerTypeInfo("Eléctrico", "electric", Color(0xFFF7D02C)),
    AttackerTypeInfo("Hielo", "ice", Color(0xFF96D9D6)),
    AttackerTypeInfo("Lucha", "fighting", Color(0xFFC22E28)),
    AttackerTypeInfo("Veneno", "poison", Color(0xFFA33EA1)),
    AttackerTypeInfo("Tierra", "ground", Color(0xFFE2BF65)),
    AttackerTypeInfo("Volador", "flying", Color(0xFFA98FF3)),
    AttackerTypeInfo("Psíquico", "psychic", Color(0xFFF95587)),
    AttackerTypeInfo("Bicho", "bug", Color(0xFFA6B91A)),
    AttackerTypeInfo("Roca", "rock", Color(0xFFB6A136)),
    AttackerTypeInfo("Fantasma", "ghost", Color(0xFF735797)),
    AttackerTypeInfo("Dragón", "dragon", Color(0xFF6F35FC)),
    AttackerTypeInfo("Siniestro", "dark", Color(0xFF705746)),
    AttackerTypeInfo("Acero", "steel", Color(0xFFB7B7CE)),
    AttackerTypeInfo("Hada", "fairy", Color(0xFFD685AD))
)

fun mapSpanishTypeToEnglish(name: String): String = when (name.trim().lowercase()) {
    "planta", "grass" -> "grass"
    "veneno", "poison" -> "poison"
    "fuego", "fire" -> "fire"
    "agua", "water" -> "water"
    "volador", "flying" -> "flying"
    "eléctrico", "electrico", "electric" -> "electric"
    "lucha", "fighting" -> "fighting"
    "acero", "steel" -> "steel"
    "roca", "rock" -> "rock"
    "siniestro", "dark" -> "dark"
    "psíquico", "psiquico", "psychic" -> "psychic"
    "hada", "fairy" -> "fairy"
    "fantasma", "ghost" -> "ghost"
    "normal" -> "normal"
    "bicho", "bug" -> "bug"
    "dragón", "dragon" -> "dragon"
    "hielo", "ice" -> "ice"
    "tierra", "ground" -> "ground"
    else -> name.lowercase()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquiposScreen(
    modifier: Modifier = Modifier,
    userRepository: UserDataRepository? = null,
    catalogRepository: CatalogRoomRepository? = null,
    onEditarPokemonClick: (PokemonCajaUiItem) -> Unit = {},
    onCargarEquipoClick: (EquipoConPokemonUi) -> Unit = {},
    viewModel: EquiposViewModel = if (userRepository != null && catalogRepository != null) {
        viewModel(factory = EquiposViewModel.provideFactory(userRepository, catalogRepository))
    } else {
        viewModel()
    }
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val selectedTeam = uiState.selectedTeamDetail

    if (selectedTeam != null) {
        EquipoDetalleView(
            team = selectedTeam,
            offensiveCoverage = selectedTeam.coberturaOfensiva,
            userBoxList = uiState.userBoxList,
            onBack = { viewModel.selectTeamDetail(null) },
            onEditarPokemonClick = onEditarPokemonClick,
            onRemovePokemon = { pokeId ->
                viewModel.solicitarEliminarPokemonDeEquipo(selectedTeam.teamEntity.id, pokeId)
            },
            onMovePokemon = { sourceId, targetId ->
                viewModel.reordenarPokemonEnEquipo(selectedTeam.teamEntity.id, sourceId, targetId)
            },
            onAddPokemonToTeam = { pokeId ->
                viewModel.addPokemonToTeam(selectedTeam.teamEntity.id, pokeId)
            },
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F7))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Cabecera: Título 'Equipos guardados' y botones de crear/importar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Equipos guardados",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { viewModel.setCrearModalOpen(true, initialTab = 1) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18181B)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Importar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Button(
                            onClick = { viewModel.setCrearModalOpen(true, initialTab = 0) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B2B)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("+ Crear", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                Text(
                    text = "Selecciona un equipo para ver sus detalles.",
                    fontSize = 14.sp,
                    color = Color(0xFF71717A)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Lista de tarjetas unificadas blancas de equipos desde Room
                if (uiState.equiposList.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        itemsIndexed(uiState.equiposList) { index, equipoUi ->
                            val isSelected = uiState.selectedIndex == index
                            EquipoCardRealItem(
                                equipo = equipoUi,
                                isSelected = isSelected,
                                onClick = {
                                    viewModel.setSelectedIndex(index)
                                    viewModel.selectTeamDetail(equipoUi)
                                },
                                onDeleteTeam = { viewModel.solicitarEliminarEquipo(equipoUi.teamEntity) },
                                onExportTeam = {
                                    val text = PokePasteExporter.exportTeam(equipoUi.pokemonList)
                                    clipboardManager.setText(AnnotatedString(text))
                                    Toast.makeText(context, "PokePaste del equipo copiado al portapapeles", Toast.LENGTH_SHORT).show()
                                },
                                onRemovePokemon = { pokeId ->
                                    viewModel.solicitarEliminarPokemonDeEquipo(equipoUi.teamEntity.id, pokeId)
                                }
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No tienes equipos creados. Pulsa '+ Crear' para crear tu primer equipo.",
                            fontSize = 14.sp,
                            color = Color(0xFF71717A),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Botón inferior naranja flotante 'Crear nuevo equipo'
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = { viewModel.setCrearModalOpen(true, initialTab = 0) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .shadow(8.dp, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722)),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Crear nuevo equipo",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }

    // Modal Bottom Sheet para Crear / Importar Equipo
    if (uiState.isCrearModalOpen) {
        ModalCrearEquipoSheet(
            userBoxList = uiState.userBoxList,
            initialTab = uiState.initialCrearModalTab,
            onConfirmPC = { nombre, selectedIds ->
                viewModel.crearEquipo(nombre, selectedIds)
            },
            onConfirmPokePaste = { nombre, text ->
                viewModel.importarEquipoPokePaste(nombre, text)
            },
            onDismiss = { viewModel.setCrearModalOpen(false) }
        )
    }

    // Confirmation Dialog: Eliminar Equipo
    val pendingTeam = uiState.pendingDeleteTeam
    if (pendingTeam != null) {
        AlertDialog(
            onDismissRequest = { viewModel.cancelarEliminarEquipo() },
            title = {
                Text("¿Eliminar equipo?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("¿Estás seguro de que quieres eliminar el equipo \"${pendingTeam.name}\"? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmarEliminarEquipo() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelarEliminarEquipo() }) {
                    Text("Cancelar", color = Color(0xFF71717A))
                }
            }
        )
    }

    // Confirmation Dialog: Eliminar Pokémon del Equipo
    val pendingRemove = uiState.pendingRemovePokemon
    if (pendingRemove != null) {
        AlertDialog(
            onDismissRequest = { viewModel.cancelarEliminarPokemonDeEquipo() },
            title = {
                Text("¿Quitar Pokémon del equipo?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("¿Estás seguro de que quieres quitar a este Pokémon del equipo?")
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmarEliminarPokemonDeEquipo() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelarEliminarPokemonDeEquipo() }) {
                    Text("Cancelar", color = Color(0xFF71717A))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipoDetalleView(
    team: EquipoConPokemonUi,
    offensiveCoverage: CoberturaOfensivaEquipo = team.coberturaOfensiva,
    userBoxList: List<PokemonCajaUiItem>,
    onBack: () -> Unit,
    onEditarPokemonClick: (PokemonCajaUiItem) -> Unit,
    onRemovePokemon: (Int) -> Unit,
    onMovePokemon: (Int, Int) -> Unit,
    onAddPokemonToTeam: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditingName by remember { mutableStateOf(false) }
    var teamNameInput by remember { mutableStateOf(team.nombre) }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var isAddSheetOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val reorderController = remember { ReorderDragController() }
    reorderController.onMove = onMovePokemon

    val tabs = listOf("Equipo", "Debilidades", "Cobertura")

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F7))
                .padding(16.dp)
        ) {
        // Cabecera superior: Botón volver + Nombre del equipo + Botón Exportar PokePaste
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(40.dp)
            ) {
                BackArrowIcon(modifier = Modifier.size(20.dp), tint = Color(0xFF18181B))
            }

            if (isEditingName) {
                OutlinedTextField(
                    value = teamNameInput,
                    onValueChange = { teamNameInput = it },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                TextButton(onClick = { isEditingName = false }) {
                    Text("OK", fontWeight = FontWeight.Bold, color = Color(0xFFFF6B2B))
                }
            } else {
                Text(
                    text = teamNameInput,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF18181B),
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { isEditingName = true }) {
                    Text("✎ Editar nombre", fontSize = 12.sp, color = Color(0xFF71717A))
                }
            }

            // Botón visible de Exportar PokePaste del equipo
            IconButton(
                onClick = {
                    val text = PokePasteExporter.exportTeam(team.pokemonList)
                    clipboardManager.setText(AnnotatedString(text))
                    Toast.makeText(context, "PokePaste del equipo copiado al portapapeles", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE4E4E7))
            ) {
                CopyIcon(modifier = Modifier.size(18.dp), tint = Color(0xFF18181B))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Fila de pestañas ("Equipo", "Debilidades", "Cobertura")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            tabs.forEachIndexed { idx, tabTitle ->
                val isSelected = selectedTabIndex == idx
                Column(
                    modifier = Modifier
                        .clickable { selectedTabIndex = idx }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = tabTitle,
                        fontSize = 15.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color(0xFF18181B) else Color(0xFF71717A)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFFFF6B2B))
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTabIndex) {
            0 -> {
                // Pestaña "Equipo"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tu equipo",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B)
                    )
                    Text(
                        text = "${team.pokemonList.size} / 6 Pokémon",
                        fontSize = 13.sp,
                        color = Color(0xFF71717A),
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                val teamMembers = team.pokemonList
                val showAddSlot = teamMembers.size < 6
                val totalGridItems = teamMembers.size + (if (showAddSlot) 1 else 0)

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(
                        count = totalGridItems,
                        key = { idx ->
                            if (idx < teamMembers.size) "pokemon-${teamMembers[idx].id}" else "add-pokemon-slot"
                        }
                    ) { idx ->
                        if (idx < teamMembers.size) {
                            val poke = teamMembers[idx]
                            val slotFormatted = String.format(java.util.Locale.US, "%02d", idx + 1)
                            var isMenuExpanded by remember { mutableStateOf(false) }

                            Card(
                                modifier = Modifier
                                    .animateItem()
                                    .fillMaxWidth()
                                    .then(reorderController.modifierFor(poke.id))
                                    .alpha(if (reorderController.draggedId == poke.id) 0.35f else 1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFF0F0F2)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AsyncImage(
                                                model = poke.spriteUrl,
                                                contentDescription = poke.nombre,
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .alpha(if (reorderController.draggedId == poke.id) 0f else 1f)
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = slotFormatted,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFA1A1AA)
                                            )
                                            Box {
                                                IconButton(
                                                    onClick = { isMenuExpanded = true },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Text("⋮", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF71717A))
                                                }
                                                DropdownMenu(
                                                    expanded = isMenuExpanded,
                                                    onDismissRequest = { isMenuExpanded = false }
                                                ) {
                                                    DropdownMenuItem(
                                                        text = { Text("Quitar del equipo", color = Color.Red) },
                                                        onClick = {
                                                            isMenuExpanded = false
                                                            onRemovePokemon(poke.id)
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Text(
                                        text = if (poke.apodo.isNotBlank()) poke.apodo else poke.nombre,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF18181B),
                                        maxLines = 1
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        poke.tipos.forEach { tipo ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(tipo.color)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = tipo.nombre,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = "Objeto: ${poke.item ?: "Sin objeto"}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF71717A),
                                        maxLines = 1
                                    )

                                    Text(
                                        text = "Habilidad: ${poke.habilidad}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF71717A),
                                        maxLines = 1
                                    )

                                    // 4 Movimientos reales en barras oscuras
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        poke.movimientos.take(4).forEach { mov ->
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFF18181B))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(mov.colorTipo)
                                                    )
                                                    Text(
                                                        text = mov.nombre,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = { onEditarPokemonClick(poke) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 36.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B2B)),
                                        contentPadding = PaddingValues(vertical = 4.dp)
                                    ) {
                                        Text("Editar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        } else {
                            // Tarjeta "+ Añadir del PC"
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, Color(0xFFE4E4E7), RoundedCornerShape(16.dp))
                                    .clickable { isAddSheetOpen = true },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("+", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF6B2B))
                                        Text("Añadir del PC", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF18181B))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // Pestaña "Debilidades"
                DebilidadesTabContent(team = team)
            }
            2 -> {
                CoberturaOfensivaTabContent(coverage = offensiveCoverage)
            }
        }
    }

    if (isAddSheetOpen) {
        val existingIds = team.pokemonList.map { it.id }.toSet()
        val candidateBoxList = userBoxList.filterNot { it.id in existingIds }

        ModalBottomSheet(
            onDismissRequest = { isAddSheetOpen = false },
            containerColor = Color(0xFFF5F5F7)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.7f)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Añadir Pokémon al equipo",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF18181B)
                )

                if (candidateBoxList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No tienes más Pokémon disponibles en tu caja para añadir.",
                            fontSize = 14.sp,
                            color = Color(0xFF71717A)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(candidateBoxList, key = { it.id }) { poke ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onAddPokemonToTeam(poke.id)
                                        isAddSheetOpen = false
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFFF0F0F2)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AsyncImage(
                                            model = poke.spriteUrl,
                                            contentDescription = poke.nombre,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = poke.apodo,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF18181B)
                                        )
                                        Text(
                                            text = "${poke.nombre} · Nv. ${poke.nivel}",
                                            fontSize = 12.sp,
                                            color = Color(0xFF71717A)
                                        )
                                    }

                                    Text("+ Añadir", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF6B2B))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    DraggedPokemonOverlay(
        controller = reorderController,
        pokemon = team.pokemonList.firstOrNull { it.id == reorderController.draggedId }
    )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.CoberturaOfensivaTabContent(coverage: CoberturaOfensivaEquipo) {
    Column(
        modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111318))
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Cobertura ofensiva del equipo", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    text = if (coverage.offensiveMoveCount == 0) "Sin movimientos físicos o especiales." else
                        "${coverage.tipos.size} tipos cubiertos · ${coverage.offensiveMoveCount} movimientos ofensivos",
                    fontSize = 13.sp, color = Color(0xFFA1A1AA)
                )
                if (coverage.tipos.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        coverage.tipos.forEach { row ->
                            val label = allTypesList.firstOrNull { it.nombreEn == row.tipo }?.nombreEs ?: row.tipo
                            val color = allTypesList.firstOrNull { it.nombreEn == row.tipo }?.color ?: Color.Gray
                            Surface(color = color, shape = RoundedCornerShape(8.dp)) {
                                Text("$label · ${row.pokemonCount}P/${row.moveCount}M", modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Text("Cobertura por Pokémon", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF18181B))
        if (coverage.pokemon.isEmpty()) {
            Text("Añade Pokémon al equipo para ver su cobertura ofensiva.", fontSize = 14.sp, color = Color(0xFF71717A))
        } else {
            coverage.pokemon.forEach { pokemon ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(pokemon.nombre, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF18181B))
                        Text("${pokemon.movimientosOfensivos.size} movimientos físicos/especiales", fontSize = 12.sp, color = Color(0xFF71717A))
                        Text(
                            text = pokemon.movimientosOfensivos.takeIf { it.isNotEmpty() }?.joinToString(" · ")
                                ?: "Sin movimientos ofensivos",
                            fontSize = 12.sp, color = Color(0xFF52525B)
                        )
                        if (pokemon.tiposCubiertos.isNotEmpty()) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                pokemon.tiposCubiertos.forEach { type ->
                                    val info = allTypesList.firstOrNull { it.nombreEn == type }
                                    Surface(color = info?.color ?: Color.Gray, shape = RoundedCornerShape(7.dp)) {
                                        Text(info?.nombreEs ?: type, modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            Text("No tiene cobertura superefectiva con sus movimientos ofensivos.", fontSize = 12.sp, color = Color(0xFF71717A))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DebilidadesTabContent(team: EquipoConPokemonUi) {
    val teamMembers = team.pokemonList

    if (teamMembers.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Añade Pokémon al equipo para analizar sus debilidades.",
                fontSize = 14.sp,
                color = Color(0xFF71717A)
            )
        }
        return
    }

    // Matriz de 18 tipos
    val matrix = allTypesList.map { atkType ->
        val multipliers = teamMembers.map { poke ->
            val memberTypesEn = poke.tipos.map { mapSpanishTypeToEnglish(it.nombre) }
            DamageCalculator.getTotalTypeEffectiveness(atkType.nombreEn, memberTypesEn)
        }
        val weakCount = multipliers.count { it >= 2.0 }
        Triple(atkType, multipliers, weakCount)
    }

    val maxWeakCount = matrix.maxOfOrNull { it.third } ?: 0
    val topWeakItems = if (maxWeakCount >= 2) {
        matrix.filter { it.third == maxWeakCount }
    } else emptyList()

    val topWeakText = if (topWeakItems.isNotEmpty()) {
        val names = topWeakItems.joinToString(" y ") { it.first.nombreEs }
        "$names · $maxWeakCount/${teamMembers.size} débiles"
    } else {
        "Equipo equilibrado sin debilidades críticas"
    }

    val topSubtitle = if (topWeakItems.isNotEmpty()) {
        "Revisa estas amenazas antes de combatir."
    } else {
        "No hay debilidades acumuladas en tu equipo."
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tarjeta negra superior (#111318)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111318))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = topWeakText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = topSubtitle,
                    fontSize = 13.sp,
                    color = Color(0xFFA1A1AA)
                )
            }
        }

        // Leyenda
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF111318))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("×2", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text("débil", fontSize = 12.sp, color = Color(0xFF71717A))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFFF5722))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("×4", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text("muy débil", fontSize = 12.sp, color = Color(0xFF71717A))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("—", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA1A1AA))
                    Text("sin debilidad", fontSize = 12.sp, color = Color(0xFF71717A))
                }
            }
        }

        // Tabla matriz (Tarjeta blanca redondeada 20.dp)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                // Cabecera de la tabla
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tipo",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF71717A),
                        modifier = Modifier.width(72.dp)
                    )

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        teamMembers.forEach { poke ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                AsyncImage(
                                    model = poke.spriteUrl,
                                    contentDescription = poke.nombre,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = (if (poke.apodo.isNotBlank()) poke.apodo else poke.nombre).take(3).replaceFirstChar { it.uppercase() },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF18181B)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Total",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B),
                        modifier = Modifier.width(44.dp),
                        textAlign = TextAlign.End
                    )
                }

                HorizontalDivider(color = Color(0xFFE4E4E7))

                // 18 filas
                matrix.forEachIndexed { rowIndex, (atkType, mults, weakCount) ->
                    val isAlt = rowIndex % 2 == 1
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isAlt) Color(0xFFF8F9FA) else Color.White)
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(72.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(atkType.color)
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = atkType.nombreEs,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            mults.forEach { mult ->
                                Box(
                                    modifier = Modifier.width(28.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        mult >= 4.0 -> {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0xFFFF5722))
                                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                                            ) {
                                                Text("×4", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }
                                        mult >= 2.0 -> {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0xFF111318))
                                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                                            ) {
                                                Text("×2", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }
                                        else -> {
                                            Text("—", fontSize = 12.sp, color = Color(0xFFA1A1AA))
                                        }
                                    }
                                }
                            }
                        }

                        val isHighWeak = weakCount >= 3
                        Text(
                            text = "$weakCount/${teamMembers.size}",
                            fontSize = 12.sp,
                            fontWeight = if (isHighWeak) FontWeight.Bold else FontWeight.Medium,
                            color = if (isHighWeak) Color(0xFFFF5722) else Color(0xFF18181B),
                            modifier = Modifier.width(44.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EquipoCardRealItem(
    equipo: EquipoConPokemonUi,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDeleteTeam: () -> Unit,
    onExportTeam: () -> Unit,
    onRemovePokemon: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = equipo.nombre,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111318)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Individual · ${equipo.totalPokemonStr}",
                        fontSize = 13.sp,
                        color = Color(0xFF71717A)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = equipo.indexFormatted,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFA1A1AA),
                        modifier = Modifier.padding(end = 4.dp)
                    )

                    // Export PokePaste button directly on card
                    IconButton(
                        onClick = onExportTeam,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF0F0F2))
                    ) {
                        CopyIcon(modifier = Modifier.size(14.dp), tint = Color(0xFF18181B))
                    }

                    // Delete team button
                    IconButton(
                        onClick = onDeleteTeam,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF0F0F2))
                    ) {
                        CloseXMarkIcon(modifier = Modifier.size(14.dp), tint = Color(0xFFE53935))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Fila de miniaturas de Pokémon del equipo con AsyncImage
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (equipo.pokemonList.isEmpty()) {
                    Text(
                        text = "Sin Pokémon en este equipo",
                        fontSize = 12.sp,
                        color = Color(0xFF71717A)
                    )
                } else {
                    equipo.pokemonList.forEach { item ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF0F0F2))
                                .clickable { onRemovePokemon(item.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = item.spriteUrl,
                                contentDescription = item.nombre,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalCrearEquipoSheet(
    userBoxList: List<PokemonCajaUiItem>,
    initialTab: Int = 0,
    onConfirmPC: (String, List<Int>) -> Unit,
    onConfirmPokePaste: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by remember { mutableIntStateOf(initialTab) }
    var teamName by remember { mutableStateOf("") }
    var selectedPokemonIds by remember { mutableStateOf(setOf<Int>()) }
    var pokePasteText by remember { mutableStateOf("") }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF5F5F7)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Crear Nuevo Equipo",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF18181B)
            )

            // Selector de pestañas claras superiores: "Desde mi PC" / "Importar PokePaste"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE4E4E7))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (activeTab == 0) Color.White else Color.Transparent)
                        .clickable { activeTab = 0 }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Desde mi PC",
                        fontSize = 13.sp,
                        fontWeight = if (activeTab == 0) FontWeight.Bold else FontWeight.Medium,
                        color = if (activeTab == 0) Color(0xFF18181B) else Color(0xFF71717A)
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (activeTab == 1) Color.White else Color.Transparent)
                        .clickable { activeTab = 1 }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Importar PokePaste",
                        fontSize = 13.sp,
                        fontWeight = if (activeTab == 1) FontWeight.Bold else FontWeight.Medium,
                        color = if (activeTab == 1) Color(0xFF18181B) else Color(0xFF71717A)
                    )
                }
            }

            OutlinedTextField(
                value = teamName,
                onValueChange = { teamName = it },
                label = { Text("Nombre del equipo (Opcional)") },
                placeholder = { Text("ej. Untitled Team 1234") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            if (activeTab == 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Selecciona de 1 a 6 Pokémon de tu caja:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF71717A)
                    )
                    Text(
                        text = "${selectedPokemonIds.size} / 6 seleccionados",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF6B2B)
                    )
                }

                if (userBoxList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No tienes Pokémon en tu caja para crear un equipo. Añade Pokémon en 'Mi caja' primero.",
                            fontSize = 14.sp,
                            color = Color(0xFF71717A)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(userBoxList, key = { it.id }) { item ->
                            val isChecked = item.id in selectedPokemonIds
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        val current = selectedPokemonIds.toMutableSet()
                                        if (isChecked) {
                                            current.remove(item.id)
                                        } else {
                                            if (current.size < 6) {
                                                current.add(item.id)
                                            }
                                        }
                                        selectedPokemonIds = current
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isChecked) Color(0xFF18181B) else Color.White
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            val current = selectedPokemonIds.toMutableSet()
                                            if (checked) {
                                                if (current.size < 6) current.add(item.id)
                                            } else {
                                                current.remove(item.id)
                                            }
                                            selectedPokemonIds = current
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = Color(0xFFFF6B2B))
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFFF0F0F2)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AsyncImage(
                                            model = item.spriteUrl,
                                            contentDescription = item.nombre,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = item.apodo,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isChecked) Color.White else Color(0xFF18181B)
                                        )
                                        Text(
                                            text = "${item.nombre} · Nv. ${item.nivel}",
                                            fontSize = 12.sp,
                                            color = if (isChecked) Color(0xFFA1A1AA) else Color(0xFF71717A)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        onConfirmPC(teamName, selectedPokemonIds.toList())
                    },
                    enabled = selectedPokemonIds.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .shadow(4.dp, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF6B2B),
                        disabledContainerColor = Color(0xFFD4D4D8)
                    ),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Text(
                        text = "Guardar equipo",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Pega a continuación tu equipo en formato PokePaste / Showdown:",
                        fontSize = 13.sp,
                        color = Color(0xFF71717A)
                    )
                    OutlinedTextField(
                        value = pokePasteText,
                        onValueChange = { pokePasteText = it },
                        placeholder = {
                            Text(
                                "Garchomp @ Life Orb\nAbility: Rough Skin\nEVs: 252 Atk / 4 SpD / 252 Spe\nJolly Nature\n- Earthquake\n- Dragon Claw\n- Stone Edge\n- Swords Dance",
                                fontSize = 11.sp,
                                color = Color(0xFFA1A1AA)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        maxLines = 15,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Button(
                    onClick = {
                        onConfirmPokePaste(teamName, pokePasteText)
                    },
                    enabled = pokePasteText.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .shadow(4.dp, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF6B2B),
                        disabledContainerColor = Color(0xFFD4D4D8)
                    ),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Text(
                        text = "Importar y crear equipo",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EquiposScreenPreview() {
    EVolveTheme {
        EquiposScreen()
    }
}
