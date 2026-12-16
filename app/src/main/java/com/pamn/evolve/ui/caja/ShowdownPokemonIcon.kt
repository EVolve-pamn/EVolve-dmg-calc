package com.pamn.evolve.ui.caja

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Displays one 40x30 icon from Showdown's 12-column Pokémon icon sheet. */
@Composable
fun ShowdownPokemonIcon(
    nationalDexNumber: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val sheet = File(context.filesDir, "pokemon_catalog/pokemonicons-sheet.png")
    val bitmap = produceState<ImageBitmap?>(initialValue = null, key1 = sheet.absolutePath) {
        value = withContext(Dispatchers.IO) { ShowdownIconBitmapCache.load(sheet) }
    }.value

    Box(modifier.semantics {
        if (contentDescription != null) this.contentDescription = contentDescription
    }) {
        if (bitmap != null && nationalDexNumber in 1..1025) {
            Canvas(Modifier.matchParentSize()) {
                drawImage(
                    image = bitmap,
                    srcOffset = IntOffset((nationalDexNumber % ICONS_PER_ROW) * ICON_WIDTH, (nationalDexNumber / ICONS_PER_ROW) * ICON_HEIGHT),
                    srcSize = IntSize(ICON_WIDTH, ICON_HEIGHT),
                    dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                )
            }
        }
    }
}

private object ShowdownIconBitmapCache {
    @Volatile private var cachedPath: String? = null
    @Volatile private var cachedBitmap: ImageBitmap? = null

    fun load(file: File): ImageBitmap? {
        if (!file.isFile) return null
        if (cachedPath == file.absolutePath) return cachedBitmap
        return synchronized(this) {
            if (cachedPath == file.absolutePath) return@synchronized cachedBitmap
            val decoded = BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
            cachedPath = file.absolutePath
            cachedBitmap = decoded
            decoded
        }
    }
}

private const val ICONS_PER_ROW = 12
private const val ICON_WIDTH = 40
private const val ICON_HEIGHT = 30
