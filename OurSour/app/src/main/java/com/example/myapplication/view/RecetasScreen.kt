package com.example.myapplication.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.DatosFicticios
import com.example.myapplication.data.MotorRecetas
import com.example.myapplication.model.CategoriaReceta
import com.example.myapplication.navigation.Routes
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.view.components.AvisoError
import com.example.myapplication.view.components.BarraBusqueda
import com.example.myapplication.view.components.ChipsFiltro
import com.example.myapplication.view.components.Encabezado
import com.example.myapplication.view.components.RecetaItem
import com.example.myapplication.viewmodel.AppViewModel

/**
 * Lista de recetas con búsqueda y filtro por categoría.
 * modo = "tengo" (solo las compatibles con el inventario), "categorias" (todas)
 * o "cat_<CATEGORIA>" (todas, con ese filtro ya aplicado).
 */
@Composable
fun RecetasScreen(
    modo: String,
    appVm: AppViewModel,
    onReceta: (Int) -> Unit
) {
    val soloLasQueTengo = modo == Routes.MODO_TENGO
    val categoriaInicial = CategoriaReceta.entries.firstOrNull { modo == Routes.modoCategoria(it) }

    // 0 = Todas, 1.. = categorías
    var chip by rememberSaveable(modo) {
        mutableStateOf(if (categoriaInicial == null) 0 else CategoriaReceta.entries.indexOf(categoriaInicial) + 1)
    }
    var busqueda by rememberSaveable { mutableStateOf("") }
    val categoria = CategoriaReceta.entries.getOrNull(chip - 1)

    val base = if (soloLasQueTengo) {
        MotorRecetas.compatibles(appVm.recetas, appVm.inventario)
    } else {
        appVm.recetas.map { it to MotorRecetas.porcentaje(it, appVm.inventario) }
    }
    val lista = base
        .filter { categoria == null || it.first.categoria == categoria }
        .filter { busqueda.isBlank() || it.first.titulo.contains(busqueda.trim(), ignoreCase = true) }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Encabezado(
                if (soloLasQueTengo) "Con lo que tengo" else "Recetas",
                if (soloLasQueTengo) "Recetas según tu inventario" else "Explora y crea sours increíbles."
            )
        }
        item { BarraBusqueda(busqueda, { busqueda = it }, "Buscar recetas") }
        item { ChipsFiltro(listOf("Todas") + CategoriaReceta.entries.map { it.etiqueta }, chip) { chip = it } }

        appVm.errorRecetas?.let { mensaje ->
            item { AvisoError(mensaje, appVm::cargarRecetas) }
        }

        if (lista.isEmpty() && appVm.errorRecetas == null) {
            item {
                Text(
                    if (soloLasQueTengo && busqueda.isBlank() && categoria == null)
                        "No hay recetas con tus ingredientes. Agrega más en \"Mis ingredientes\"."
                    else "No encontramos recetas con esos filtros.",
                    color = OurSourTextoSuave,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            items(lista, key = { it.first.id }) { (receta, porcentaje) ->
                Box(Modifier.padding(horizontal = 16.dp)) {
                    RecetaItem(
                        receta = receta,
                        porcentaje = porcentaje,
                        esFavorita = receta.id in appVm.favoritos,
                        onFavorito = { appVm.toggleFavorito(receta.id) }
                    ) { onReceta(receta.id) }
                }
            }
        }
    }
}
