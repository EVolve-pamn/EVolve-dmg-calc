package com.pamn.evolve.ui.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.caja.AnadirPokemonBottomSheet
import com.pamn.evolve.ui.caja.CajaViewModel
import com.pamn.evolve.ui.edit.EditarPokemonScreen
import com.pamn.evolve.ui.caja.MiCajaScreen
import com.pamn.evolve.ui.caja.PokemonCajaUiItem
import com.pamn.evolve.ui.calculadora.CalculadoraScreen
import com.pamn.evolve.ui.components.EvolveBottomBar
import com.pamn.evolve.ui.equipos.EquiposScreen
import com.pamn.evolve.ui.equipos.EquiposViewModel
import com.pamn.evolve.ui.theme.EVolveTheme

sealed interface AppScreen {
    data object Main : AppScreen
    data class Editar(val pokemon: PokemonCajaUiItem) : AppScreen
}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    userRepository: UserDataRepository? = null,
    catalogRepository: CatalogRoomRepository? = null,
    viewModel: CajaViewModel = if (userRepository != null && catalogRepository != null) {
        viewModel(factory = CajaViewModel.provideFactory(userRepository, catalogRepository))
    } else {
        viewModel()
    }
) {
    val uiState by viewModel.uiState.collectAsState()
    val equiposViewModel: EquiposViewModel = if (userRepository != null && catalogRepository != null) {
        viewModel(factory = EquiposViewModel.provideFactory(userRepository, catalogRepository))
    } else {
        viewModel()
    }
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Main) }
    var selectedTab by remember { mutableIntStateOf(0) }

    if (!uiState.isCatalogReady) {
        CatalogLoadingScreen(
            isSyncing = uiState.isSyncing,
            completed = uiState.syncCompleted,
            total = uiState.syncTotal,
            progress = uiState.syncProgress,
            errorMessage = uiState.syncErrorMessage,
            onRetry = { viewModel.syncCatalogIfNeeded(force = true) },
            modifier = modifier
        )
    } else {
        when (val screen = currentScreen) {
            is AppScreen.Main -> {
                Scaffold(
                    modifier = modifier.fillMaxSize(),
                    containerColor = Color(0xFFF5F5F7),
                    bottomBar = {
                        EvolveBottomBar(
                            selectedTab = selectedTab,
                            onTabSelected = { newTab ->
                                currentScreen = AppScreen.Main
                                viewModel.setAnadirModalOpen(false)
                                viewModel.setPokePasteModalOpen(false)
                                equiposViewModel.selectTeamDetail(null)
                                equiposViewModel.setCrearModalOpen(false)
                                selectedTab = newTab
                            }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            0 -> MiCajaScreen(
                                modifier = Modifier.fillMaxSize(),
                                viewModel = viewModel,
                                onEditarClick = { pokemon ->
                                    currentScreen = AppScreen.Editar(pokemon)
                                },
                                onAnadirClick = {
                                    viewModel.setAnadirModalOpen(true)
                                }
                            )
                            1 -> EquiposScreen(
                                modifier = Modifier.fillMaxSize(),
                                userRepository = userRepository,
                                catalogRepository = catalogRepository,
                                viewModel = equiposViewModel,
                                onEditarPokemonClick = { pokemon ->
                                    currentScreen = AppScreen.Editar(pokemon)
                                }
                            )
                            2 -> CalculadoraScreen(
                                modifier = Modifier.fillMaxSize(),
                                userRepository = userRepository,
                                catalogRepository = catalogRepository
                            )
                        }
                    }
                }

                if (uiState.isAnadirModalOpen) {
                    AnadirPokemonBottomSheet(
                        viewModel = viewModel,
                        onDismiss = { viewModel.setAnadirModalOpen(false) }
                    )
                }
            }
            is AppScreen.Editar -> {
                EditarPokemonScreen(
                    pokemon = screen.pokemon,
                    userRepository = userRepository,
                    catalogRepository = catalogRepository,
                    onBack = { currentScreen = AppScreen.Main },
                    onGuardar = { updatedPokemon ->
                        viewModel.actualizarPokemon(updatedPokemon)
                        currentScreen = AppScreen.Main
                    }
                )
            }
        }
    }
}

@Composable
fun CatalogLoadingScreen(
    isSyncing: Boolean,
    completed: Int,
    total: Int,
    progress: Float,
    errorMessage: String?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    DisposableEffect(isSyncing) {
        val activity = context as? android.app.Activity
        val window = activity?.window
        if (isSyncing && window != null) {
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && !isSyncing) {
                onRetry()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 350),
        label = "catalogProgress"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Evolve",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF6B2B)
                )

                val subtitleText = if (total > 0) "Descargando archivos del catálogo..." else "Verificando datos locales..."
                Text(
                    text = subtitleText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF18181B)
                )

                if (isSyncing || errorMessage == null) {
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFFFF6B2B),
                        trackColor = Color(0xFFF0F0F2)
                    )

                    val pct = (animatedProgress * 100).toInt()
                    val countText = if (total > 0) "$completed / $total ($pct %)" else "$pct %"
                    Text(
                        text = countText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B)
                    )

                    Text(
                        text = "Mantén la aplicación abierta mientras se preparan los datos iniciales.",
                        fontSize = 12.sp,
                        color = Color(0xFF71717A),
                        textAlign = TextAlign.Center
                    )
                }

                if (errorMessage != null && !isSyncing) {
                    Text(
                        text = errorMessage,
                        fontSize = 13.sp,
                        color = Color.Red,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B2B))
                    ) {
                        Text(
                            text = "Reintentar descarga",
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

@Composable
fun TempScreen(
    title: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF18181B)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AppNavigationPreview() {
    EVolveTheme {
        AppNavigation()
    }
}
