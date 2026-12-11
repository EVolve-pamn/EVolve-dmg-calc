package com.pamn.evolve.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.caja.AnadirPokemonBottomSheet
import com.pamn.evolve.ui.caja.CajaViewModel
import com.pamn.evolve.ui.caja.EditarPokemonScreen
import com.pamn.evolve.ui.caja.MiCajaScreen
import com.pamn.evolve.ui.caja.PokemonCajaUiItem
import com.pamn.evolve.ui.calculadora.CalculadoraScreen
import com.pamn.evolve.ui.components.EvolveBottomBar
import com.pamn.evolve.ui.equipos.EquiposScreen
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
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Main) }
    var selectedTab by remember { mutableIntStateOf(0) }

    when (val screen = currentScreen) {
        is AppScreen.Main -> {
            Scaffold(
                modifier = modifier.fillMaxSize(),
                containerColor = Color(0xFFF5F5F7),
                bottomBar = {
                    EvolveBottomBar(
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it }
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
