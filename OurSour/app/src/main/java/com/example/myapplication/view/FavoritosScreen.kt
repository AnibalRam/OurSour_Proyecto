package com.example.myapplication.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.DatosFicticios
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.view.components.Encabezado
import com.example.myapplication.view.components.Kikuri
import com.example.myapplication.view.components.RecetaItem
import com.example.myapplication.viewmodel.AppViewModel

@Composable
fun FavoritosScreen(appVm: AppViewModel, onExplorar: () -> Unit, onReceta: (Int) -> Unit) {
    val favoritas = appVm.recetas.filter { it.id in appVm.favoritos }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Encabezado("Mis favoritos", "Tus recetas guardadas para disfrutarlas cuando quieras.")
        }

        if (favoritas.isEmpty()) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(220.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                    ) {
                        Kikuri(Modifier.size(170.dp))
                        Icon(
                            Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.align(Alignment.TopStart).padding(start = 24.dp, top = 20.dp).size(36.dp)
                        )
                    }
                    Text("Aún no tienes favoritos", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "Guarda tus recetas preferidas y encuéntralas aquí.",
                        textAlign = TextAlign.Center,
                        color = OurSourTextoSuave
                    )
                }
            }
            item { BotonExplorar(onExplorar) }
        } else {
            item { BotonExplorar(onExplorar) }
            items(favoritas, key = { it.id }) { receta ->
                Box(Modifier.padding(horizontal = 16.dp)) {
                    RecetaItem(
                        receta = receta,
                        porcentaje = null,
                        esFavorita = true,
                        onFavorito = { appVm.toggleFavorito(receta.id) },
                        detallado = false
                    ) { onReceta(receta.id) }
                }
            }
        }
    }
}

@Composable
private fun BotonExplorar(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f))
        ) {
            Icon(Icons.Filled.Explore, contentDescription = null, tint = Color.White)
        }
        Text("  Explorar recetas", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
}
