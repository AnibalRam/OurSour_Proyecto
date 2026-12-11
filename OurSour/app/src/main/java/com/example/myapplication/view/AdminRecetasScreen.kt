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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.view.components.AvisoError
import com.example.myapplication.view.components.BarraBusqueda
import com.example.myapplication.viewmodel.AdminRecetasViewModel

private fun etiquetaDificultad(d: Int) = when (d) {
    1 -> "Fácil"
    3 -> "Difícil"
    else -> "Media"
}

@Composable
fun AdminRecetasScreen(
    onBack: () -> Unit,
    onNueva: () -> Unit,
    onEditar: (Int) -> Unit,
    // Se llama después de eliminar (para refrescar el resto de la app)
    onCambio: () -> Unit,
    vm: AdminRecetasViewModel = viewModel()
) {
    // Se ejecuta al entrar y cada vez que se vuelve desde el formulario
    LaunchedEffect(Unit) { vm.cargar() }
    var busqueda by rememberSaveable { mutableStateOf("") }

    val lista = vm.recetas
        .filter { busqueda.isBlank() || it.titulo.contains(busqueda.trim(), ignoreCase = true) }

    Column(Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text(
                "Recetas",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onNueva, shape = RoundedCornerShape(50)) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text(" Nueva")
            }
        }

        BarraBusqueda(busqueda, { busqueda = it }, "Buscar recetas")

        vm.errorCarga?.let { AvisoError(it, vm::cargar) }

        Text(
            text = if (lista.size == 1) "1 receta" else "${lista.size} recetas",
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
                        vm.cargando -> Text("Cargando recetas…", color = OurSourTextoSuave)
                        vm.errorCarga == null ->
                            Text("No encontramos recetas con ese nombre.", color = OurSourTextoSuave)
                    }
                }
            }
            items(lista, key = { it.id }) { receta ->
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
                            Text(receta.titulo, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${receta.categoria.etiquetaSingular} · ${receta.tiempoMin} min · " +
                                        etiquetaDificultad(receta.dificultad),
                                style = MaterialTheme.typography.bodySmall,
                                color = OurSourTextoSuave
                            )
                        }
                        IconButton(onClick = { onEditar(receta.id) }) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = "Editar",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { vm.pedirEliminar(receta) }) {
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

    vm.porEliminar?.let { receta ->
        AlertDialog(
            onDismissRequest = vm::cancelarEliminar,
            title = { Text("Eliminar receta") },
            text = {
                Text("¿Seguro que quieres eliminar \"${receta.titulo}\"? También se quitará de los favoritos.")
            },
            confirmButton = {
                TextButton(onClick = { vm.confirmarEliminar(onCambio) }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = vm::cancelarEliminar) { Text("Cancelar") } }
        )
    }

    // Aviso: no se pudo eliminar (por ejemplo, backend apagado)
    vm.mensaje?.let { texto ->
        AlertDialog(
            onDismissRequest = vm::cerrarMensaje,
            title = { Text("No se pudo eliminar") },
            text = { Text(texto) },
            confirmButton = { TextButton(onClick = vm::cerrarMensaje) { Text("Entendido") } }
        )
    }
}