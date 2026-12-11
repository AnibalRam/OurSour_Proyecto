package com.example.myapplication.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

// Los mockups solo tienen versión clara: la identidad de color de Our Sour no cambia con el tema del sistema.
private val OurSourColorScheme = lightColorScheme(
    primary = OurSourTeal,
    onPrimary = Color.White,
    primaryContainer = OurSourMint,
    onPrimaryContainer = OurSourTeal,
    secondary = OurSourLemon,
    onSecondary = OurSourTexto,
    secondaryContainer = OurSourLemonLight,
    onSecondaryContainer = OurSourTexto,
    tertiary = OurSourTerracotta,
    background = OurSourFondo,
    onBackground = OurSourTexto,
    surface = Color.White,
    onSurface = OurSourTexto,
    surfaceVariant = OurSourMint,
    onSurfaceVariant = OurSourTextoSuave,
    outline = OurSourBorde,
    outlineVariant = OurSourBorde,
    error = OurSourTerracotta
)

private val OurSourShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun MyApplicationTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OurSourColorScheme,
        typography = Typography,
        shapes = OurSourShapes,
        content = content
    )
}
