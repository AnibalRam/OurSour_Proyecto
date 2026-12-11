package com.example.myapplication.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.model.CategoriaReceta
import com.example.myapplication.model.Ingrediente
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.view.components.AvisoError
import com.example.myapplication.viewmodel.AdminRecetaFormViewModel

@Composable
fun AdminRecetaFormScreen(
    id: Int,
    onTerminar: () -> Unit,
    // Se llama después de guardar (para refrescar el resto de la app)
    onCambio: () -> Unit,
    vm: AdminRecetaFormViewModel = viewModel()
) {
    LaunchedEffect(id) { vm.cargar(id) }
    var selectorAbierto by remember { mutableStateOf(false) }

    if (vm.cargando) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    // No se pudieron traer los datos: no mostramos el formulario para no guardar algo incompleto
    vm.errorCarga?.let { mensaje ->
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            IconButton(onClick = onTerminar) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            AvisoError(mensaje) { vm.cargar(id) }
        }
        return
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onTerminar) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text(
                if (id == 0) "Nueva receta" else "Editar receta",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        OutlinedTextField(
            value = vm.titulo,
            onValueChange = { vm.titulo = it },
            label = { Text("Título") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = vm.descripcion,
            onValueChange = { vm.descripcion = it },
            label = { Text("Descripción") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = vm.tiempo,
            onValueChange = { vm.tiempo = it.filter(Char::isDigit).take(3) },
            label = { Text("Tiempo de preparación (min)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        // Categoría
        Text("Categoría", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        CategoriaReceta.entries.forEach { opcion ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().clickable { vm.categoria = opcion }
            ) {
                RadioButton(selected = vm.categoria == opcion, onClick = { vm.categoria = opcion })
                Text(opcion.etiquetaSingular)
            }
        }

        // Dificultad
        Text("Dificultad", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Row(Modifier.fillMaxWidth()) {
            listOf(1 to "Fácil", 2 to "Media", 3 to "Difícil").forEach { (valor, etiqueta) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).clickable { vm.dificultad = valor }
                ) {
                    RadioButton(selected = vm.dificultad == valor, onClick = { vm.dificultad = valor })
                    Text(etiqueta)
                }
            }
        }

        // Ingredientes
        Text("Ingredientes", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(
            "Escribe la cantidad, por ejemplo 60 ml, 1 unidad o A gusto.",
            style = MaterialTheme.typography.bodySmall,
            color = OurSourTextoSuave
        )
        vm.lineas.forEach { linea ->
            key(linea.ingredienteId) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        vm.nombreIngrediente(linea.ingredienteId),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(0.45f)
                    )
                    OutlinedTextField(
                        value = linea.cantidad,
                        onValueChange = { linea.cantidad = it },
                        label = { Text("Cantidad") },
                        singleLine = true,
                        modifier = Modifier.weight(0.55f)
                    )
                    IconButton(onClick = { vm.quitarIngrediente(linea) }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Quitar ingrediente",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
        OutlinedButton(
            onClick = { selectorAbierto = true },
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text(" Agregar ingrediente")
        }

        // Pasos
        Text("Preparación", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        vm.pasos.forEachIndexed { indice, texto ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = { vm.cambiarPaso(indice, it) },
                    label = { Text("Paso ${indice + 1}") },
                    maxLines = 4,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { vm.quitarPaso(indice) }, enabled = vm.pasos.size > 1) {
                    Icon(Icons.Filled.Delete, contentDescription = "Quitar paso")
                }
            }
        }
        OutlinedButton(
            onClick = vm::agregarPaso,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text(" Agregar paso")
        }

        vm.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(4.dp))
        Button(
            onClick = {
                vm.guardar {
                    onCambio()
                    onTerminar()
                }
            },
            enabled = !vm.guardando,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Guardar receta", style = MaterialTheme.typography.titleMedium)
        }
        TextButton(onClick = onTerminar, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Cancelar")
        }
    }

    if (selectorAbierto) {
        SelectorIngrediente(
            disponibles = vm.ingredientes.filter { i -> vm.lineas.none { it.ingredienteId == i.id } },
            onElegir = {
                vm.agregarIngrediente(it)
                selectorAbierto = false
            },
            onCerrar = { selectorAbierto = false }
        )
    }
}

@Composable
private fun SelectorIngrediente(
    disponibles: List<Ingrediente>,
    onElegir: (Ingrediente) -> Unit,
    onCerrar: () -> Unit
) {
    var busqueda by remember { mutableStateOf("") }
    val lista = disponibles
        .filter { busqueda.isBlank() || it.nombre.contains(busqueda.trim(), ignoreCase = true) }
        .sortedWith(compareBy({ it.categoria }, { it.nombre.lowercase() }))

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Agregar ingrediente") },
        text = {
            Column {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text("Buscar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.height(280.dp)) {
                    if (lista.isEmpty()) {
                        item { Text("No hay más ingredientes para agregar.", color = OurSourTextoSuave) }
                    }
                    items(lista, key = { it.id }) { ingrediente ->
                        Column(
                            Modifier.fillMaxWidth().clickable { onElegir(ingrediente) }.padding(vertical = 8.dp)
                        ) {
                            Text(ingrediente.nombre, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                ingrediente.categoria.etiqueta,
                                style = MaterialTheme.typography.bodySmall,
                                color = OurSourTextoSuave
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}