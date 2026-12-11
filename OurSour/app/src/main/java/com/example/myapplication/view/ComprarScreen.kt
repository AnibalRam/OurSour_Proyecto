package com.example.myapplication.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.DatosFicticios
import com.example.myapplication.model.CategoriaProducto
import com.example.myapplication.ui.theme.OurSourLemon
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.util.formatoPesos
import com.example.myapplication.view.components.BarraBusqueda
import com.example.myapplication.view.components.ChipsFiltro
import com.example.myapplication.view.components.Encabezado
import com.example.myapplication.view.components.FotoPlaceholder
import com.example.myapplication.view.components.IconoProducto
import com.example.myapplication.viewmodel.AppViewModel

private const val ENVIO_GRATIS_DESDE = 25_000

// Catálogo de productos Our Sour con carrito en memoria. Confirmar guarda la compra en el backend (pago simulado).
@Composable
fun ComprarScreen(appVm: AppViewModel, usuarioId: Int, onMisCompras: () -> Unit) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    var chip by rememberSaveable { mutableStateOf(0) } // 0 = Todos
    var verCarrito by rememberSaveable { mutableStateOf(false) }

    val categoria = CategoriaProducto.entries.getOrNull(chip - 1)
    val productos = DatosFicticios.productos
        .filter { categoria == null || it.categoria == categoria }
        .filter { busqueda.isBlank() || it.nombre.contains(busqueda.trim(), ignoreCase = true) }

    val lineas = appVm.carrito.mapNotNull { (id, cantidad) ->
        DatosFicticios.productos.find { it.id == id }?.let { it to cantidad }
    }
    val unidades = lineas.sumOf { it.second }
    val total = lineas.sumOf { it.first.precio * it.second }

    Column(Modifier.fillMaxWidth()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Encabezado("Productos Our Sour", "Todo lo que necesitas para preparar mezclas increíbles")
                    TextButton(onClick = onMisCompras, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Icon(Icons.Filled.Receipt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("  Mis compras")
                    }
                    BarraBusqueda(busqueda, { busqueda = it }, "Buscar productos")
                    ChipsFiltro(listOf("Todos") + CategoriaProducto.entries.map { it.etiqueta }, chip) { chip = it }
                }
            }

            if (productos.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        "Pronto habrá más productos en esta categoría.",
                        color = OurSourTextoSuave,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            itemsIndexed(productos, key = { _, p -> p.id }) { indice, producto ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().padding(
                        start = if (indice % 2 == 0) 16.dp else 6.dp,
                        end = if (indice % 2 == 0) 6.dp else 16.dp
                    )
                ) {
                    Column {
                        FotoPlaceholder(
                            null,
                            Modifier.fillMaxWidth().height(110.dp),
                            foto = "producto_${producto.id}",
                            imagen = producto.icono,
                            descripcion = producto.nombre
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                producto.nombre,
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                producto.descripcion,
                                style = MaterialTheme.typography.bodySmall,
                                color = OurSourTextoSuave,
                                minLines = 2,
                                maxLines = 2
                            )
                            Text(formatoPesos(producto.precio), style = MaterialTheme.typography.titleMedium)
                            Button(
                                onClick = { appVm.agregarAlCarrito(producto.id) },
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.fillMaxWidth().height(38.dp)
                            ) {
                                Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("  Agregar", fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }

        // Envío gratis
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                text = if (total >= ENVIO_GRATIS_DESDE) "  ¡Tienes envío gratis!"
                else "  Envío gratis desde ${formatoPesos(ENVIO_GRATIS_DESDE)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Barra del carrito
        if (unidades > 0) {
            Button(
                onClick = {
                    appVm.limpiarErrorCompra()
                    verCarrito = true
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).height(64.dp)
            ) {
                Box {
                    Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(32.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(OurSourLemon)
                    ) { Text("$unidades", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSecondary) }
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(
                        if (unidades == 1) "1 producto en el carrito" else "$unidades productos en el carrito",
                        fontSize = 13.sp
                    )
                    Text(formatoPesos(total), style = MaterialTheme.typography.titleMedium)
                }
                Text("Ver carrito", style = MaterialTheme.typography.titleMedium)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }
    }

    // Carrito (se oculta cuando la compra ya se confirmó: ahí se muestra la confirmación)
    if (verCarrito && appVm.compraRealizada == null) {
        AlertDialog(
            onDismissRequest = { if (!appVm.comprando) verCarrito = false },
            title = { Text("Tu carrito") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (lineas.isEmpty()) Text("Tu carrito está vacío.")
                    lineas.forEach { (producto, cantidad) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconoProducto(producto.icono, producto.nombre)
                            Text(
                                "$cantidad × ${producto.nombre} — ${formatoPesos(producto.precio * cantidad)}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (lineas.isNotEmpty()) {
                        Text("Total: ${formatoPesos(total)}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Pago simulado: no se hará ningún cobro real.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OurSourTextoSuave
                        )
                    }
                    appVm.errorCompra?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                if (lineas.isNotEmpty()) {
                    TextButton(
                        onClick = { appVm.confirmarCompra(usuarioId) },
                        enabled = !appVm.comprando
                    ) {
                        if (appVm.comprando) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("  Procesando…")
                        } else {
                            Text("Confirmar compra")
                        }
                    }
                }
            },
            dismissButton = {
                Row {
                    if (lineas.isNotEmpty()) {
                        TextButton(
                            onClick = { appVm.vaciarCarrito(); verCarrito = false },
                            enabled = !appVm.comprando
                        ) { Text("Vaciar") }
                    }
                    TextButton(onClick = { verCarrito = false }, enabled = !appVm.comprando) {
                        Text("Seguir comprando")
                    }
                }
            }
        )
    }

    // Confirmación de la compra guardada en el backend
    appVm.compraRealizada?.let { compra ->
        AlertDialog(
            onDismissRequest = { appVm.cerrarCompraRealizada(); verCarrito = false },
            title = { Text("¡Compra confirmada!") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Compra #${compra.id}", style = MaterialTheme.typography.titleSmall)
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
                    Text(
                        "Pago simulado: no se realizó ningún cobro real.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OurSourTextoSuave
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { appVm.cerrarCompraRealizada(); verCarrito = false }) { Text("Listo") }
            },
            dismissButton = {
                TextButton(onClick = { appVm.cerrarCompraRealizada(); verCarrito = false; onMisCompras() }) {
                    Text("Ver mis compras")
                }
            }
        )
    }
}
