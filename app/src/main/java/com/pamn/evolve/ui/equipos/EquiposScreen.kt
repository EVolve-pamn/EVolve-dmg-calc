package com.pamn.evolve.ui.equipos

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.pamn.evolve.data.local.user.entity.TeamEntity
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.caja.PokemonCajaUiItem
import com.pamn.evolve.ui.theme.EVolveTheme

data class EquipoUiItem(
    val id: Int,
    val indexFormatted: String,
    val nombre: String,
    val modalidad: String,
    val totalPokemon: String,
    val isActive: Boolean,
    val sprites: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquiposScreen(
    modifier: Modifier = Modifier,
    userRepository: UserDataRepository? = null,
    catalogRepository: CatalogRoomRepository? = null,
    onCloseClick: () -> Unit = {},
    onCargarEquipoClick: (EquipoUiItem) -> Unit = {},
    viewModel: EquiposViewModel = if (userRepository != null && catalogRepository != null) {
        viewModel(factory = EquiposViewModel.provideFactory(userRepository, catalogRepository))
    } else {
        viewModel()
    }
) {
    val uiState by viewModel.uiState.collectAsState()

    val mockEquipos = remember {
        listOf(
            EquipoUiItem(
                id = 1,
                indexFormatted = "01",
                nombre = "Teselia competitivo",
                modalidad = "Individual",
                totalPokemon = "6/6",
                isActive = true,
                sprites = listOf(
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/445.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/6.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/25.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/448.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/212.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/635.png"
                )
            ),
            EquipoUiItem(
                id = 2,
                indexFormatted = "02",
                nombre = "Liga de Teselia",
                modalidad = "Individual",
                totalPokemon = "6/6",
                isActive = false,
                sprites = listOf(
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/1.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/2.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/3.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/4.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/5.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/6.png"
                )
            ),
            EquipoUiItem(
                id = 3,
                indexFormatted = "03",
                nombre = "Teselia ofensivo",
                modalidad = "Dobles",
                totalPokemon = "6/6",
                isActive = false,
                sprites = listOf(
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/248.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/376.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/392.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/468.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/350.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/143.png"
                )
            )
        )
    }

    val displayEquipos = if (uiState.equiposList.isNotEmpty()) uiState.equiposList else null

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

            // Cabecera: Título 'Equipos guardados', X icon a la derecha, subtítulo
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = { viewModel.setCrearModalOpen(true) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B2B)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("+ Crear", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    IconButton(
                        onClick = onCloseClick,
                        modifier = Modifier.size(44.dp)
                    ) {
                        CloseXIcon(modifier = Modifier.size(20.dp), tint = Color(0xFF18181B))
                    }
                }
            }

            Text(
                text = "Selecciona un equipo para activarlo.",
                fontSize = 14.sp,
                color = Color(0xFF71717A)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de tarjetas
            if (displayEquipos != null) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    itemsIndexed(displayEquipos) { index, equipoUi ->
                        val isSelected = uiState.selectedIndex == index
                        EquipoCardRealItem(
                            equipo = equipoUi,
                            isSelected = isSelected,
                            onClick = { viewModel.setSelectedIndex(index) },
                            onDeleteTeam = { viewModel.solicitarEliminarEquipo(equipoUi.teamEntity) },
                            onRemovePokemon = { pokeId ->
                                viewModel.solicitarEliminarPokemonDeEquipo(equipoUi.teamEntity.id, pokeId)
                            }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    itemsIndexed(mockEquipos) { index, equipo ->
                        val isSelected = uiState.selectedIndex == index
                        EquipoCardItem(
                            equipo = equipo,
                            isSelected = isSelected,
                            onClick = { viewModel.setSelectedIndex(index) }
                        )
                    }
                }
            }
        }

        // Botón inferior naranja flotante 'Cargar equipo seleccionado'
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = {
                    val currentSelectedMock = mockEquipos.getOrNull(uiState.selectedIndex)
                    if (currentSelectedMock != null) {
                        onCargarEquipoClick(currentSelectedMock)
                    }
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .shadow(8.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722)),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Cargar equipo seleccionado",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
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

@Composable
fun EquipoCardItem(
    equipo: EquipoUiItem,
    isSelected: Boolean,
    onClick: () -> Unit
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
                        text = "$activeLabel · ${equipo.modalidad} · ${equipo.totalPokemon}",
                        fontSize = 13.sp,
                        color = subtitleColor
                    )
                }

                Text(
                    text = equipo.indexFormatted,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = subtitleColor
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                equipo.sprites.forEach { spriteUrl ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(spriteBgColor),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = spriteUrl,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CloseXIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(size.width * 0.2f, size.height * 0.2f),
            end = Offset(size.width * 0.8f, size.height * 0.8f),
            strokeWidth = strokeWidth * 1.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.8f, size.height * 0.2f),
            end = Offset(size.width * 0.2f, size.height * 0.8f),
            strokeWidth = strokeWidth * 1.2f,
            cap = StrokeCap.Round
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EquiposScreenPreview() {
    EVolveTheme {
        EquiposScreen()
    }
}
