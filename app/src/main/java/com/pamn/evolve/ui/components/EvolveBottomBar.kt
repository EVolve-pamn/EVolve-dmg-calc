package com.pamn.evolve.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun EvolveBottomBar(
    modifier: Modifier = Modifier,
    selectedTab: Int = 0,
    onTabSelected: (Int) -> Unit = {}
) {
    NavigationBar(
        modifier = modifier.navigationBarsPadding(),
        containerColor = Color(0xFFF5F5F7),
        tonalElevation = 0.dp
    ) {
        val items = listOf("Caja", "Equipos", "Calculadora")

        items.forEachIndexed { index, item ->
            val isSelected = selectedTab == index
            val tint = if (isSelected) Color(0xFF18181B) else Color(0xFF71717A)

            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(index) },
                icon = {
                    when (index) {
                        0 -> BoxIcon(modifier = Modifier.size(24.dp), tint = tint)
                        1 -> TeamIcon(modifier = Modifier.size(24.dp), tint = tint)
                        else -> CalculatorIcon(modifier = Modifier.size(24.dp), tint = tint)
                    }
                },
                label = { Text(item) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF18181B),
                    unselectedIconColor = Color(0xFF71717A),
                    selectedTextColor = Color(0xFF18181B),
                    unselectedTextColor = Color(0xFF71717A),
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
fun BoxIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        drawRect(color = tint, size = size, style = Stroke(width = strokeWidth))
        drawLine(color = tint, start = Offset(0f, size.height / 2f), end = Offset(size.width, size.height / 2f), strokeWidth = strokeWidth)
        drawLine(color = tint, start = Offset(size.width / 2f, 0f), end = Offset(size.width / 2f, size.height), strokeWidth = strokeWidth)
    }
}

@Composable
fun TeamIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        drawCircle(color = tint, radius = size.width * 0.22f, center = Offset(size.width * 0.35f, size.height * 0.35f), style = Stroke(width = strokeWidth))
        drawArc(color = tint, startAngle = 0f, sweepAngle = 180f, useCenter = false, topLeft = Offset(size.width * 0.1f, size.height * 0.6f), size = Size(size.width * 0.5f, size.height * 0.35f), style = Stroke(width = strokeWidth))
    }
}

@Composable
fun CalculatorIcon(modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        drawRect(color = tint, size = size, style = Stroke(width = strokeWidth))
        drawRect(color = tint, topLeft = Offset(size.width * 0.2f, size.height * 0.2f), size = Size(size.width * 0.6f, size.height * 0.25f), style = Stroke(width = strokeWidth))
    }
}
