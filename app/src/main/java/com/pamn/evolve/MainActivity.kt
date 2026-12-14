package com.pamn.evolve

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.pamn.evolve.data.local.AppDatabase
import com.pamn.evolve.data.PokemonRepository
import com.pamn.evolve.data.repository.CatalogRoomRepository
import com.pamn.evolve.data.repository.UserDataRepository
import com.pamn.evolve.ui.navigation.AppNavigation
import com.pamn.evolve.ui.theme.EVolveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = AppDatabase.getInstance(applicationContext)
        val catalogDao = database.catalogDao()
        val userRepository = UserDataRepository(database.userDataDao(), catalogDao)
        val catalogRepository = CatalogRoomRepository(catalogDao, PokemonRepository(applicationContext))

        setContent {
            EVolveTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    AppNavigation(
                        userRepository = userRepository,
                        catalogRepository = catalogRepository
                    )
                }
            }
        }
    }
}
