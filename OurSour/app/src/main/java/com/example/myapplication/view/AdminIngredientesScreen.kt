package com.example.myapplication.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.model.CategoriaIngrediente
import com.example.myapplication.model.Ingrediente
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.view.components.AvisoError
import com.example.myapplication.view.components.BarraBusqueda
import com.example.myapplication.viewmodel.AdminViewModel

@Composable
fun AdminIngredientesScreen(
    onBack: () -> Unit,
    // Se llama después de crear, editar o eliminar (para refrescar el resto de la app)
    onCambio: () -> Unit,
    vm: AdminViewModel = viewModel()
) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    // Ingrediente que se está creando o editando (id 0 = nuevo). null = formulario cerrado
    var formulario by remember { mutableStateOf<Ingrediente?>(null) }

    val lista = vm.ingredientes
        .filter { busqueda.isBlank() || it.nombre.contains(busqueda.trim(), ignoreCase = true) }
        .sortedWith(compareBy({ it.categoria }, { it.nombre.lowercase() }))

    Column(Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text(
                "Ingredientes",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    formulario = Ingrediente(0, "", CategoriaIngrediente.OTRO)
                },
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text(" Nuevo")
            }
        }

        BarraBusqueda(busqueda, { busqueda = it }, "Buscar ingredientes")

        vm.errorCarga?.let { AvisoError(it, vm::cargar) }

        Text(
            text = if (lista.size == 1) "1 ingrediente" else "${lista.size} ingredientes",
            style = MaterialTheme.typography.bodySmall,
            color = OurSourTextoSuave,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (lista.isEmpty()) {
                item {
                    when {
                        vm.cargando -> Text("Cargando ingredientes…", color = OurSourTextoSuave)
                        vm.errorCarga == null ->
                            Text("No encontramos ingredientes con ese nombre.", color = OurSourTextoSuave)
                    }
                }
            }
            items(lista, key = { it.id }) { ingrediente ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(ingrediente.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(
                                ingrediente.categoria.etiqueta,
                                style = MaterialTheme.typography.bodySmall,
                                color = OurSourTextoSuave
                            )
                        }
                        IconButton(onClick = { formulario = ingrediente }) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = "Editar",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { vm.pedirEliminar(ingrediente) }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Eliminar",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    // Formulario de crear / editar
    formulario?.let { actual ->
        FormularioIngrediente(
            inicial = actual,
            error = vm.errorFormulario,
            onCambio = vm::limpiarError,
            onGuardar = { nombre, categoria ->
                vm.guardar(actual.id, nombre, categoria) {
                    formulario = null
                    onCambio()
                }
            },
            onCancelar = {
                vm.limpiarError()
                formulario = null
            }
        )
    }

    // Confirmación de borrado
    vm.porEliminar?.let { ingrediente ->
        AlertDialog(
            onDismissRequest = vm::cancelarEliminar,
            title = { Text("Eliminar ingrediente") },
            text = {
                Text("¿Seguro que quieres eliminar \"${ingrediente.nombre}\"? También se quitará del inventario.")
            },
            confirmButton = {
                TextButton(onClick = { vm.confirmarEliminar(onCambio) }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = vm::cancelarEliminar) { Text("Cancelar") } }
        )
    }

    // Aviso: no se puede borrar
    vm.mensaje?.let { texto ->
        AlertDialog(
            onDismissRequest = vm::cerrarMensaje,
            title = { Text("No se puede eliminar") },
            text = { Text(texto) },
            confirmButton = { TextButton(onClick = vm::cerrarMensaje) { Text("Entendido") } }
        )
    }
}

@Composable
private fun FormularioIngrediente(
    inicial: Ingrediente,
    error: String?,
    onCambio: () -> Unit,
    onGuardar: (String, CategoriaIngrediente) -> Unit,
    onCancelar: () -> Unit
) {
    var nombre by remember { mutableStateOf(inicial.nombre) }
    var categoria by remember { mutableStateOf(inicial.categoria) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (inicial.id == 0) "Nuevo ingrediente" else "Editar ingrediente") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; onCambio() },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Categoría", style = MaterialTheme.typography.titleSmall)
                CategoriaIngrediente.entries.forEach { opcion ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { categoria = opcion }
                    ) {
                        RadioButton(selected = categoria == opcion, onClick = { categoria = opcion })
                        Text(opcion.etiqueta)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onGuardar(nombre, categoria) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}