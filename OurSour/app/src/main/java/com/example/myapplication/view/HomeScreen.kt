package com.example.myapplication.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.DatosFicticios
import com.example.myapplication.ui.theme.OurSourLemon
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.view.components.CirculoIcono
import com.example.myapplication.view.components.FotoPlaceholder
import com.example.myapplication.view.components.Kikuri
import java.time.LocalDate
import com.example.myapplication.model.Receta

// Menú principal (mockup "¡Hola! Soy Kikuri")
@Composable
fun HomeScreen(
    nombre: String,
    recetas: List<Receta>,
    onInventario: () -> Unit,
    onExplorar: () -> Unit,
    onFavoritos: () -> Unit,
    onComprar: () -> Unit,
    onEscanear: () -> Unit,
    onReceta: (Int) -> Unit,
    onLogout: () -> Unit
) {

    // Trago del día: cambia cada día de forma determinista
    val tragoDelDia = if (recetas.isEmpty()) null else recetas[LocalDate.now().dayOfYear % recetas.size]

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp)
    ) {
        // Saludo + Kikuri
        Box(Modifier.fillMaxWidth().height(160.dp)) {
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp, end = 150.dp)
            ) {
                Text(
                    if (nombre.isBlank()) "¡Hola!" else "¡Hola, $nombre!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Soy Kikuri,", style = MaterialTheme.typography.titleMedium, color = OurSourTextoSuave)
                Text(
                    "¿qué preparamos hoy?",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Kikuri(Modifier.align(Alignment.CenterEnd).height(120.dp))
        }
        if (tragoDelDia != null) {
            // Trago del día
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth().height(172.dp)
            ) {
                Row(Modifier.fillMaxWidth()) {
                    FotoPlaceholder(tragoDelDia.categoria, Modifier.weight(0.42f).height(172.dp), foto = "receta_${tragoDelDia.id}")
                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            6.dp,
                            Alignment.CenterVertically
                        ),
                        modifier = Modifier.weight(0.58f).height(172.dp).padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CirculoIcono(Icons.Filled.Star, tamano = 34.dp)
                            Text(
                                "  Trago del día",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            tragoDelDia.titulo,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            tragoDelDia.descripcion,
                            style = MaterialTheme.typography.bodySmall,
                            color = OurSourTextoSuave,
                            maxLines = 2
                        )
                        Button(
                            onClick = { onReceta(tragoDelDia.id) },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().height(42.dp)
                        ) { Text("Ver receta") }
                    }
                }
            }
        }

        // Accesos rápidos
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MenuCard(Modifier.weight(1f), "Inventario", Icons.Filled.Inventory2, onInventario)
            MenuCard(Modifier.weight(1f), "Explorar recetas", Icons.Filled.LocalBar, onExplorar)
            MenuCard(Modifier.weight(1f), "Favoritos", Icons.Filled.Favorite, onFavoritos, fondo = OurSourLemon.copy(alpha = 0.45f))
            MenuCard(Modifier.weight(1f), "Comprar", Icons.Filled.ShoppingBag, onComprar)
        }

        Button(
            onClick = onEscanear,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(28.dp))
            Text("  Escanear QR", style = MaterialTheme.typography.titleLarge)
        }

        TextButton(onClick = onLogout, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text("  Cerrar sesión", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun MenuCard(
    modifier: Modifier,
    titulo: String,
    icono: ImageVector,
    onClick: () -> Unit,
    fondo: Color = MaterialTheme.colorScheme.primaryContainer
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.height(112.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            modifier = Modifier.fillMaxWidth().height(112.dp).padding(horizontal = 4.dp)
        ) {
            CirculoIcono(icono, tamano = 48.dp, fondo = fondo)
            Text(
                titulo,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp,
                maxLines = 2
            )
        }
    }
}
