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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.DatosFicticios
import com.example.myapplication.data.remote.ProductoResponse
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.util.formatoPesos
import com.example.myapplication.view.components.AvisoError
import com.example.myapplication.view.components.IconoProducto
import com.example.myapplication.viewmodel.AdminProductosViewModel

// Panel de administración: cantidad disponible (stock) de cada producto de la tienda
@Composable
fun AdminProductosScreen(
    onBack: () -> Unit,
    vm: AdminProductosViewModel = viewModel()
) {
    // Se ejecuta al entrar, así el stock siempre está al día (por ejemplo, tras compras de usuarios)
    LaunchedEffect(Unit) { vm.cargar() }
    // Producto cuyo stock se está editando. null = diálogo cerrado
    var editando by remember { mutableStateOf<ProductoResponse?>(null) }

    Column(Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text(
                "Productos",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }

        vm.errorCarga?.let { AvisoError(it, vm::cargar) }

        Text(
            text = if (vm.productos.size == 1) "1 producto" else "${vm.productos.size} productos",
            style = MaterialTheme.typography.bodySmall,
            color = OurSourTextoSuave,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (vm.productos.isEmpty() && vm.cargando) {
                item { Text("Cargando productos…", color = OurSourTextoSuave) }
            }
            items(vm.productos, key = { it.id }) { producto ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                    ) {
                        // Imagen del producto (la del sabor)
                        DatosFicticios.productoPorId(producto.id)?.let {
                            IconoProducto(it.icono, producto.nombre)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(
                                formatoPesos(producto.precio),
                                style = MaterialTheme.typography.bodySmall,
                                color = OurSourTextoSuave
                            )
                            if (producto.stock == 0) {
                                Text(
                                    "Agotado",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Text(
                                    "Disponibles: ${producto.stock}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IconButton(onClick = { vm.limpiarError(); editando = producto }) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = "Editar cantidad",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    editando?.let { producto ->
        FormularioStock(
            producto = producto,
            error = vm.errorFormulario,
            guardando = vm.guardando,
            onCambio = vm::limpiarError,
            onGuardar = { texto -> vm.guardarStock(producto.id, texto) { editando = null } },
            onCancelar = {
                vm.limpiarError()
                editando = null
            }
        )
    }
}

@Composable
private fun FormularioStock(
    producto: ProductoResponse,
    error: String?,
    guardando: Boolean,
    onCambio: () -> Unit,
    onGuardar: (String) -> Unit,
    onCancelar: () -> Unit
) {
    var cantidad by remember { mutableStateOf(producto.stock.toString()) }

    AlertDialog(
        onDismissRequest = { if (!guardando) onCancelar() },
        title = { Text("Cantidad disponible") },
        text = {
            Column {
                Text(producto.nombre, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = cantidad,
                    onValueChange = { cantidad = it.filter(Char::isDigit).take(4); onCambio() },
                    label = { Text("Cantidad") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                error?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onGuardar(cantidad) }, enabled = !guardando) {
                Text(if (guardando) "Guardando…" else "Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onCancelar, enabled = !guardando) { Text("Cancelar") } }
    )
}
