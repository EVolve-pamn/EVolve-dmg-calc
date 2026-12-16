package com.pamn.evolve.ui.caja

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.pamn.evolve.ui.edit.CloseXMarkIcon
import com.pamn.evolve.ui.edit.CopyIcon
import com.pamn.evolve.ui.tools.DamageCalculator
import com.pamn.evolve.ui.theme.EVolveTheme
import com.pamn.evolve.ui.tools.PokemonEsTranslator
import com.pamn.evolve.ui.tools.PokePasteExporter
import java.util.Locale

@Composable
fun MiCajaScreen(
    modifier: Modifier = Modifier,
    viewModel: CajaViewModel = viewModel(),
    onEditarClick: (PokemonCajaUiItem) -> Unit = {},
    onAnadirClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var pendingDeletePokemonId by remember { mutableStateOf<Int?>(null) }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val reorderController = remember { ReorderDragController() }
    reorderController.onMove = viewModel::reordenarPokemon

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
            // Cabecera superior
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Box",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF18181B)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Tarjeta: Pokémon Seleccionado (plegable con botón Detalles/Ocultar)
            uiState.pokemonSeleccionado?.let { selected ->
                var isPreviewExpanded by remember(selected.id) { mutableStateOf(false) }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SELECTED POKÉMON",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFA1A1AA),
                                letterSpacing = 1.sp
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { isPreviewExpanded = !isPreviewExpanded },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.heightIn(min = 28.dp)
                                ) {
                                    Text(
                                        text = if (isPreviewExpanded) "Hide" else "Details",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFF6B2B)
                                    )
                                }
                                Text(
                                    text = selected.numeroPokedex,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFA1A1AA)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF27272A)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected.battleFrontSpriteUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = selected.battleFrontSpriteUrl,
                                        contentDescription = selected.nombre,
                                        modifier = Modifier.size(80.dp)
                                    )
                                } else {
                                    ShowdownPokemonIcon(selected.showdownIconIndex, selected.nombre, Modifier.size(80.dp))
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (selected.apodo.isNotBlank()) selected.apodo else selected.nombre,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Lv. ${selected.nivel} · ${selected.genero}",
                                    fontSize = 13.sp,
                                    color = Color(0xFFA1A1AA)
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    selected.tipos.forEach { tipo ->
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

                        // Bloque desplegable con animación suave para movimientos y estadísticas
                        AnimatedVisibility(visible = isPreviewExpanded) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Spacer(modifier = Modifier.height(4.dp))

                                // Los 4 movimientos en cuadrícula 2x2
                                val movesChunks = selected.movimientos.take(4).chunked(2)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    movesChunks.forEach { rowMoves ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            rowMoves.forEach { mov ->
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0xFF27272A))
                                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                                    contentAlignment = Alignment.Center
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
                                                            text = PokemonEsTranslator.traducirMovimiento(mov.nombre),
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White,
                                                            maxLines = 1,
                                                            textAlign = TextAlign.Center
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

                                // Las 6 estadísticas finales calculadas en una única fila horizontal
                                val calculatedStats = DamageCalculator.calculateStats(
                                    baseStats = mapOf("hp" to 80, "attack" to 80, "defense" to 80, "special-attack" to 80, "special-defense" to 80, "speed" to 80),
                                    level = selected.nivel,
                                    ivs = selected.ivs,
                                    evs = selected.evs,
                                    nature = null,
                                    item = selected.item
                                )
                                val statItems = listOf(
                                    "HP" to calculatedStats.hp,
                                    "ATK" to calculatedStats.atk,
                                    "DEF" to calculatedStats.def,
                                    "SPA" to calculatedStats.spa,
                                    "SPD" to calculatedStats.spd,
                                    "SPE" to calculatedStats.spe
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    statItems.forEach { (label, value) ->
                                        Card(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF27272A)),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp, horizontal = 2.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(1.dp)
                                            ) {
                                                Text(
                                                    text = label,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFA1A1AA)
                                                )
                                                Text(
                                                    text = value.toString(),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val selectedIndex = uiState.pokemonList.indexOfFirst { it.id == selected.id }
                            val counterFormatted = if (selectedIndex >= 0) {
                                String.format(Locale.US, "%02d / %02d", selectedIndex + 1, uiState.contador)
                            } else {
                                String.format(Locale.US, "01 / %02d", uiState.contador)
                            }

                            Text(
                                text = counterFormatted,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFA1A1AA)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        val text = PokePasteExporter.exportPokemon(selected)
                                        clipboardManager.setText(AnnotatedString(text))
                                        Toast.makeText(context, "PokePaste copied to clipboard", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF27272A))
                                ) {
                                    CopyIcon(modifier = Modifier.size(18.dp), tint = Color.White)
                                }

                                IconButton(
                                    onClick = { pendingDeletePokemonId = selected.id },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF27272A))
                                ) {
                                    CloseXMarkIcon(
                                        modifier = Modifier.size(18.dp),
                                        tint = Color(0xFFE53935)
                                    )
                                }

                                Button(
                                    onClick = { onEditarClick(selected) },
                                    modifier = Modifier.heightIn(min = 40.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    EditIcon(modifier = Modifier.size(16.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Edit",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Cabecera sección inferior: "Your Pokémon"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Pokémon",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF18181B)
                )
                Text(
                    text = "${uiState.contador} Pokémon · No limit",
                    fontSize = 13.sp,
                    color = Color(0xFF71717A)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Rejilla inferior (LazyVerticalGrid) con sprite de caja intacto
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                items(uiState.pokemonList, key = { it.id }) { item ->
                    val isSelected = item.id == uiState.pokemonSeleccionado?.id
                    Box(
                        modifier = Modifier
                            .animateItem()
                            .aspectRatio(1f)
                            .heightIn(min = 48.dp)
                            .then(reorderController.modifierFor(item.id))
                            .alpha(if (reorderController.draggedId == item.id) 0.35f else 1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) Color(0xFF09090B) else Color.White)
                            .clickable { viewModel.seleccionarPokemon(item.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        ShowdownPokemonIcon(
                            item.showdownIconIndex,
                            item.nombre,
                            Modifier.size(44.dp).alpha(if (reorderController.draggedId == item.id) 0f else 1f)
                        )
                    }
                }
            }
        }

        // Acción flotante: Botón píldora naranja "+ Añadir Pokémon"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = onAnadirClick,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .shadow(8.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B2B)),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                PlusIcon(modifier = Modifier.size(20.dp), tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add Pokémon",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        if (uiState.isPokePasteModalOpen) {
            var pokePasteInput by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { viewModel.setPokePasteModalOpen(false) },
                title = {
                    Text(
                        text = "Import PokePaste / Showdown",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B)
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Paste your team or Pokémon in PokePaste / Showdown format below:",
                            fontSize = 13.sp,
                            color = Color(0xFF71717A)
                        )
                        OutlinedTextField(
                            value = pokePasteInput,
                            onValueChange = { pokePasteInput = it },
                            placeholder = {
                                Text(
                                    "Garchomp @ Life Orb\nAbility: Rough Skin\nEVs: 252 Atk / 4 SpD / 252 Spe\nJolly Nature\n- Earthquake\n- Dragon Claw\n- Stone Edge\n- Swords Dance",
                                    fontSize = 11.sp,
                                    color = Color(0xFFA1A1AA)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            maxLines = 10,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.importarPokePaste(pokePasteInput)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                    ) {
                        Text("Import", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.setPokePasteModalOpen(false) }) {
                        Text("Cancel", color = Color(0xFF71717A))
                    }
                }
            )
        }

        uiState.pokePasteResultText?.let { resultText ->
            AlertDialog(
                onDismissRequest = { viewModel.setPokePasteModalOpen(false) },
                title = {
                    Text(
                        text = "Import Result",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B)
                    )
                },
                text = {
                    Text(
                        text = resultText,
                        fontSize = 14.sp,
                        color = Color(0xFF18181B)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.setPokePasteModalOpen(false) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18181B))
                    ) {
                        Text("OK")
                    }
                }
            )
        }

        if (pendingDeletePokemonId != null) {
            val idToDelete = pendingDeletePokemonId!!
            AlertDialog(
                onDismissRequest = { pendingDeletePokemonId = null },
                title = { Text("Delete Pokémon?", fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to delete this Pokémon from your box? This action cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.eliminarPokemon(idToDelete)
                            pendingDeletePokemonId = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDeletePokemonId = null }) {
                        Text("Cancel", color = Color(0xFF71717A))
                    }
                }
            )
        }
        DraggedPokemonOverlay(
            controller = reorderController,
            pokemon = uiState.pokemonList.firstOrNull { it.id == reorderController.draggedId }
        )
    }
}

@Composable
fun EditIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(size.width * 0.2f, size.height * 0.8f),
            end = Offset(size.width * 0.8f, size.height * 0.2f),
            strokeWidth = strokeWidth * 1.5f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun PlusIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(size.width * 0.5f, size.height * 0.2f),
            end = Offset(size.width * 0.5f, size.height * 0.8f),
            strokeWidth = strokeWidth * 1.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.2f, size.height * 0.5f),
            end = Offset(size.width * 0.8f, size.height * 0.5f),
            strokeWidth = strokeWidth * 1.5f,
            cap = StrokeCap.Round
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MiCajaScreenPreview() {
    EVolveTheme {
        MiCajaScreen()
    }
}
