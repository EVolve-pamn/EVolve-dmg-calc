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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.caja.PokemonCajaUiItem
import com.pamn.evolve.ui.theme.EVolveTheme
import com.pamn.evolve.ui.tools.PokemonEsTranslator

data class ClimaInfo(val nombre: String, val color: Color)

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

    if (uiState.isLoading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F7)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color(0xFFFF6B2B))
        }
        return
    }

    val climaList = remember {
        listOf(
            ClimaInfo("Ninguno", Color(0xFF71717A)),
            ClimaInfo("Sol", Color(0xFFEE8130)),
            ClimaInfo("Lluvia", Color(0xFF6390F0)),
            ClimaInfo("Tormenta Arena", Color(0xFFE2BF65)),
            ClimaInfo("Nieve", Color(0xFF96D9D6))
        )
    }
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
                // Defensor Arriba (Tarjeta completa clicable para cambiar defensor)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { viewModel.setDefensorSheetOpen(true) }
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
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
                        modifier = Modifier.size(100.dp)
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

                // Atacante Abajo (Tarjeta completa clicable para cambiar atacante)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { viewModel.setAtacanteSheetOpen(true) }
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sprite Atacante limpio
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(100.dp)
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
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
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
                                            text = PokemonEsTranslator.traducirMovimiento(mov.nombre),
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

        // 4. Sección inferior: Condiciones y Modificadores de combate en orden estricto solicitado:
        // 1. Golpe crítico
        // 2. Clima (dos filas)
        // 3. Estado del atacante (dos filas)
        // 4. Boosts / Modificadores
        // 5. Estado del defensor (dos filas)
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

                // 1. Golpe Crítico Switch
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

                HorizontalDivider(color = Color(0xFFE4E4E7), thickness = 1.dp)

                // 2. Clima en dos filas
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Clima", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF71717A))
                    val row1 = climaList.take(3)
                    val row2 = climaList.drop(3)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row1.forEach { climaItem ->
                            val isSel = uiState.climaSeleccionado.equals(climaItem.nombre, ignoreCase = true)
                            FilterChip(
                                selected = isSel,
                                onClick = { viewModel.setClima(climaItem.nombre) },
                                leadingIcon = {
                                    WeatherIcon(
                                        clima = climaItem.nombre,
                                        tint = if (isSel) climaItem.color else Color(0xFF71717A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(climaItem.nombre, fontSize = 11.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row2.forEach { climaItem ->
                            val isSel = uiState.climaSeleccionado.equals(climaItem.nombre, ignoreCase = true)
                            FilterChip(
                                selected = isSel,
                                onClick = { viewModel.setClima(climaItem.nombre) },
                                leadingIcon = {
                                    WeatherIcon(
                                        clima = climaItem.nombre,
                                        tint = if (isSel) climaItem.color else Color(0xFF71717A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(climaItem.nombre, fontSize = 11.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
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

                HorizontalDivider(color = Color(0xFFE4E4E7), thickness = 1.dp)

                // 3. Estado del Atacante (dos filas)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Estado del Atacante", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF71717A))
                    val row1Est = estados.take(2)
                    val row2Est = estados.drop(2)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row1Est.forEach { est ->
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row2Est.forEach { est ->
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

                HorizontalDivider(color = Color(0xFFE4E4E7), thickness = 1.dp)

                // 4. Boosts / Modificadores (Ataque, Defensa, At. Esp., Def. Esp., Velocidad)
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
                        label = "Ataque",
                        value = uiState.boostAtkAtacante,
                        onValueChange = { viewModel.setBoostAtkAtacante(it) }
                    )
                    StatStepperRow(
                        label = "Defensa",
                        value = uiState.boostDefDefensor,
                        onValueChange = { viewModel.setBoostDefDefensor(it) }
                    )
                    StatStepperRow(
                        label = "At. Esp.",
                        value = uiState.boostSpAAtacante,
                        onValueChange = { viewModel.setBoostSpAAtacante(it) }
                    )
                    StatStepperRow(
                        label = "Def. Esp.",
                        value = uiState.boostSpDDefensor,
                        onValueChange = { viewModel.setBoostSpDDefensor(it) }
                    )
                    StatStepperRow(
                        label = "Velocidad",
                        value = uiState.boostVelAtacante,
                        onValueChange = { viewModel.setBoostVelocidad(it) }
                    )
                }

                HorizontalDivider(color = Color(0xFFE4E4E7), thickness = 1.dp)

                // 5. Estado del Defensor (dos filas)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Estado del Defensor", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF71717A))
                    val row1Est = estados.take(2)
                    val row2Est = estados.drop(2)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row1Est.forEach { est ->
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row2Est.forEach { est ->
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
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            IconButton(
                onClick = { onValueChange(value - 1) },
                enabled = value > -6,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (value > -6) Color(0xFFF0F0F2) else Color(0xFFE4E4E7))
            ) {
                Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (value > -6) Color(0xFF18181B) else Color(0xFFA1A1AA))
            }

            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (value != 0) Color(0xFFFF6B2B) else Color(0xFFF0F0F2)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (value > 0) "+$value" else "$value",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (value != 0) Color.White else Color(0xFF18181B)
                )
            }

            IconButton(
                onClick = { onValueChange(value + 1) },
                enabled = value < 6,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (value < 6) Color(0xFFF0F0F2) else Color(0xFFE4E4E7))
            ) {
                Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (value < 6) Color(0xFF18181B) else Color(0xFFA1A1AA))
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
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = remember(pokemonList, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) pokemonList
        else pokemonList.filter {
            it.apodo.lowercase().contains(q) || it.nombre.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            searchQuery = ""
            onDismiss()
        },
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
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF18181B)
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar por nombre o apodo...", color = Color(0xFFA1A1AA)) },
                leadingIcon = { SearchIcon(modifier = Modifier.size(20.dp), tint = Color(0xFF71717A)) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            CloseIcon(modifier = Modifier.size(16.dp), tint = Color(0xFF71717A))
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    focusedBorderColor = Color(0xFFE4E4E7),
                    unfocusedBorderColor = Color(0xFFE4E4E7)
                )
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
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            } else if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No se encontraron Pokémon",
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
                    items(filteredList, key = { it.id }) { pokemon ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    searchQuery = ""
                                    onSelect(pokemon)
                                },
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
fun SearchIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        drawCircle(
            color = tint,
            radius = size.width * 0.35f,
            center = Offset(size.width * 0.4f, size.height * 0.4f),
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.65f, size.height * 0.65f),
            end = Offset(size.width * 0.9f, size.height * 0.9f),
            strokeWidth = strokeWidth * 1.2f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun CloseIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        drawLine(color = tint, start = Offset(size.width * 0.2f, size.height * 0.2f), end = Offset(size.width * 0.8f, size.height * 0.8f), strokeWidth = strokeWidth * 1.2f, cap = StrokeCap.Round)
        drawLine(color = tint, start = Offset(size.width * 0.8f, size.height * 0.2f), end = Offset(size.width * 0.2f, size.height * 0.8f), strokeWidth = strokeWidth * 1.2f, cap = StrokeCap.Round)
    }
}

@Composable
fun WeatherIcon(clima: String, tint: Color, modifier: Modifier = Modifier) {
    when (clima.lowercase()) {
        "sol" -> SunWeatherIcon(modifier = modifier, tint = tint)
        "lluvia" -> RainWeatherIcon(modifier = modifier, tint = tint)
        "tormenta arena", "tormenta de arena" -> SandstormWeatherIcon(modifier = modifier, tint = tint)
        "nieve" -> SnowWeatherIcon(modifier = modifier, tint = tint)
        else -> NoneWeatherIcon(modifier = modifier, tint = tint)
    }
}

@Composable
fun NoneWeatherIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.8.dp.toPx()
        drawCircle(color = tint, style = Stroke(width = strokeWidth))
        drawLine(
            color = tint,
            start = Offset(size.width * 0.25f, size.height * 0.75f),
            end = Offset(size.width * 0.75f, size.height * 0.25f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun SunWeatherIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.width * 0.23f
        drawCircle(color = tint, radius = r, center = Offset(cx, cy))
        val strokeWidth = 1.8.dp.toPx()
        val rayInner = r + 2.dp.toPx()
        val rayOuter = size.width * 0.46f
        for (i in 0 until 8) {
            val angle = Math.toRadians((i * 45).toDouble())
            val cosA = Math.cos(angle).toFloat()
            val sinA = Math.sin(angle).toFloat()
            drawLine(
                color = tint,
                start = Offset(cx + rayInner * cosA, cy + rayInner * sinA),
                end = Offset(cx + rayOuter * cosA, cy + rayOuter * sinA),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun RainWeatherIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.12f)
            cubicTo(
                size.width * 0.2f, size.height * 0.5f,
                size.width * 0.2f, size.height * 0.88f,
                size.width * 0.5f, size.height * 0.88f
            )
            cubicTo(
                size.width * 0.8f, size.height * 0.88f,
                size.width * 0.8f, size.height * 0.5f,
                size.width * 0.5f, size.height * 0.12f
            )
            close()
        }
        drawPath(path = path, color = tint)
    }
}

@Composable
fun SandstormWeatherIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.8.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(size.width * 0.15f, size.height * 0.28f),
            end = Offset(size.width * 0.85f, size.height * 0.28f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.25f, size.height * 0.5f),
            end = Offset(size.width * 0.75f, size.height * 0.5f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.15f, size.height * 0.72f),
            end = Offset(size.width * 0.85f, size.height * 0.72f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun SnowWeatherIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val strokeWidth = 1.8.dp.toPx()
        val len = size.width * 0.4f
        for (i in 0 until 6) {
            val angle = Math.toRadians((i * 60).toDouble())
            val cosA = Math.cos(angle).toFloat()
            val sinA = Math.sin(angle).toFloat()
            drawLine(
                color = tint,
                start = Offset(cx, cy),
                end = Offset(cx + len * cosA, cy + len * sinA),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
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
