package com.pamn.evolve.ui.calculadora

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.caja.PokemonCajaUiItem
import com.pamn.evolve.ui.theme.EVolveTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculadoraScreen(
    modifier: Modifier = Modifier,
    userRepository: UserDataRepository? = null,
    catalogRepository: CatalogRoomRepository? = null,
    viewModel: CalculadoraViewModel = if (userRepository != null && catalogRepository != null) {
        viewModel(factory = CalculadoraViewModel.provideFactory(userRepository, catalogRepository))
    } else {
        viewModel()
    }
) {
    val uiState by viewModel.uiState.collectAsState()

    val climas = listOf("Ninguno", "Sol", "Lluvia", "Tormenta Arena", "Nieve")
    val estados = listOf("Normal", "Quemado", "Paralizado", "Envenenado")

    val atacante = uiState.atacante
    val defensor = uiState.defensor
    val damageResult = uiState.damageResult

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cabecera superior homogénea (estilo Mi Caja)
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Calculadora",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF18181B)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        // 1. Arena de combate superior (tarjeta oscura #111318)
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
                // Cabecera con botones de cambio
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { viewModel.setAtacanteSheetOpen(true) }) {
                        Text(
                            text = "Cambiar atacante ›",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    TextButton(onClick = { viewModel.setDefensorSheetOpen(true) }) {
                        Text(
                            text = "Cambiar defensor ›",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Defensor Arriba (Sprite limpio sin elipses negras)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = defensor?.apodo ?: defensor?.nombre ?: "Sin Defensor",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (defensor != null) "Nv. ${defensor.nivel}" else "--",
                            fontSize = 13.sp,
                            color = Color(0xFFA1A1AA)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            defensor?.tipos?.forEach { tipo ->
                                TipoChip(nombre = tipo.nombre, color = tipo.color)
                            }
                        }
                    }

                    // Sprite Defensor limpio
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(100.dp)
                            .clickable { viewModel.setDefensorSheetOpen(true) }
                    ) {
                        val spriteDefensor = defensor?.battleFrontSpriteUrl?.ifBlank { null } ?: defensor?.spriteUrl ?: ""
                        if (spriteDefensor.isNotBlank()) {
                            AsyncImage(
                                model = spriteDefensor,
                                contentDescription = defensor?.nombre,
                                modifier = Modifier.size(96.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF27272A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            }
                        }
                    }
                }

                // Botón compacto de intercambio rápido entre Defensor y Atacante
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    HorizontalDivider(color = Color(0xFF27272A), thickness = 1.dp)
                    IconButton(
                        onClick = { viewModel.intercambiarAtacanteYDefensor() },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22252C))
                    ) {
                        SwapVertIcon(modifier = Modifier.size(20.dp), tint = Color(0xFFFF6B2B))
                    }
                }

                // Atacante Abajo (Sprite limpio sin elipses negras)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sprite Atacante limpio
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(100.dp)
                            .clickable { viewModel.setAtacanteSheetOpen(true) }
                    ) {
                        val spriteAtacante = atacante?.battleFrontSpriteUrl?.ifBlank { null } ?: atacante?.spriteUrl ?: ""
                        if (spriteAtacante.isNotBlank()) {
                            AsyncImage(
                                model = spriteAtacante,
                                contentDescription = atacante?.nombre,
                                modifier = Modifier.size(96.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF27272A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = atacante?.apodo ?: atacante?.nombre ?: "Sin Atacante",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (atacante != null) "Nv. ${atacante.nivel}" else "--",
                            fontSize = 13.sp,
                            color = Color(0xFFA1A1AA)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            atacante?.tipos?.forEach { tipo ->
                                TipoChip(nombre = tipo.nombre, color = tipo.color)
                            }
                        }
                    }
                }
            }
        }

        // 2. Bloque central de resultado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = damageResult?.damageRangeText ?: "0 PS",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF18181B)
                )
                Text(
                    text = damageResult?.percentRangeText ?: "0,0 % · Sin cálculo",
                    fontSize = 13.sp,
                    color = Color(0xFF71717A)
                )
            }

            // Insignia KO
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111318))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = damageResult?.koBadgeTitle ?: "--",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = damageResult?.koBadgeSubtitle ?: "--",
                        fontSize = 12.sp,
                        color = Color(0xFFA1A1AA)
                    )
                }
            }
        }

        // 3. Cuadrícula 2x2 de movimientos reales del atacante con su daño ya calculado
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Movimientos del atacante",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF18181B)
            )

            val movesCalculated = uiState.movimientosCalculados
            if (movesCalculated.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sin movimientos disponibles para el atacante",
                            fontSize = 14.sp,
                            color = Color(0xFF71717A)
                        )
                    }
                }
            } else {
                val rows = movesCalculated.chunked(2)
                rows.forEach { rowMoves ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowMoves.forEach { mov ->
                            val isSelected = mov.index == uiState.selectedMoveIndex
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { viewModel.seleccionarMovimiento(mov.index) }
                                    .then(
                                        if (isSelected) Modifier.border(2.dp, Color(0xFFFF6B2B), RoundedCornerShape(16.dp))
                                        else Modifier
                                    ),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFF18181B) else Color.White
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(mov.tipoColor)
                                        )
                                        Text(
                                            text = mov.nombre,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else Color(0xFF18181B),
                                            maxLines = 1
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = mov.damageResult.damageRangeText,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else Color(0xFF18181B)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isSelected) Color(0xFF27272A) else Color(0xFFF0F0F2))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = mov.damageResult.koBadgeTitle,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else Color(0xFF18181B)
                                            )
                                        }
                                    }

                                    Text(
                                        text = mov.damageResult.percentRangeText.substringBefore(" ·"),
                                        fontSize = 11.sp,
                                        color = if (isSelected) Color(0xFFA1A1AA) else Color(0xFF71717A)
                                    )
                                }
                            }
                        }
                        if (rowMoves.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 4. Sección inferior: Condiciones y Modificadores de combate
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Condiciones del combate",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF18181B)
                )

                // 4.1 PRIMER LUGAR: Modificaciones de características (Boosts completos de -6 a +6)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Modificaciones (Boosts)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF18181B)
                        )
                        TextButton(onClick = { viewModel.resetBoosts() }) {
                            Text("Restablecer", fontSize = 12.sp, color = Color(0xFFFF6B2B), fontWeight = FontWeight.Bold)
                        }
                    }

                    StatStepperRow(
                        label = "Ataque (Atk - Atacante)",
                        value = uiState.boostAtkAtacante,
                        onValueChange = { viewModel.setBoostAtkAtacante(it) }
                    )
                    StatStepperRow(
                        label = "Atq. Especial (SpA - Atacante)",
                        value = uiState.boostSpAAtacante,
                        onValueChange = { viewModel.setBoostSpAAtacante(it) }
                    )
                    StatStepperRow(
                        label = "Defensa (Def - Defensor)",
                        value = uiState.boostDefDefensor,
                        onValueChange = { viewModel.setBoostDefDefensor(it) }
                    )
                    StatStepperRow(
                        label = "Def. Especial (SpD - Defensor)",
                        value = uiState.boostSpDDefensor,
                        onValueChange = { viewModel.setBoostSpDDefensor(it) }
                    )
                }

                HorizontalDivider(color = Color(0xFFE4E4E7), thickness = 1.dp)

                // 4.2 DEBAJO: Clima
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Clima", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF71717A))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        climas.forEach { clima ->
                            val isSel = uiState.climaSeleccionado == clima
                            FilterChip(
                                selected = isSel,
                                onClick = { viewModel.setClima(clima) },
                                label = { Text(clima, fontSize = 11.sp) },
                                shape = RoundedCornerShape(16.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color(0xFFF0F0F2),
                                    selectedContainerColor = Color(0xFF18181B),
                                    labelColor = Color(0xFF18181B),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // 4.3 DEBAJO: Estado del Atacante
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Estado del Atacante", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF71717A))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        estados.forEach { est ->
                            val isSel = uiState.estadoAtacante == est
                            FilterChip(
                                selected = isSel,
                                onClick = { viewModel.setEstadoAtacante(est) },
                                label = { Text(est, fontSize = 11.sp) },
                                shape = RoundedCornerShape(16.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color(0xFFF0F0F2),
                                    selectedContainerColor = Color(0xFF18181B),
                                    labelColor = Color(0xFF18181B),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // 4.4 DEBAJO: Estado del Defensor
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Estado del Defensor", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF71717A))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        estados.forEach { est ->
                            val isSel = uiState.estadoDefensor == est
                            FilterChip(
                                selected = isSel,
                                onClick = { viewModel.setEstadoDefensor(est) },
                                label = { Text(est, fontSize = 11.sp) },
                                shape = RoundedCornerShape(16.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color(0xFFF0F0F2),
                                    selectedContainerColor = Color(0xFF18181B),
                                    labelColor = Color(0xFF18181B),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // 4.5 DEBAJO: Golpe Crítico Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Golpe crítico", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF18181B))
                    Switch(
                        checked = uiState.esGolpeCritico,
                        onCheckedChange = { viewModel.setGolpeCritico(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFFFF6B2B)
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Modal Bottom Sheet para Seleccionar Atacante
    if (uiState.isAtacanteSheetOpen) {
        PokemonSelectionSheet(
            title = "Seleccionar Atacante desde la Caja",
            pokemonList = uiState.userBoxList,
            onSelect = { pokemon ->
                viewModel.seleccionarAtacante(pokemon)
            },
            onDismiss = { viewModel.setAtacanteSheetOpen(false) }
        )
    }

    // Modal Bottom Sheet para Seleccionar Defensor
    if (uiState.isDefensorSheetOpen) {
        PokemonSelectionSheet(
            title = "Seleccionar Defensor desde la Caja",
            pokemonList = uiState.userBoxList,
            onSelect = { pokemon ->
                viewModel.seleccionarDefensor(pokemon)
            },
            onDismiss = { viewModel.setDefensorSheetOpen(false) }
        )
    }
}

@Composable
fun StatStepperRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF18181B)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { onValueChange(value - 1) },
                enabled = value > -6,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (value > -6) Color(0xFFF0F0F2) else Color(0xFFE4E4E7))
            ) {
                Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (value > -6) Color(0xFF18181B) else Color(0xFFA1A1AA))
            }

            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (value != 0) Color(0xFFFF6B2B) else Color(0xFFF0F0F2)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (value > 0) "+$value" else "$value",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (value != 0) Color.White else Color(0xFF18181B)
                )
            }

            IconButton(
                onClick = { onValueChange(value + 1) },
                enabled = value < 6,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (value < 6) Color(0xFFF0F0F2) else Color(0xFFE4E4E7))
            ) {
                Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (value < 6) Color(0xFF18181B) else Color(0xFFA1A1AA))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonSelectionSheet(
    title: String,
    pokemonList: List<PokemonCajaUiItem>,
    onSelect: (PokemonCajaUiItem) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF5F5F7)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF18181B)
            )

            if (pokemonList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No tienes Pokémon en tu caja. Añade Pokémon desde la sección 'Mi caja' para usarlos en la calculadora.",
                        fontSize = 14.sp,
                        color = Color(0xFF71717A),
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(pokemonList, key = { it.id }) { pokemon ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelect(pokemon) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFF0F0F2)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val spriteToShow = if (pokemon.battleFrontSpriteUrl.isNotBlank()) pokemon.battleFrontSpriteUrl else pokemon.spriteUrl
                                    if (spriteToShow.isNotBlank()) {
                                        AsyncImage(
                                            model = spriteToShow,
                                            contentDescription = pokemon.nombre,
                                            modifier = Modifier.size(44.dp)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFD4D4D8)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("?", color = Color.DarkGray, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (pokemon.apodo.isNotBlank()) pokemon.apodo else pokemon.nombre,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF18181B)
                                        )
                                        Text(
                                            text = "Nv. ${pokemon.nivel}",
                                            fontSize = 12.sp,
                                            color = Color(0xFF71717A)
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        pokemon.tipos.forEach { tipo ->
                                            TipoChip(nombre = tipo.nombre, color = tipo.color)
                                        }
                                    }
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
fun TipoChip(nombre: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = nombre,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun SwapVertIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        val x1 = size.width * 0.35f
        drawLine(
            color = tint,
            start = Offset(x1, size.height * 0.78f),
            end = Offset(x1, size.height * 0.22f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(x1, size.height * 0.22f),
            end = Offset(x1 - size.width * 0.15f, size.height * 0.42f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(x1, size.height * 0.22f),
            end = Offset(x1 + size.width * 0.15f, size.height * 0.42f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        val x2 = size.width * 0.65f
        drawLine(
            color = tint,
            start = Offset(x2, size.height * 0.22f),
            end = Offset(x2, size.height * 0.78f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(x2, size.height * 0.78f),
            end = Offset(x2 - size.width * 0.15f, size.height * 0.58f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(x2, size.height * 0.78f),
            end = Offset(x2 + size.width * 0.15f, size.height * 0.58f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CalculadoraScreenPreview() {
    EVolveTheme {
        CalculadoraScreen()
    }
}
