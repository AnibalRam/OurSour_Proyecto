package com.example.myapplication.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.DatosFicticios
import com.example.myapplication.model.CategoriaIngrediente
import com.example.myapplication.model.Ingrediente
import com.example.myapplication.ui.theme.OurSourLemon
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.view.components.AvisoError
import com.example.myapplication.view.components.BarraBusqueda
import com.example.myapplication.view.components.CirculoIcono
import com.example.myapplication.view.components.Encabezado
import com.example.myapplication.viewmodel.AppViewModel

private fun iconoIngrediente(i: Ingrediente): ImageVector = when {
    i.nombre.equals("Hielo", ignoreCase = true) -> Icons.Filled.AcUnit
    i.categoria == CategoriaIngrediente.OUR_SOUR -> Icons.Filled.Inventory2
    i.categoria == CategoriaIngrediente.DESTILADO -> Icons.Filled.LocalBar
    i.categoria == CategoriaIngrediente.FRUTA -> Icons.Filled.Eco
    i.categoria == CategoriaIngrediente.JUGO -> Icons.Filled.WaterDrop
    i.categoria == CategoriaIngrediente.MIXER -> Icons.Filled.LocalDrink
    else -> Icons.Filled.AcUnit
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InventarioScreen(appVm: AppViewModel, onBuscarRecetas: () -> Unit) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    // Secciones plegables: por defecto todas abiertas
    val cerradas = remember { mutableStateMapOf<CategoriaIngrediente, Boolean>() }

    val porCategoria = appVm.ingredientes
        .filter { busqueda.isBlank() || it.nombre.contains(busqueda.trim(), ignoreCase = true) }
        .sortedBy { it.categoria }
        .groupBy { it.categoria }

    Column(Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
        ) {
            Encabezado("Mis ingredientes", "Marca lo que tienes en casa")
            BarraBusqueda(busqueda, { busqueda = it }, "Buscar ingredientes")

            appVm.errorIngredientes?.let { AvisoError(it, appVm::cargarIngredientes) }

            if (porCategoria.isEmpty() && appVm.errorIngredientes == null) {
                Text(
                    "No encontramos ingredientes con ese nombre.",
                    color = OurSourTextoSuave,
                    modifier = Modifier.padding(16.dp)
                )
            }

            porCategoria.forEach { (categoria, lista) ->
                // Al buscar, las secciones se muestran abiertas para ver los resultados
                val abierta = busqueda.isNotBlank() || cerradas[categoria] != true
                Column(Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { cerradas[categoria] = abierta }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(
                            categoria.etiqueta,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            if (abierta) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (abierta) "Plegar" else "Desplegar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (abierta) {
                        Card(
                            shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FlowRow(
                                maxItemsInEachRow = 2,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(8.dp)
                            ) {
                                lista.forEach { ingrediente ->
                                    val marcado = ingrediente.id in appVm.inventario
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { appVm.toggleInventario(ingrediente.id) }
                                    ) {
                                        Checkbox(
                                            checked = marcado,
                                            onCheckedChange = { appVm.toggleInventario(ingrediente.id) }
                                        )
                                        CirculoIcono(
                                            iconoIngrediente(ingrediente),
                                            tamano = 36.dp,
                                            fondo = if (ingrediente.id % 2 == 0) OurSourLemon.copy(alpha = 0.35f)
                                            else MaterialTheme.colorScheme.primaryContainer
                                        )
                                        Text(
                                            ingrediente.nombre,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(start = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Button(
            onClick = onBuscarRecetas,
            enabled = appVm.inventario.isNotEmpty(),
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp).padding(bottom = 2.dp)
        ) {
            Text("Buscar recetas  ", style = MaterialTheme.typography.titleMedium)
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = OurSourLemon)
        }
    }
}
