package com.pamn.evolve.ui.caja

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import kotlin.math.roundToInt

/** Tracks visible item bounds and reports a source/target pair after a long-press drag. */
@Stable
class ReorderDragController {
    private val coordinatesById = mutableMapOf<Int, LayoutCoordinates>()
    private var overlayOriginInRoot: Offset = Offset.Zero

    var draggedId by mutableStateOf<Int?>(null)
        private set
    var dragPointerInRoot by mutableStateOf<Offset?>(null)
        private set
    var onMove: (sourceId: Int, targetId: Int) -> Unit = { _, _ -> }

    fun recordOverlayCoordinates(coordinates: LayoutCoordinates) {
        overlayOriginInRoot = coordinates.localToRoot(Offset.Zero)
    }

    fun dragPointerInOverlay(): Offset? = dragPointerInRoot?.minus(overlayOriginInRoot)

    fun modifierFor(id: Int): Modifier = Modifier
        .onGloballyPositioned { coordinatesById[id] = it }
        .pointerInput(id) {
            detectDragGesturesAfterLongPress(
                onDragStart = { localPosition ->
                    draggedId = id
                    dragPointerInRoot = coordinatesById[id]?.localToRoot(localPosition)
                },
                onDrag = { change, _ ->
                    dragPointerInRoot = coordinatesById[id]?.localToRoot(change.position)
                    change.consume()
                },
                onDragEnd = {
                    val targetId = dragPointerInRoot?.let { pointer ->
                        coordinatesById.entries.firstOrNull { (targetId, coordinates) ->
                            targetId != id && coordinates.isAttached && coordinates.boundsInRoot().contains(pointer)
                        }?.key
                    }
                    draggedId = null
                    dragPointerInRoot = null
                    if (targetId != null) onMove(id, targetId)
                },
                onDragCancel = {
                    draggedId = null
                    dragPointerInRoot = null
                }
            )
        }
}

@Composable
fun DraggedPokemonOverlay(controller: ReorderDragController, pokemon: PokemonCajaUiItem?) {
    val density = LocalDensity.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned(controller::recordOverlayCoordinates)
            .zIndex(1f)
    ) {
        val pointer = controller.dragPointerInOverlay()
        if (controller.draggedId != null && pokemon != null && pointer != null) {
            val spriteSize = 58.dp
            val spriteSizePx = with(density) { spriteSize.toPx() }
            AsyncImage(
                model = pokemon.spriteUrl,
                contentDescription = pokemon.nombre,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (pointer.x - spriteSizePx / 2f).roundToInt(),
                            y = (pointer.y - spriteSizePx / 2f).roundToInt()
                        )
                    }
                    .size(spriteSize)
                    .shadow(10.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(5.dp)
            )
        }
    }
}
