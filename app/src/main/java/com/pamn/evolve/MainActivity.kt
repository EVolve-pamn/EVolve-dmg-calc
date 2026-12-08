package com.pamn.evolve

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pamn.evolve.data.PokemonRepository
import com.pamn.evolve.data.local.AppDatabase
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.navigation.AppNavigation
import com.pamn.evolve.ui.theme.EVolveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = AppDatabase.getInstance(applicationContext)
        val apiRepository = PokemonRepository(applicationContext)
        val catalogRepository = CatalogRoomRepository(database.catalogDao(), apiRepository)
        val userRepository = UserDataRepository(database.userDataDao(), database.catalogDao())

        setContent {
            EVolveTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var isSyncing by remember { mutableStateOf(true) }
                    var completedCount by remember { mutableIntStateOf(0) }
                    var totalCount by remember { mutableIntStateOf(0) }

                    LaunchedEffect(Unit) {
                        try {
                            catalogRepository.synchronizeIfNeeded { completed, total ->
                                completedCount = completed
                                totalCount = total
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        } finally {
                            isSyncing = false
                        }
                    }

                    if (isSyncing) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                CircularProgressIndicator(color = Color(0xFFFF6B2B))
                                Text(
                                    text = "Descargando Pokédex...",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF18181B)
                                )
                                if (totalCount > 0) {
                                    Text(
                                        text = "$completedCount / $totalCount",
                                        fontSize = 14.sp,
                                        color = Color(0xFF71717A)
                                    )
                                }
                            }
                        }
                    } else {
                        AppNavigation(
                            userRepository = userRepository,
                            catalogRepository = catalogRepository
                        )
                    }
                }
            }
        }
    }
}
