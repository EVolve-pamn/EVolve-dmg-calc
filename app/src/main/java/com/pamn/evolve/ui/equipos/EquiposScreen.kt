package com.pamn.evolve.ui.equipos

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.pamn.evolve.ui.theme.EVolveTheme

data class EquipoUiItem(
    val id: Int,
    val indexFormatted: String,
    val nombre: String,
    val modalidad: String,
    val totalPokemon: String,
    val isActive: Boolean,
    val sprites: List<String>
)

@Composable
fun EquiposScreen(
    modifier: Modifier = Modifier,
    onCloseClick: () -> Unit = {},
    onCargarEquipoClick: (EquipoUiItem) -> Unit = {}
) {
    var selectedIndex by remember { mutableIntStateOf(0) }

    val mockEquipos = remember {
        listOf(
            EquipoUiItem(
                id = 1,
                indexFormatted = "01",
                nombre = "Teselia competitivo",
                modalidad = "Individual",
                totalPokemon = "6/6",
                isActive = true,
                sprites = listOf(
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/445.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/6.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/25.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/448.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/212.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/635.png"
                )
            ),
            EquipoUiItem(
                id = 2,
                indexFormatted = "02",
                nombre = "Liga de Teselia",
                modalidad = "Individual",
                totalPokemon = "6/6",
                isActive = false,
                sprites = listOf(
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/1.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/2.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/3.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/4.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/5.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/6.png"
                )
            ),
            EquipoUiItem(
                id = 3,
                indexFormatted = "03",
                nombre = "Teselia ofensivo",
                modalidad = "Dobles",
                totalPokemon = "6/6",
                isActive = false,
                sprites = listOf(
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/248.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/376.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/392.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/468.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/350.png",
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/143.png"
                )
            )
        )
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
            Spacer(modifier = Modifier.height(12.dp))

            // Cabecera: Título 'Equipos guardados', X icon a la derecha, subtítulo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Equipos guardados",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF18181B)
                )
                IconButton(
                    onClick = onCloseClick,
                    modifier = Modifier.size(44.dp)
                ) {
                    CloseXIcon(modifier = Modifier.size(20.dp), tint = Color(0xFF18181B))
                }
            }

            Text(
                text = "Selecciona un equipo para activarlo.",
                fontSize = 14.sp,
                color = Color(0xFF71717A)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de tarjetas
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                itemsIndexed(mockEquipos) { index, equipo ->
                    val isSelected = selectedIndex == index
                    EquipoCardItem(
                        equipo = equipo,
                        isSelected = isSelected,
                        onClick = { selectedIndex = index }
                    )
                }
            }
        }

        // Botón inferior naranja flotante 'Cargar equipo seleccionado'
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = {
                    val currentSelected = mockEquipos.getOrNull(selectedIndex)
                    if (currentSelected != null) {
                        onCargarEquipoClick(currentSelected)
                    }
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .shadow(8.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722)),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Cargar equipo seleccionado",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun EquipoCardItem(
    equipo: EquipoUiItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) Color(0xFF111318) else Color(0xFFF8F9FA)
    val textColor = if (isSelected) Color.White else Color(0xFF18181B)
    val subtitleColor = if (isSelected) Color(0xFFA1A1AA) else Color(0xFF71717A)
    val spriteBgColor = if (isSelected) Color(0xFF27272A) else Color(0xFFE4E4E7)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .then(
                if (!isSelected) Modifier.border(1.dp, Color(0xFFE4E4E7), RoundedCornerShape(20.dp))
                else Modifier
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = equipo.nombre,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val activeLabel = if (isSelected || equipo.isActive) "Activo" else "Inactivo"
                    Text(
                        text = "$activeLabel · ${equipo.modalidad} · ${equipo.totalPokemon}",
                        fontSize = 13.sp,
                        color = subtitleColor
                    )
                }

                Text(
                    text = equipo.indexFormatted,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = subtitleColor
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Fila de 6 miniaturas de Pokémon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                equipo.sprites.forEach { spriteUrl ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(spriteBgColor),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = spriteUrl,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CloseXIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(size.width * 0.2f, size.height * 0.2f),
            end = Offset(size.width * 0.8f, size.height * 0.8f),
            strokeWidth = strokeWidth * 1.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.8f, size.height * 0.2f),
            end = Offset(size.width * 0.2f, size.height * 0.8f),
            strokeWidth = strokeWidth * 1.2f,
            cap = StrokeCap.Round
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EquiposScreenPreview() {
    EVolveTheme {
        EquiposScreen()
    }
}
