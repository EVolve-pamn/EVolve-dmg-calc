package com.pamn.evolve.ui.calculadora

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.pamn.evolve.ui.theme.EVolveTheme

data class MovimientoCalculadora(
    val nombre: String,
    val tipoNombre: String,
    val tipoColor: Color,
    val categoria: String,
    val potencia: String,
    val stab: String
)

@Composable
fun CalculadoraScreen(
    modifier: Modifier = Modifier
) {
    var atacanteNombre by remember { mutableStateOf("Garchomp") }
    var defensorNombre by remember { mutableStateOf("Excadrill") }

    // Movimientos de muestra
    val movimientosSample = remember {
        listOf(
            MovimientoCalculadora("Terremoto", "TIERRA", Color(0xFFE2BF65), "Físico", "100", "STAB ×1,5"),
            MovimientoCalculadora("Garra Dragón", "DRAGÓN", Color(0xFF6F35FC), "Físico", "80", "STAB ×1,5"),
            MovimientoCalculadora("Roca Afilada", "ROCA", Color(0xFFB6A136), "Físico", "100", "STAB ×1,0"),
            MovimientoCalculadora("Danza Espada", "NORMAL", Color(0xFFA8A878), "Estado", "0", "Aumento +2 Atq")
        )
    }
    var selectedMoveIndex by remember { mutableIntStateOf(0) }
    var isMoveDropdownExpanded by remember { mutableStateOf(false) }

    // Estados de condiciones de combate
    var climaSeleccionado by remember { mutableStateOf("Ninguno") }
    var estadoAtacante by remember { mutableStateOf("Normal") }
    var estadoDefensor by remember { mutableStateOf("Normal") }
    var boostAtaque by remember { mutableStateOf("0") }
    var boostDefensa by remember { mutableStateOf("0") }
    var esGolpeCritico by remember { mutableStateOf(false) }

    val climas = listOf("Ninguno", "Sol", "Lluvia", "Tormenta Arena", "Nieve")
    val estados = listOf("Normal", "Quemado", "Paralizado", "Envenenado")
    val boosts = listOf("-1", "0", "+1", "+2")

    val selectedMove = movimientosSample[selectedMoveIndex]

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
                    TextButton(onClick = { /* Cambiar Atacante */ }) {
                        Text(
                            text = "Cambiar atacante ›",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    TextButton(onClick = { /* Cambiar Defensor */ }) {
                        Text(
                            text = "Cambiar defensor ›",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Defensor Arriba (Excadrill)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = defensorNombre,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Nv. 50",
                            fontSize = 13.sp,
                            color = Color(0xFFA1A1AA)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TipoChip(nombre = "Tierra", color = Color(0xFFE2BF65))
                            TipoChip(nombre = "Acero", color = Color(0xFFB7B7CE))
                        }
                    }

                    // Sprite Defensor con elipse oscura en la base
                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier.size(110.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(90.dp)
                                .height(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22252C))
                        )
                        AsyncImage(
                            model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/530.png",
                            contentDescription = defensorNombre,
                            modifier = Modifier.size(96.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Atacante Abajo (Garchomp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sprite Atacante con elipse oscura en la base
                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier.size(110.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(90.dp)
                                .height(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22252C))
                        )
                        AsyncImage(
                            model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/back/445.png",
                            contentDescription = atacanteNombre,
                            modifier = Modifier.size(96.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = atacanteNombre,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Nv. 50",
                            fontSize = 13.sp,
                            color = Color(0xFFA1A1AA)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TipoChip(nombre = "Dragón", color = Color(0xFF6F35FC))
                            TipoChip(nombre = "Tierra", color = Color(0xFFE2BF65))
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
                    text = "168–200 PS",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF18181B)
                )
                Text(
                    text = "77,4–92,2 % · low–high roll",
                    fontSize = 13.sp,
                    color = Color(0xFF71717A)
                )
            }

            // Insignia 2HKO
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111318))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "2HKO",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "100 % seguro",
                        fontSize = 12.sp,
                        color = Color(0xFFA1A1AA)
                    )
                }
            }
        }

        // 3. Selector de movimiento activo
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { isMoveDropdownExpanded = true },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Punto de color del tipo
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(selectedMove.tipoColor)
                        )
                        Text(
                            text = selectedMove.nombre,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF18181B)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "${selectedMove.tipoNombre} · ${selectedMove.categoria}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF71717A)
                        )
                        Text(
                            text = "Potencia ${selectedMove.potencia} · ${selectedMove.stab}",
                            fontSize = 11.sp,
                            color = Color(0xFFA1A1AA)
                        )
                    }

                    Text(
                        text = "v",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF71717A),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                DropdownMenu(
                    expanded = isMoveDropdownExpanded,
                    onDismissRequest = { isMoveDropdownExpanded = false }
                ) {
                    movimientosSample.forEachIndexed { index, mov ->
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(mov.tipoColor)
                                    )
                                    Text("${mov.nombre} (${mov.tipoNombre})")
                                }
                            },
                            onClick = {
                                selectedMoveIndex = index
                                isMoveDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // 4. Sección inferior de Condiciones y Modificadores de combate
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

                // Clima
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Clima", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF71717A))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        climas.forEach { clima ->
                            val isSel = climaSeleccionado == clima
                            FilterChip(
                                selected = isSel,
                                onClick = { climaSeleccionado = clima },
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

                // Estado del Atacante
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Estado del Atacante", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF71717A))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        estados.forEach { est ->
                            val isSel = estadoAtacante == est
                            FilterChip(
                                selected = isSel,
                                onClick = { estadoAtacante = est },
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

                // Estado del Defensor
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Estado del Defensor", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF71717A))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        estados.forEach { est ->
                            val isSel = estadoDefensor == est
                            FilterChip(
                                selected = isSel,
                                onClick = { estadoDefensor = est },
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

                // Boost Ataque
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Ataque (Atacante)", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF71717A))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        boosts.forEach { b ->
                            val isSel = boostAtaque == b
                            FilterChip(
                                selected = isSel,
                                onClick = { boostAtaque = b },
                                label = { Text(b, fontSize = 11.sp) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color(0xFFF0F0F2),
                                    selectedContainerColor = Color(0xFFFF6B2B),
                                    labelColor = Color(0xFF18181B),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // Boost Defensa
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Defensa (Defensor)", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF71717A))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        boosts.forEach { b ->
                            val isSel = boostDefensa == b
                            FilterChip(
                                selected = isSel,
                                onClick = { boostDefensa = b },
                                label = { Text(b, fontSize = 11.sp) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color(0xFFF0F0F2),
                                    selectedContainerColor = Color(0xFFFF6B2B),
                                    labelColor = Color(0xFF18181B),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // Golpe Crítico Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Golpe crítico", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF18181B))
                    Switch(
                        checked = esGolpeCritico,
                        onCheckedChange = { esGolpeCritico = it },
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

@Preview(showBackground = true)
@Composable
fun CalculadoraScreenPreview() {
    EVolveTheme {
        CalculadoraScreen()
    }
}
