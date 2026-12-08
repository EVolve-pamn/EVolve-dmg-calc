package com.pamn.evolve.ui.caja

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarPokemonScreen(
    pokemon: PokemonCajaUiItem,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onGuardar: (PokemonCajaUiItem) -> Unit = {}
) {
    var apodo by remember { mutableStateOf(pokemon.apodo) }
    var nivel by remember { mutableStateOf(pokemon.nivel.toString()) }
    var naturaleza by remember { mutableStateOf(pokemon.naturaleza) }
    var habilidad by remember { mutableStateOf(pokemon.habilidad) }
    var movimientos by remember { mutableStateOf(pokemon.movimientos) }

    var editingMoveIndex by remember { mutableStateOf<Int?>(null) }
    var tempMoveName by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFFF5F5F7),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Editar Pokémon",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(48.dp)
                    ) {
                        BackArrowIcon(modifier = Modifier.size(24.dp), tint = Color(0xFF18181B))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF5F5F7))
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Tarjeta superior oscura
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Sprite a la izquierda
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF27272A)),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = pokemon.spriteUrl,
                                contentDescription = pokemon.nombre,
                                modifier = Modifier.size(72.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${pokemon.numeroPokedex} · NIVEL ${nivel.toIntOrNull() ?: pokemon.nivel}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFA1A1AA)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = pokemon.nombre,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pokemon.tipos.forEach { tipo ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(tipo.color)
                                            .padding(horizontal = 10.dp, vertical = 3.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = tipo.nombre,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Sección 'Datos del Pokémon'
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Datos del Pokémon",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B)
                    )

                    OutlinedTextField(
                        value = apodo,
                        onValueChange = { apodo = it },
                        label = { Text("Apodo") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = nivel,
                            onValueChange = { nivel = it },
                            label = { Text("Nivel") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = naturaleza,
                            onValueChange = { naturaleza = it },
                            label = { Text("Naturaleza") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    OutlinedTextField(
                        value = habilidad,
                        onValueChange = { habilidad = it },
                        label = { Text("Habilidad") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Sección 'Movimientos'
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Movimientos",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF18181B)
                        )
                        Text(
                            text = "${movimientos.size} / 4",
                            fontSize = 13.sp,
                            color = Color(0xFF71717A)
                        )
                    }

                    // Cuadrícula 2x2 de tarjetas blancas redondeadas (16.dp)
                    val chunkedMoves = movimientos.chunked(2)
                    chunkedMoves.forEachIndexed { rowIndex, rowMoves ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowMoves.forEachIndexed { colIndex, mov ->
                                val absoluteIndex = rowIndex * 2 + colIndex
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp)
                                        .clickable {
                                            editingMoveIndex = absoluteIndex
                                            tempMoveName = mov.nombre
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(mov.colorTipo)
                                        )
                                        Text(
                                            text = mov.nombre,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF18181B),
                                            maxLines = 1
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

                Spacer(modifier = Modifier.weight(1f))

                // Texto discreto y Botón guardar
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Los cambios se aplican a este Pokémon de tu caja.",
                        fontSize = 12.sp,
                        color = Color(0xFF71717A)
                    )

                    Button(
                        onClick = {
                            val updated = pokemon.copy(
                                apodo = apodo.ifBlank { pokemon.nombre },
                                nivel = nivel.toIntOrNull() ?: pokemon.nivel,
                                naturaleza = naturaleza,
                                habilidad = habilidad,
                                movimientos = movimientos
                            )
                            onGuardar(updated)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .shadow(4.dp, RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B2B)),
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Text(
                            text = "Guardar cambios",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    // Diálogo para editar nombre del movimiento
    if (editingMoveIndex != null) {
        AlertDialog(
            onDismissRequest = { editingMoveIndex = null },
            title = { Text("Editar Movimiento") },
            text = {
                OutlinedTextField(
                    value = tempMoveName,
                    onValueChange = { tempMoveName = it },
                    label = { Text("Nombre del movimiento") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    editingMoveIndex?.let { idx ->
                        val mutableList = movimientos.toMutableList()
                        if (idx < mutableList.size) {
                            mutableList[idx] = mutableList[idx].copy(nombre = tempMoveName)
                            movimientos = mutableList
                        }
                    }
                    editingMoveIndex = null
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingMoveIndex = null }) {
                    Text("Cancelar")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun BackArrowIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        val y = size.height / 2f
        drawLine(
            color = tint,
            start = Offset(size.width * 0.2f, y),
            end = Offset(size.width * 0.8f, y),
            strokeWidth = strokeWidth * 1.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.2f, y),
            end = Offset(size.width * 0.45f, y - size.height * 0.25f),
            strokeWidth = strokeWidth * 1.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.2f, y),
            end = Offset(size.width * 0.45f, y + size.height * 0.25f),
            strokeWidth = strokeWidth * 1.5f,
            cap = StrokeCap.Round
        )
    }
}
