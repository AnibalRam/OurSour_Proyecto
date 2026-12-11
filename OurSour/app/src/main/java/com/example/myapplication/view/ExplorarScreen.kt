package com.example.myapplication.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.CategoriaReceta
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.view.components.CirculoIcono
import com.example.myapplication.view.components.Encabezado
import com.example.myapplication.view.components.FotoPlaceholder

@Composable
fun ExplorarScreen(
    onConLoQueTengo: () -> Unit,
    onCategoria: (CategoriaReceta) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(bottom = 12.dp)
    ) {
        Encabezado("Explora recetas", "Encuentra tu próxima mezcla favorita")

        // Con lo que tengo
        Card(
            onClick = onConLoQueTengo,
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(160.dp)
        ) {
            Row(Modifier.fillMaxWidth()) {
                FotoPlaceholder(null, Modifier.weight(0.42f).fillMaxHeight())
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                    modifier = Modifier.weight(0.58f).fillMaxHeight().padding(14.dp)
                ) {
                    CirculoIcono(Icons.Filled.ShoppingBasket, tamano = 40.dp)
                    Text("Con lo que tengo", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            "Encuentra recetas según tu inventario",
                            style = MaterialTheme.typography.bodySmall,
                            color = OurSourTextoSuave,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Ir", tint = Color.White)
                        }
                    }
                }
            }
        }

        // Por categorías
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CirculoIcono(Icons.Filled.GridView, tamano = 38.dp)
                    Text("  Por categorías", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoriaReceta.entries.forEach { categoria ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onCategoria(categoria) }
                        ) {
                            FotoPlaceholder(categoria, Modifier.fillMaxWidth().height(120.dp), foto = "categoria_${categoria.name.lowercase()}")
                            Text(
                                categoria.etiqueta,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
