package com.pamn.evolve.ui.edit

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.pamn.evolve.data.NatureEntry
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.caja.PokemonCajaUiItem
import com.pamn.evolve.ui.caja.parsePokemonTipo
import com.pamn.evolve.ui.tools.PokemonEsTranslator
import com.pamn.evolve.ui.tools.DamageCalculator
import com.pamn.evolve.ui.tools.PokePasteExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarPokemonScreen(
    pokemon: PokemonCajaUiItem,
    modifier: Modifier = Modifier,
    userRepository: UserDataRepository? = null,
    catalogRepository: CatalogRoomRepository? = null,
    viewModel: EditarPokemonViewModel = viewModel(
        factory = if (userRepository != null && catalogRepository != null) {
            EditarPokemonViewModel.provideFactory(userRepository, catalogRepository)
        } else {
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = EditarPokemonViewModel() as T
            }
        }
    ),
    onBack: () -> Unit = {},
    onGuardar: (PokemonCajaUiItem) -> Unit = {}
) {
    BackHandler(enabled = true) {
        onBack()
    }

    LaunchedEffect(pokemon.id) {
        viewModel.inicializar(pokemon)
    }

    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    if (uiState.isLoading || uiState.species == null || uiState.catalogMoves.isEmpty()) {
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

    val calculatedStats = uiState.calculatedStats
    val totalEvs = uiState.totalEvs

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
                actions = {
                    IconButton(
                        onClick = {
                            val text = PokePasteExporter.exportPokemon(pokemon)
                            clipboardManager.setText(AnnotatedString(text))
                            Toast.makeText(context, "PokePaste copiado al portapapeles", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        CopyIcon(modifier = Modifier.size(20.dp), tint = Color(0xFF18181B))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF5F5F7))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // SECCIÓN 1 - Cabecera: Sprite, Apodo, Nivel, Género
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF18181B))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                                text = "${pokemon.numeroPokedex} · NIVEL ${uiState.levelInt}",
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

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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

                    val statSummaryItems = listOf(
                        "PS" to calculatedStats.hp,
                        "ATQ" to calculatedStats.atk,
                        "DEF" to calculatedStats.def,
                        "SPA" to calculatedStats.spa,
                        "SPD" to calculatedStats.spd,
                        "SPE" to calculatedStats.spe
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        statSummaryItems.forEach { (label, value) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF27272A))
                                    .padding(vertical = 6.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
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

            // Datos básicos: Apodo, Nivel y Selector de Género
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Información básica",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B)
                    )

                    OutlinedTextField(
                        value = uiState.apodo,
                        onValueChange = { viewModel.actualizarMote(it) },
                        label = { Text("Apodo") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = uiState.nivelStr,
                            onValueChange = { viewModel.actualizarNivelStr(it) },
                            label = { Text("Nivel (1-100)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Selector de Género
                    val possibleGenders = uiState.species?.possibleGenders ?: listOf("Male", "Female")
                    val availableGenderChips = mutableListOf<Pair<String, String>>()
                    if (possibleGenders.any { it.equals("Male", ignoreCase = true) || it.equals("Macho", ignoreCase = true) }) {
                        availableGenderChips.add("Macho" to "Macho")
                    }
                    if (possibleGenders.any { it.equals("Female", ignoreCase = true) || it.equals("Hembra", ignoreCase = true) }) {
                        availableGenderChips.add("Hembra" to "Hembra")
                    }
                    if (possibleGenders.any { it.equals("Genderless", ignoreCase = true) || it.equals("NoGender", ignoreCase = true) || it.equals("Sin género", ignoreCase = true) }) {
                        availableGenderChips.add("Sin género" to "Sin género")
                    }
                    if (availableGenderChips.isEmpty()) {
                        availableGenderChips.add("Macho" to "Macho")
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Género",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF71717A)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            availableGenderChips.forEach { (label, value) ->
                                val isSelected = uiState.genero.equals(value, ignoreCase = true)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { viewModel.actualizarGenero(value) },
                                    label = { Text(label, fontSize = 12.sp) },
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

            // SECCIÓN 2 - Movimientos (4 slots fijos activos)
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Movimientos equipados",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF18181B)
                        )
                        Text(
                            text = "4 / 4",
                            fontSize = 13.sp,
                            color = Color(0xFF71717A)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (slotIndex in 0 until 4) {
                            val moveId = uiState.equippedMoveIds.getOrNull(slotIndex)
                            val moveEntry = if (moveId != null) uiState.catalogMoves.find { it.id == moveId } else null

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        viewModel.setActiveMoveSlotIndex(slotIndex)
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (moveEntry != null) Color(0xFFF8F9FA) else Color(0xFFF0F0F2)
                                ),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (moveEntry != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(parsePokemonTipo(moveEntry.type).color)
                                            )
                                            Text(
                                                text = PokemonEsTranslator.traducirMovimiento(moveEntry.name),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF18181B)
                                            )
                                        }
                                        Text(
                                            text = "${moveEntry.type.uppercase()} · Pot. ${moveEntry.power ?: 0}",
                                            fontSize = 12.sp,
                                            color = Color(0xFF71717A)
                                        )
                                    } else {
                                        Text(
                                            text = "+ Cambiar ataque Slot ${slotIndex + 1}",
                                            fontSize = 13.sp,
                                            color = Color(0xFF71717A),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECCIÓN 3 - Datos competitivos con mini-desplegables
            key(pokemon.id, uiState.species?.id) {
                val speciesAbilityNames = uiState.species?.abilities ?: listOf(uiState.habilidad)
                val availableAbilities = if (speciesAbilityNames.isNotEmpty()) {
                    uiState.catalogAbilities.filter { ab -> speciesAbilityNames.any { it.equals(ab.name, ignoreCase = true) } }
                } else {
                    uiState.catalogAbilities
                }
                val abilityDisplayNames = if (availableAbilities.isNotEmpty()) {
                    availableAbilities.map { it.name }
                } else if (speciesAbilityNames.isNotEmpty()) {
                    speciesAbilityNames
                } else {
                    listOf(uiState.habilidad)
                }

                val selectedNatureObj = uiState.catalogNatures.find { it.name.equals(uiState.naturaleza, ignoreCase = true) }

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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Datos competitivos",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF18181B)
                        )

                        // 1. Mini-desplegable Habilidad
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = PokemonEsTranslator.traducirHabilidad(uiState.habilidad),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Habilidad") },
                                trailingIcon = { Text("v", fontWeight = FontWeight.Bold, color = Color(0xFF71717A)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.setAbilityDropdownExpanded(true) },
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = Color(0xFF18181B),
                                    disabledBorderColor = Color(0xFFE4E4E7),
                                    disabledLabelColor = Color(0xFF71717A)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { viewModel.setAbilityDropdownExpanded(true) }
                            )
                            DropdownMenu(
                                expanded = uiState.isAbilityDropdownExpanded,
                                onDismissRequest = { viewModel.setAbilityDropdownExpanded(false) }
                            ) {
                                abilityDisplayNames.forEach { abName ->
                                    DropdownMenuItem(
                                        text = { Text(PokemonEsTranslator.traducirHabilidad(abName)) },
                                        onClick = {
                                            viewModel.actualizarHabilidad(abName)
                                            viewModel.setAbilityDropdownExpanded(false)
                                        }
                                    )
                                }
                            }
                        }

                        // 2. Mini-desplegable Naturaleza
                        Box(modifier = Modifier.fillMaxWidth()) {
                            fun formatNatureDisplay(nature: NatureEntry?): String {
                                val translatedName = PokemonEsTranslator.traducirNaturaleza(nature?.name ?: uiState.naturaleza)
                                if (nature == null) return translatedName
                                val inc = formatStatShort(nature.increasedStat)
                                val dec = formatStatShort(nature.decreasedStat)
                                return if (inc != null && dec != null && inc != dec) {
                                    "$translatedName (+$inc, -$dec)"
                                } else {
                                    "$translatedName (Neutra)"
                                }
                            }

                            val currentNatureDisplay = formatNatureDisplay(selectedNatureObj)

                            OutlinedTextField(
                                value = currentNatureDisplay,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Naturaleza") },
                                trailingIcon = { Text("v", fontWeight = FontWeight.Bold, color = Color(0xFF71717A)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.setNatureDropdownExpanded(true) },
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = Color(0xFF18181B),
                                    disabledBorderColor = Color(0xFFE4E4E7),
                                    disabledLabelColor = Color(0xFF71717A)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { viewModel.setNatureDropdownExpanded(true) }
                            )
                            DropdownMenu(
                                expanded = uiState.isNatureDropdownExpanded,
                                onDismissRequest = { viewModel.setNatureDropdownExpanded(false) }
                            ) {
                                val naturesListToDisplay = if (uiState.catalogNatures.isNotEmpty()) uiState.catalogNatures else listOf(
                                    NatureEntry(1, "Firme", "attack", "special-attack"),
                                    NatureEntry(2, "Modesta", "special-attack", "attack"),
                                    NatureEntry(3, "Alegre", "speed", "special-attack"),
                                    NatureEntry(4, "Miedosa", "speed", "attack"),
                                    NatureEntry(5, "Rara", null, null)
                                )
                                naturesListToDisplay.forEach { nat ->
                                    DropdownMenuItem(
                                        text = { Text(formatNatureDisplay(nat)) },
                                        onClick = {
                                            viewModel.actualizarNaturaleza(nat.name)
                                            viewModel.setNatureDropdownExpanded(false)
                                        }
                                    )
                                }
                            }
                        }

                        // 3. Mini-desplegable Objeto equipado
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = PokemonEsTranslator.traducirObjeto(uiState.objeto),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Objeto equipado") },
                                trailingIcon = { Text("v", fontWeight = FontWeight.Bold, color = Color(0xFF71717A)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.setItemDropdownExpanded(true) },
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = Color(0xFF18181B),
                                    disabledBorderColor = Color(0xFFE4E4E7),
                                    disabledLabelColor = Color(0xFF71717A)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { viewModel.setItemDropdownExpanded(true) }
                            )
                            DropdownMenu(
                                expanded = uiState.isItemDropdownExpanded,
                                onDismissRequest = { viewModel.setItemDropdownExpanded(false) }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Sin objeto") },
                                    onClick = {
                                        viewModel.actualizarObjeto(null)
                                        viewModel.setItemDropdownExpanded(false)
                                    }
                                )
                                val validItemSlugs = setOf("choice-band", "choice-specs", "choice-scarf", "life-orb", "expert-belt", "assault-vest")
                                val filteredItems = uiState.catalogItems.filter { itemEntry ->
                                    DamageCalculator.normalize(itemEntry.name) in validItemSlugs
                                }
                                filteredItems.forEach { itemEntry ->
                                    DropdownMenuItem(
                                        text = { Text(PokemonEsTranslator.traducirObjeto(itemEntry.name)) },
                                        onClick = {
                                            viewModel.actualizarObjeto(itemEntry.name)
                                            viewModel.setItemDropdownExpanded(false)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // SECCIÓN 4 - Estadísticas reales y editor de EVs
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Estadísticas reales (EVs)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF18181B)
                        )
                        Text(
                            text = "$totalEvs / 510 EVs",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (totalEvs > 510) Color.Red else Color(0xFFFF6B2B)
                        )
                    }

                    LinearProgressIndicator(
                        progress = { (totalEvs / 510.0f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (totalEvs > 510) Color.Red else Color(0xFFFF6B2B),
                        trackColor = Color(0xFFF0F0F2)
                    )

                    EvStatRow(label = "PS", statValue = calculatedStats.hp, currentEv = uiState.evs.hp, onEvChange = { viewModel.actualizarEv("hp", it) })
                    EvStatRow(label = "Ataque", statValue = calculatedStats.atk, currentEv = uiState.evs.atk, onEvChange = { viewModel.actualizarEv("atk", it) })
                    EvStatRow(label = "Defensa", statValue = calculatedStats.def, currentEv = uiState.evs.def, onEvChange = { viewModel.actualizarEv("def", it) })
                    EvStatRow(label = "Atq. Esp", statValue = calculatedStats.spa, currentEv = uiState.evs.spa, onEvChange = { viewModel.actualizarEv("spa", it) })
                    EvStatRow(label = "Def. Esp", statValue = calculatedStats.spd, currentEv = uiState.evs.spd, onEvChange = { viewModel.actualizarEv("spd", it) })
                    EvStatRow(label = "Velocidad", statValue = calculatedStats.spe, currentEv = uiState.evs.spe, onEvChange = { viewModel.actualizarEv("spe", it) })
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón Guardar Cambios
            Button(
                onClick = {
                    viewModel.guardarCambios { updatedUiItem ->
                        onGuardar(updatedUiItem)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Text(
                    text = "Guardar cambios",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }

    // Modal Bottom Sheet para Seleccionar Movimiento para un Slot
    if (uiState.activeMoveSlotIndex != null) {
        val slotIndex = uiState.activeMoveSlotIndex!!

        val speciesMoveNames = uiState.species?.moves ?: emptyList()
        val availableMovesForSpecies = if (speciesMoveNames.isNotEmpty()) {
            uiState.catalogMoves.filter { move -> speciesMoveNames.any { it.equals(move.name, ignoreCase = true) } }
        } else {
            uiState.catalogMoves
        }

        val candidateMoves = availableMovesForSpecies.filter { move ->
            val isEquippedOtherSlot = uiState.equippedMoveIds.mapIndexedNotNull { idx, id ->
                if (idx != slotIndex) id else null
            }.contains(move.id)
            !isEquippedOtherSlot
        }.filter { move ->
            if (uiState.moveSearchQuery.isBlank()) true
            else move.name.contains(uiState.moveSearchQuery, ignoreCase = true) || move.type.contains(uiState.moveSearchQuery, ignoreCase = true)
        }

        ModalBottomSheet(
            onDismissRequest = { viewModel.setActiveMoveSlotIndex(null) },
            containerColor = Color(0xFFF5F5F7)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.75f)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Seleccionar Movimiento (Slot ${slotIndex + 1})",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B)
                    )
                }

                OutlinedTextField(
                    value = uiState.moveSearchQuery,
                    onValueChange = { viewModel.setMoveSearchQuery(it) },
                    placeholder = { Text("Buscar movimiento...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                if (candidateMoves.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No se encontraron movimientos disponibles para esta especie.",
                            color = Color(0xFF71717A)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(candidateMoves, key = { it.id }) { moveEntry ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        viewModel.actualizarMovimiento(slotIndex, moveEntry.id)
                                        viewModel.setActiveMoveSlotIndex(null)
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(parsePokemonTipo(moveEntry.type).color)
                                        )
                                        Text(
                                            text = PokemonEsTranslator.traducirMovimiento(moveEntry.name),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF18181B)
                                        )
                                    }

                                    Text(
                                        text = "${moveEntry.type.uppercase()} · ${if (moveEntry.damageCategory.equals("physical", ignoreCase = true)) "Físico" else if (moveEntry.damageCategory.equals("special", ignoreCase = true)) "Especial" else "Estado"} · Pot. ${moveEntry.power ?: 0}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF71717A)
                                    )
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
fun EvStatRow(
    label: String,
    statValue: Int,
    currentEv: Int,
    onEvChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label: $statValue",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF18181B)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "EVs: $currentEv",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF71717A)
                )

                FilterChip(
                    selected = false,
                    onClick = { onEvChange(0) },
                    label = { Text("0", fontSize = 10.sp) },
                    shape = RoundedCornerShape(10.dp),
                    colors = FilterChipDefaults.filterChipColors(containerColor = Color(0xFFF0F0F2))
                )
                FilterChip(
                    selected = false,
                    onClick = { onEvChange(currentEv + 4) },
                    label = { Text("+4", fontSize = 10.sp) },
                    shape = RoundedCornerShape(10.dp),
                    colors = FilterChipDefaults.filterChipColors(containerColor = Color(0xFFF0F0F2))
                )
                FilterChip(
                    selected = false,
                    onClick = { onEvChange(252) },
                    label = { Text("252", fontSize = 10.sp) },
                    shape = RoundedCornerShape(10.dp),
                    colors = FilterChipDefaults.filterChipColors(containerColor = Color(0xFFF0F0F2))
                )
            }
        }

        Slider(
            value = currentEv.toFloat(),
            onValueChange = { onEvChange(it.toInt()) },
            valueRange = 0f..252f,
            steps = 62,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFFFF6B2B),
                activeTrackColor = Color(0xFFFF6B2B),
                inactiveTrackColor = Color(0xFFE4E4E7)
            )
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

@Composable
fun CopyIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.8.dp.toPx()
        val cornerRadius = 2.dp.toPx()
        val frontLeft = size.width * 0.28f
        val frontTop = size.height * 0.30f
        val rectWidth = size.width * 0.52f
        val rectHeight = size.height * 0.58f

        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.14f, size.height * 0.12f),
            size = Size(rectWidth, rectHeight),
            cornerRadius = CornerRadius(cornerRadius),
            style = Stroke(strokeWidth)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(frontLeft, frontTop),
            size = Size(rectWidth, rectHeight),
            cornerRadius = CornerRadius(cornerRadius),
            style = Stroke(strokeWidth)
        )
    }
}

@Composable
fun CloseXMarkIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val inset = size.minDimension * 0.22f
        val strokeWidth = 2.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(inset, inset),
            end = Offset(size.width - inset, size.height - inset),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width - inset, inset),
            end = Offset(inset, size.height - inset),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

fun formatStatShort(statKey: String?): String? = when (statKey?.lowercase()) {
    "hp", "ps" -> "PS"
    "attack", "atq", "atk" -> "Atq"
    "defense", "def" -> "Def"
    "special-attack", "spa", "spatk" -> "SpA"
    "special-defense", "spd", "spdef" -> "SpD"
    "speed", "spe", "vel" -> "Vel"
    else -> null
}
