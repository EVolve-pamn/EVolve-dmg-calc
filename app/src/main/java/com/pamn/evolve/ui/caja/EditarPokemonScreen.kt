package com.pamn.evolve.ui.caja

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.pamn.evolve.data.AbilityEntry
import com.pamn.evolve.data.HeldItemEntry
import com.pamn.evolve.data.MoveEntry
import com.pamn.evolve.data.NatureEntry
import com.pamn.evolve.data.PokemonSpecies
import com.pamn.evolve.data.local.user.entity.PokemonEntity
import com.pamn.evolve.data.model.Gender
import com.pamn.evolve.data.model.Stats
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.calculadora.DamageCalculator
import com.pamn.evolve.ui.theme.EVolveTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarPokemonScreen(
    pokemon: PokemonCajaUiItem,
    modifier: Modifier = Modifier,
    userRepository: UserDataRepository? = null,
    catalogRepository: CatalogRoomRepository? = null,
    onBack: () -> Unit = {},
    onGuardar: (PokemonCajaUiItem) -> Unit = {}
) {
    BackHandler(enabled = true) {
        onBack()
    }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var apodo by remember { mutableStateOf(pokemon.apodo) }
    var nivelStr by remember { mutableStateOf(pokemon.nivel.toString()) }
    val levelInt = (nivelStr.toIntOrNull() ?: pokemon.nivel).coerceIn(1, 100)

    // Catalog caches from Room
    var species by remember { mutableStateOf<PokemonSpecies?>(null) }
    var catalogMoves by remember { mutableStateOf<List<MoveEntry>>(emptyList()) }
    var catalogAbilities by remember { mutableStateOf<List<AbilityEntry>>(emptyList()) }
    var catalogNatures by remember { mutableStateOf<List<NatureEntry>>(emptyList()) }
    var catalogItems by remember { mutableStateOf<List<HeldItemEntry>>(emptyList()) }

    // Competitive selections
    var selectedGender by remember { mutableStateOf(pokemon.genero) }
    var selectedAbilityName by remember { mutableStateOf(pokemon.habilidad) }
    var selectedNatureName by remember { mutableStateOf(pokemon.naturaleza) }
    var selectedItemName by remember { mutableStateOf(pokemon.item ?: "Sin objeto") }

    // Equipped moves (list of move IDs, fixed 4 slots)
    var equippedMoveIds by remember { mutableStateOf(pokemon.moveIds.distinct().take(4)) }

    // EVs state
    var evHp by remember { mutableIntStateOf(pokemon.evs.hp.coerceIn(0, 252)) }
    var evAtk by remember { mutableIntStateOf(pokemon.evs.atk.coerceIn(0, 252)) }
    var evDef by remember { mutableIntStateOf(pokemon.evs.def.coerceIn(0, 252)) }
    var evSpa by remember { mutableIntStateOf(pokemon.evs.spa.coerceIn(0, 252)) }
    var evSpd by remember { mutableIntStateOf(pokemon.evs.spd.coerceIn(0, 252)) }
    var evSpe by remember { mutableIntStateOf(pokemon.evs.spe.coerceIn(0, 252)) }

    // Dropdown expanded states
    var isAbilityDropdownExpanded by remember { mutableStateOf(false) }
    var isNatureDropdownExpanded by remember { mutableStateOf(false) }
    var isItemDropdownExpanded by remember { mutableStateOf(false) }

    // Move picker sheet
    var activeMoveSlotIndex by remember { mutableStateOf<Int?>(null) }
    var moveSearchQuery by remember { mutableStateOf("") }

    // Collect catalog data & saved Room data for this pokemon
    LaunchedEffect(pokemon.id) {
        if (catalogRepository != null) {
            combine(
                catalogRepository.observeSpecies(),
                catalogRepository.observeMoves(),
                catalogRepository.observeAbilities(),
                catalogRepository.observeNatures(),
                catalogRepository.observeItems()
            ) { speciesList, movesList, abilitiesList, naturesList, itemsList ->
                val foundSpecies = speciesList.find { it.id == pokemon.speciesId }
                species = foundSpecies
                catalogMoves = movesList
                catalogAbilities = abilitiesList
                catalogNatures = naturesList
                catalogItems = itemsList

                if (userRepository != null) {
                    val editData = userRepository.getPokemonForEdit(pokemon.id)
                    if (editData != null) {
                        val savedAbilityName = abilitiesList.find { it.id == editData.pokemon.abilityId }?.name
                        if (savedAbilityName != null) {
                            selectedAbilityName = savedAbilityName
                        }
                        if (editData.moveIds.isNotEmpty()) {
                            equippedMoveIds = editData.moveIds.distinct().take(4)
                        }
                    }
                }

                if (equippedMoveIds.isEmpty()) {
                    val resolvedIds = pokemon.movimientos.mapNotNull { uiMove ->
                        movesList.find { it.name.equals(uiMove.nombre, ignoreCase = true) }?.id
                    }.distinct().take(4)
                    if (resolvedIds.isNotEmpty()) {
                        equippedMoveIds = resolvedIds
                    }
                }

                // Ensure 4 move slots are filled with species learnset if < 4
                if (equippedMoveIds.size < 4 && foundSpecies != null) {
                    val learnsetMoveIds = foundSpecies.moves.mapNotNull { moveName ->
                        movesList.find { it.name.equals(moveName, ignoreCase = true) }?.id
                    }.filter { it !in equippedMoveIds }
                    equippedMoveIds = (equippedMoveIds + learnsetMoveIds).distinct().take(4)
                }
            }.collect {}
        }
    }

    val totalEvs = evHp + evAtk + evDef + evSpa + evSpd + evSpe

    fun updateEv(currentValue: Int, newValue: Int): Int {
        val totalOthers = totalEvs - currentValue
        val maxAllowedForThisStat = minOf(252, 510 - totalOthers)
        return newValue.coerceIn(0, maxAllowedForThisStat)
    }

    val selectedNatureObj = catalogNatures.find { it.name.equals(selectedNatureName, ignoreCase = true) }
    val baseStatsMap = species?.baseStats ?: mapOf("hp" to 80, "attack" to 80, "defense" to 80, "special-attack" to 80, "special-defense" to 80, "speed" to 80)
    val calculatedStats = DamageCalculator.calculateStats(
        baseStats = baseStatsMap,
        level = levelInt,
        ivs = pokemon.ivs,
        evs = Stats(evHp, evAtk, evDef, evSpa, evSpd, evSpe),
        nature = selectedNatureObj
    )

    if (species == null || catalogMoves.isEmpty()) {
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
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
                            text = "${pokemon.numeroPokedex} · NIVEL $levelInt",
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
                        value = apodo,
                        onValueChange = { apodo = it },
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
                            value = nivelStr,
                            onValueChange = { nivelStr = it },
                            label = { Text("Nivel (1-100)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Selector de Género
                    val possibleGenders = species?.possibleGenders ?: listOf("Male", "Female")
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
                                val isSelected = selectedGender.equals(value, ignoreCase = true)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedGender = value },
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
                            val moveId = equippedMoveIds.getOrNull(slotIndex)
                            val moveEntry = if (moveId != null) catalogMoves.find { it.id == moveId } else null

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        activeMoveSlotIndex = slotIndex
                                        moveSearchQuery = ""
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
                                                text = moveEntry.name.replaceFirstChar { it.uppercase() },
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
            key(pokemon.id, species?.id) {
                val speciesAbilityNames = species?.abilities ?: listOf(selectedAbilityName)
                val availableAbilities = if (speciesAbilityNames.isNotEmpty()) {
                    catalogAbilities.filter { ab -> speciesAbilityNames.any { it.equals(ab.name, ignoreCase = true) } }
                } else {
                    catalogAbilities
                }
                val abilityDisplayNames = if (availableAbilities.isNotEmpty()) {
                    availableAbilities.map { it.name }
                } else if (speciesAbilityNames.isNotEmpty()) {
                    speciesAbilityNames
                } else {
                    listOf(selectedAbilityName)
                }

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

                        // 1. Mini-desplegable Habilidad de la especie real
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedAbilityName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Habilidad") },
                                trailingIcon = { Text("v", fontWeight = FontWeight.Bold, color = Color(0xFF71717A)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isAbilityDropdownExpanded = true },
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
                                    .clickable { isAbilityDropdownExpanded = true }
                            )
                            DropdownMenu(
                                expanded = isAbilityDropdownExpanded,
                                onDismissRequest = { isAbilityDropdownExpanded = false }
                            ) {
                                abilityDisplayNames.forEach { abName ->
                                    DropdownMenuItem(
                                        text = { Text(abName) },
                                        onClick = {
                                            selectedAbilityName = abName
                                            isAbilityDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // 2. Mini-desplegable Naturaleza
                        Box(modifier = Modifier.fillMaxWidth()) {
                            fun formatNatureDisplay(nature: NatureEntry?): String {
                                if (nature == null) return selectedNatureName
                                val inc = formatStatShort(nature.increasedStat)
                                val dec = formatStatShort(nature.decreasedStat)
                                return if (inc != null && dec != null && inc != dec) {
                                    "${nature.name} (+$inc, -$dec)"
                                } else {
                                    "${nature.name} (Neutra)"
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
                                    .clickable { isNatureDropdownExpanded = true },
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
                                    .clickable { isNatureDropdownExpanded = true }
                            )
                            DropdownMenu(
                                expanded = isNatureDropdownExpanded,
                                onDismissRequest = { isNatureDropdownExpanded = false }
                            ) {
                                val naturesListToDisplay = if (catalogNatures.isNotEmpty()) catalogNatures else listOf(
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
                                            selectedNatureName = nat.name
                                            isNatureDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // 3. Mini-desplegable Objeto equipado
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedItemName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Objeto equipado") },
                                trailingIcon = { Text("v", fontWeight = FontWeight.Bold, color = Color(0xFF71717A)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isItemDropdownExpanded = true },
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
                                    .clickable { isItemDropdownExpanded = true }
                            )
                            DropdownMenu(
                                expanded = isItemDropdownExpanded,
                                onDismissRequest = { isItemDropdownExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Sin objeto") },
                                    onClick = {
                                        selectedItemName = "Sin objeto"
                                        isItemDropdownExpanded = false
                                    }
                                )
                                val validItemSlugs = setOf("choice-band", "choice-specs", "choice-scarf", "life-orb", "expert-belt", "assault-vest")
                                val filteredItems = catalogItems.filter { itemEntry ->
                                    DamageCalculator.normalize(itemEntry.name) in validItemSlugs
                                }
                                filteredItems.forEach { itemEntry ->
                                    DropdownMenuItem(
                                        text = { Text(PokePasteExporter.formatTitle(itemEntry.name)) },
                                        onClick = {
                                            selectedItemName = itemEntry.name
                                            isItemDropdownExpanded = false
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

                    EvStatRow(label = "PS", statValue = calculatedStats.hp, currentEv = evHp, onEvChange = { evHp = updateEv(evHp, it) })
                    EvStatRow(label = "Ataque", statValue = calculatedStats.atk, currentEv = evAtk, onEvChange = { evAtk = updateEv(evAtk, it) })
                    EvStatRow(label = "Defensa", statValue = calculatedStats.def, currentEv = evDef, onEvChange = { evDef = updateEv(evDef, it) })
                    EvStatRow(label = "Atq. Esp", statValue = calculatedStats.spa, currentEv = evSpa, onEvChange = { evSpa = updateEv(evSpa, it) })
                    EvStatRow(label = "Def. Esp", statValue = calculatedStats.spd, currentEv = evSpd, onEvChange = { evSpd = updateEv(evSpd, it) })
                    EvStatRow(label = "Velocidad", statValue = calculatedStats.spe, currentEv = evSpe, onEvChange = { evSpe = updateEv(evSpe, it) })
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón Guardar Cambios
            Button(
                onClick = {
                    val finalGender = when {
                        selectedGender.equals("Macho", ignoreCase = true) || selectedGender.equals("Male", ignoreCase = true) -> Gender.Male
                        selectedGender.equals("Hembra", ignoreCase = true) || selectedGender.equals("Female", ignoreCase = true) -> Gender.Female
                        else -> Gender.NoGender
                    }

                    val finalNatureId = catalogNatures.find { it.name.equals(selectedNatureName, ignoreCase = true) }?.id ?: pokemon.natureId
                    val finalAbilityId = catalogAbilities.find { it.name.equals(selectedAbilityName, ignoreCase = true) }?.id ?: pokemon.abilityId
                    val finalItemId = if (selectedItemName != "Sin objeto") catalogItems.find { it.name.equals(selectedItemName, ignoreCase = true) }?.id else null

                    val validMoveIds = equippedMoveIds.distinct().take(4).ifEmpty {
                        pokemon.moveIds.ifEmpty { catalogMoves.take(1).map { it.id } }
                    }

                    val updatedMovimientos = validMoveIds.mapNotNull { id ->
                        catalogMoves.find { it.id == id }?.let { moveEntry ->
                            MovimientoUi(
                                nombre = moveEntry.name.replaceFirstChar { it.uppercase() },
                                colorTipo = parsePokemonTipo(moveEntry.type).color,
                                tipo = moveEntry.type,
                                categoria = moveEntry.damageCategory
                            )
                        }
                    }

                    val updatedUiItem = pokemon.copy(
                        apodo = apodo.ifBlank { pokemon.nombre },
                        nivel = levelInt,
                        genero = when (finalGender) {
                            Gender.Male -> "Macho"
                            Gender.Female -> "Hembra"
                            Gender.NoGender -> "Sin género"
                        },
                        habilidad = selectedAbilityName,
                        naturaleza = selectedNatureName,
                        item = if (selectedItemName != "Sin objeto") selectedItemName else null,
                        evs = Stats(evHp, evAtk, evDef, evSpa, evSpd, evSpe),
                        natureId = if (finalNatureId > 0) finalNatureId else 1,
                        abilityId = if (finalAbilityId > 0) finalAbilityId else 1,
                        itemId = finalItemId,
                        moveIds = validMoveIds,
                        movimientos = updatedMovimientos
                    )

                    if (userRepository != null) {
                        val entity = PokemonEntity(
                            id = pokemon.id,
                            speciesId = pokemon.speciesId,
                            nickname = updatedUiItem.apodo,
                            level = updatedUiItem.nivel,
                            gender = finalGender,
                            natureId = updatedUiItem.natureId,
                            abilityId = updatedUiItem.abilityId,
                            itemId = updatedUiItem.itemId,
                            ivs = updatedUiItem.ivs,
                            evs = updatedUiItem.evs
                        )
                        coroutineScope.launch(Dispatchers.IO) {
                            try {
                                userRepository.updatePokemon(entity, validMoveIds)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }

                    onGuardar(updatedUiItem)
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

    // Modal Bottom Sheet para Seleccionar Movimiento para un Slot (Filtrado al learnset de species)
    if (activeMoveSlotIndex != null) {
        val slotIndex = activeMoveSlotIndex!!

        val speciesMoveNames = species?.moves ?: emptyList()
        val availableMovesForSpecies = if (speciesMoveNames.isNotEmpty()) {
            catalogMoves.filter { move -> speciesMoveNames.any { it.equals(move.name, ignoreCase = true) } }
        } else {
            catalogMoves
        }

        val candidateMoves = availableMovesForSpecies.filter { move ->
            val isEquippedOtherSlot = equippedMoveIds.mapIndexedNotNull { idx, id ->
                if (idx != slotIndex) id else null
            }.contains(move.id)
            !isEquippedOtherSlot
        }.filter { move ->
            if (moveSearchQuery.isBlank()) true
            else move.name.contains(moveSearchQuery, ignoreCase = true) || move.type.contains(moveSearchQuery, ignoreCase = true)
        }

        ModalBottomSheet(
            onDismissRequest = { activeMoveSlotIndex = null },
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
                    value = moveSearchQuery,
                    onValueChange = { moveSearchQuery = it },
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
                                        val updated = equippedMoveIds.toMutableList()
                                        if (slotIndex < updated.size) {
                                            updated[slotIndex] = moveEntry.id
                                        } else {
                                            updated.add(moveEntry.id)
                                        }
                                        equippedMoveIds = updated
                                        activeMoveSlotIndex = null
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
                                            text = moveEntry.name.replaceFirstChar { it.uppercase() },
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
            size = androidx.compose.ui.geometry.Size(rectWidth, rectHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius),
            style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(frontLeft, frontTop),
            size = androidx.compose.ui.geometry.Size(rectWidth, rectHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius),
            style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth)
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
