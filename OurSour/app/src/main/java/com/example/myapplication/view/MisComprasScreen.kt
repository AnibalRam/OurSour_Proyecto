package com.example.myapplication.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.DatosFicticios
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.util.formatoFecha
import com.example.myapplication.util.formatoPesos
import com.example.myapplication.view.components.AvisoError
import com.example.myapplication.view.components.IconoProducto
import com.example.myapplication.viewmodel.MisComprasViewModel

@Composable
fun MisComprasScreen(
    onBack: () -> Unit,
    vm: MisComprasViewModel = viewModel()
) {
    // Se ejecuta al entrar, así una compra recién hecha aparece siempre
    LaunchedEffect(Unit) { vm.cargar() }

    Column(Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text(
                "Mis compras",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        vm.error?.let { AvisoError(it, vm::cargar) }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (vm.compras.isEmpty()) {
                item {
                    when {
                        vm.cargando -> Text("Cargando compras…", color = OurSourTextoSuave)
                        vm.error == null -> Text("Aún no has hecho compras.", color = OurSourTextoSuave)
                    }
                }
            }
            items(vm.compras, key = { it.id }) { compra ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            "Compra #${compra.id}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "${formatoFecha(compra.fecha)} · ${compra.estado}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OurSourTextoSuave
                        )
                        compra.items.forEach { item ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DatosFicticios.productoPorId(item.productoId)?.let {
                                    IconoProducto(it.icono, item.nombre)
                                }
                                Text(
                                    "${item.cantidad} × ${item.nombre} — ${formatoPesos(item.subtotal)}",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Text("Total: ${formatoPesos(compra.total)}", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}
