package com.pamn.evolve.ui.equipos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.pamn.evolve.data.local.user.entity.TeamEntity
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.caja.BackArrowIcon
import com.pamn.evolve.ui.caja.PokemonCajaUiItem
import com.pamn.evolve.ui.theme.EVolveTheme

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

    val selectedTeam = uiState.selectedTeamDetail

    if (selectedTeam != null) {
        EquipoDetalleView(
            team = selectedTeam,
            userBoxList = uiState.userBoxList,
            onBack = { viewModel.selectTeamDetail(null) },
            onEditarPokemonClick = onEditarPokemonClick,
            onRemovePokemon = { pokeId ->
                viewModel.solicitarEliminarPokemonDeEquipo(selectedTeam.teamEntity.id, pokeId)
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

                // Cabecera: Título 'Equipos guardados' y botón de crear equipo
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
                    Button(
                        onClick = { viewModel.setCrearModalOpen(true) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B2B)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("+ Crear", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Text(
                    text = "Selecciona un equipo para ver sus detalles.",
                    fontSize = 14.sp,
                    color = Color(0xFF71717A)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Lista de equipos desde Room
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
                    onClick = { viewModel.setCrearModalOpen(true) },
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

    // Modal Bottom Sheet para Crear Equipo
    if (uiState.isCrearModalOpen) {
        ModalCrearEquipoSheet(
            userBoxList = uiState.userBoxList,
            onConfirm = { nombre, selectedIds ->
                viewModel.crearEquipo(nombre, selectedIds)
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
    userBoxList: List<PokemonCajaUiItem>,
    onBack: () -> Unit,
    onEditarPokemonClick: (PokemonCajaUiItem) -> Unit,
    onRemovePokemon: (Int) -> Unit,
    onAddPokemonToTeam: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditingName by remember { mutableStateOf(false) }
    var teamNameInput by remember { mutableStateOf(team.nombre) }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var isAddSheetOpen by remember { mutableStateOf(false) }

    val tabs = listOf("Equipo", "Debilidades", "Cobertura")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
            .padding(16.dp)
    ) {
        // Cabecera superior: Botón volver + Nombre del equipo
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
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Fila de pestañas ("Equipo", "Debilidades", "Cobertura") con subrayado naranja en "Equipo"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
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

        // Cabecera: "Tu equipo" + "X/6 Pokémon"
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

        // Cuadrícula 2 columnas para miembros del equipo (tarjetas blancas)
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
            items(totalGridItems) { idx ->
                if (idx < teamMembers.size) {
                    val poke = teamMembers[idx]
                    val slotFormatted = String.format(java.util.Locale.US, "%02d", idx + 1)
                    var isMenuExpanded by remember { mutableStateOf(false) }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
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
                                        modifier = Modifier.size(40.dp)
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
}

@Composable
fun EquipoCardRealItem(
    equipo: EquipoConPokemonUi,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDeleteTeam: () -> Unit,
    onRemovePokemon: (Int) -> Unit
) {
    val backgroundColor = if (isSelected) Color(0xFF111318) else Color(0xFFF8F9FA)
    val textColor = if (isSelected) Color.White else Color(0xFF18181B)
    val subtitleColor = if (isSelected) Color(0xFFA1A1AA) else Color(0xFF71717A)
    val spriteBgColor = if (isSelected) Color(0xFF27272A) else Color(0xFFE4E4E7)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .then(
                if (!isSelected) Modifier.border(1.dp, Color(0xFFE4E4E7), RoundedCornerShape(20.dp))
                else Modifier
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = equipo.nombre,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val activeLabel = if (isSelected || equipo.isActive) "Activo" else "Inactivo"
                    Text(
                        text = "$activeLabel · ${equipo.modalidad} · ${equipo.totalPokemonStr}",
                        fontSize = 13.sp,
                        color = subtitleColor
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = equipo.indexFormatted,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = subtitleColor
                    )
                    IconButton(
                        onClick = onDeleteTeam,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Text("X", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Fila de miniaturas de Pokémon del equipo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (equipo.pokemonList.isEmpty()) {
                    Text(
                        text = "Sin Pokémon en este equipo",
                        fontSize = 12.sp,
                        color = subtitleColor
                    )
                } else {
                    equipo.pokemonList.forEach { item ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(spriteBgColor)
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
    onConfirm: (String, List<Int>) -> Unit,
    onDismiss: () -> Unit
) {
    var teamName by remember { mutableStateOf("") }
    var selectedPokemonIds by remember { mutableStateOf(setOf<Int>()) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF5F5F7)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Crear Nuevo Equipo",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF18181B)
                )
                Text(
                    text = "${selectedPokemonIds.size} / 6 seleccionados",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF6B2B)
                )
            }

            OutlinedTextField(
                value = teamName,
                onValueChange = { teamName = it },
                label = { Text("Nombre del equipo") },
                placeholder = { Text("ej. Teselia competitivo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Text(
                text = "Selecciona de 1 a 6 Pokémon de tu caja:",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF71717A)
            )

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
                    onConfirm(teamName, selectedPokemonIds.toList())
                },
                enabled = teamName.isNotBlank() && selectedPokemonIds.isNotEmpty(),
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
