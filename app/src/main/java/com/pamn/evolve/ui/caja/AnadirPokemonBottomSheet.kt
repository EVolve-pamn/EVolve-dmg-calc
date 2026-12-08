package com.pamn.evolve.ui.caja

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnadirPokemonBottomSheet(
    viewModel: CajaViewModel,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF5F5F7),
        modifier = modifier,
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFFD4D4D8))
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cabecera: Título, subtítulo y botón X
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Añadir Pokémon",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B)
                    )
                    Text(
                        text = "Un nuevo compañero para tu caja.",
                        fontSize = 14.sp,
                        color = Color(0xFF71717A)
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    CloseIcon(modifier = Modifier.size(20.dp), tint = Color(0xFF18181B))
                }
            }

            // Barra de búsqueda redondeada tipo píldora
            OutlinedTextField(
                value = uiState.textoBusqueda,
                onValueChange = { viewModel.onTextoBusquedaChanged(it) },
                placeholder = { Text("Buscar Pokémon...", color = Color(0xFFA1A1AA)) },
                leadingIcon = { SearchIcon(modifier = Modifier.size(20.dp), tint = Color(0xFF71717A)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    focusedBorderColor = Color(0xFFE4E4E7),
                    unfocusedBorderColor = Color(0xFFE4E4E7)
                ),
                singleLine = true
            )

            // Sección 'Buscar por'
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Buscar por",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF71717A)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filtros = listOf(
                        FiltroBusqueda.NOMBRE to "Nombre",
                        FiltroBusqueda.TIPO to "Tipo",
                        FiltroBusqueda.HABILIDAD to "Habilidad",
                        FiltroBusqueda.MOVIMIENTO to "Movimiento"
                    )
                    filtros.forEach { (filtro, label) ->
                        val isSelected = uiState.filtroSeleccionado == filtro
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onFiltroSelected(filtro) },
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isSelected) {
                                        CheckIcon(modifier = Modifier.size(14.dp), tint = Color.White)
                                    }
                                    Text(label)
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White,
                                selectedContainerColor = Color(0xFF18181B),
                                labelColor = Color(0xFF18181B),
                                selectedLabelColor = Color.White
                            ),
                            border = if (isSelected) null else FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = false,
                                borderColor = Color(0xFFE4E4E7)
                            )
                        )
                    }
                }

                Text(
                    text = "Prueba «Garchomp», «Agua», «Intimidación»...",
                    fontSize = 12.sp,
                    color = Color(0xFF71717A)
                )
            }

            // Línea divisoria sutil
            HorizontalDivider(color = Color(0xFFE4E4E7), thickness = 1.dp)

            // Cabecera de lista
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pokédex nacional",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF18181B)
                )
                Text(
                    text = "Todas las generaciones",
                    fontSize = 13.sp,
                    color = Color(0xFF71717A)
                )
            }

            // LazyColumn con resultados
            val resultados = viewModel.pokedexFiltrada
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(resultados, key = { it.id }) { especie ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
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
                            // Recuadro gris claro redondeado (14.dp) con sprite
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF0F0F2)),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = especie.spriteUrl,
                                    contentDescription = especie.nombre,
                                    modifier = Modifier.size(44.dp)
                                )
                            }

                            // Nombre, número y chips de tipos
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = especie.nombre,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF18181B)
                                    )
                                    Text(
                                        text = especie.numeroPokedex,
                                        fontSize = 12.sp,
                                        color = Color(0xFF71717A)
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    especie.tipos.forEach { tipo ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(tipo.color)
                                                .padding(horizontal = 8.dp, vertical = 2.dp),
                                            contentAlignment = Alignment.Center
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
                            }

                            // Botón circular negro con icono + blanco (mín. 48.dp táctil)
                            IconButton(
                                onClick = { viewModel.anadirPokemonACaja(especie) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF18181B))
                            ) {
                                PlusIcon(modifier = Modifier.size(20.dp), tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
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
fun CheckIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(size.width * 0.2f, size.height * 0.55f),
            end = Offset(size.width * 0.45f, size.height * 0.75f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.45f, size.height * 0.75f),
            end = Offset(size.width * 0.8f, size.height * 0.3f),
            strokeWidth = strokeWidth,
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
