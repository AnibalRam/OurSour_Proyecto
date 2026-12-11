package com.example.myapplication.view.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Receta
import com.example.myapplication.ui.theme.OurSourOk
import com.example.myapplication.ui.theme.OurSourTextoSuave

/**
 * Tarjeta de receta con foto a la izquierda.
 * [porcentaje] (si viene) muestra la disponibilidad; [detallado] agrega el tiempo de preparación.
 * [esFavorita] pinta el corazón relleno; [onFavorito] lo vuelve tocable.
 */
@Composable
fun RecetaItem(
    receta: Receta,
    porcentaje: Int?,
    esFavorita: Boolean,
    onFavorito: () -> Unit,
    detallado: Boolean = true,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().height(if (detallado) 136.dp else 104.dp)
    ) {
        Row(Modifier.fillMaxHeight()) {
            Box(Modifier.width(125.dp).fillMaxHeight()) {
                FotoPlaceholder(receta.categoria, Modifier.fillMaxHeight().width(125.dp), foto = "receta_${receta.id}")
                if (porcentaje == 100) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(OurSourOk)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = "Disponible", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f).fillMaxHeight().padding(start = 14.dp, top = 6.dp, bottom = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        receta.titulo,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(top = 6.dp)
                    )
                    IconButton(onClick = onFavorito) {
                        Icon(
                            imageVector = if (esFavorita) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (esFavorita) "Quitar de favoritos" else "Guardar en favoritos",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(iconoCategoria(receta.categoria), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text("  " + receta.categoria.etiquetaSingular, color = OurSourTextoSuave, style = MaterialTheme.typography.bodyMedium)
                }
                if (detallado) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        Icon(Icons.Filled.Schedule, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text("  ${receta.tiempoMin} min", color = OurSourTextoSuave, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (porcentaje != null) {
                    Disponibilidad(porcentaje, Modifier.padding(top = 2.dp))
                }
            }
        }
    }
}
