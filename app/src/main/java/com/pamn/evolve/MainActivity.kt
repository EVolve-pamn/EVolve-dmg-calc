package com.pamn.evolve

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pamn.evolve.data.PokemonRepository
import com.pamn.evolve.ui.collection.PokemonCollectionScreen
import com.pamn.evolve.ui.collection.PokemonCollectionViewModel
import com.pamn.evolve.ui.theme.EVolveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EVolveTheme {
                val repository = PokemonRepository(applicationContext)
                val owner = checkNotNull(LocalViewModelStoreOwner.current)
                val collectionViewModel: PokemonCollectionViewModel = viewModel(
                    viewModelStoreOwner = owner,
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T =
                            PokemonCollectionViewModel(repository) as T
                    },
                )
                PokemonCollectionScreen(collectionViewModel)
            }
        }
    }
}
