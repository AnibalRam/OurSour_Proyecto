package com.example.myapplication.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.IngredienteRepository
import com.example.myapplication.data.RecetaRepository
import com.example.myapplication.data.remote.ErroresApi
import com.example.myapplication.model.CategoriaReceta
import com.example.myapplication.model.Ingrediente
import com.example.myapplication.model.IngredienteReceta
import com.example.myapplication.model.Receta
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Una fila de ingrediente dentro del formulario: qué ingrediente y cuánto. */
class LineaIngrediente(val ingredienteId: Int, cantidadInicial: String = "") {
    var cantidad by mutableStateOf(cantidadInicial)
}

class AdminRecetaFormViewModel(app: Application) : AndroidViewModel(app) {

    private val recetaRepo = RecetaRepository()
    private val ingredienteRepo = IngredienteRepository()

    var cargando by mutableStateOf(true)
        private set
    var guardando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    // Error al traer los datos del backend (se muestra con botón Reintentar)
    var errorCarga by mutableStateOf<String?>(null)
        private set

    // Campos del formulario
    var titulo by mutableStateOf("")
    var descripcion by mutableStateOf("")
    var tiempo by mutableStateOf("10")
    var dificultad by mutableIntStateOf(2)
    var categoria by mutableStateOf(CategoriaReceta.SOUR)
    val lineas = mutableStateListOf<LineaIngrediente>()
    val pasos = mutableStateListOf<String>()

    // Catálogo de ingredientes para el selector
    var ingredientes by mutableStateOf(emptyList<Ingrediente>())
        private set

    private var recetasExistentes = emptyList<Receta>()
    private var idEdicion = 0
    private var cargadoId: Int? = null

    /** id = 0 prepara una receta nueva; otro id carga esa receta para editarla. */
    fun cargar(id: Int) {
        if (cargadoId == id) return // evita pisar lo que se está editando
        cargadoId = id
        idEdicion = id
        cargando = true
        errorCarga = null
        viewModelScope.launch {
            try {
                ingredientes = ingredienteRepo.listar()
                recetasExistentes = recetaRepo.listar()
                pasos.clear()
                lineas.clear()
                if (id != 0) {
                    val receta = recetaRepo.obtener(id)
                    titulo = receta.titulo
                    descripcion = receta.descripcion
                    tiempo = receta.tiempoMin.toString()
                    dificultad = receta.dificultad
                    categoria = receta.categoria
                    lineas.addAll(receta.ingredientes.map { LineaIngrediente(it.ingredienteId, it.cantidad) })
                    pasos.addAll(receta.pasos)
                }
                if (pasos.isEmpty()) pasos.add("")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorCarga = ErroresApi.mensaje(e)
                cargadoId = null // permite reintentar
            }
            cargando = false
        }
    }

    fun nombreIngrediente(id: Int): String =
        ingredientes.find { it.id == id }?.nombre ?: "Ingrediente $id"

    fun agregarIngrediente(ingrediente: Ingrediente) {
        lineas.add(LineaIngrediente(ingrediente.id))
    }

    fun quitarIngrediente(linea: LineaIngrediente) { lineas.remove(linea) }

    fun agregarPaso() { pasos.add("") }

    fun quitarPaso(indice: Int) {
        if (pasos.size > 1) pasos.removeAt(indice)
    }

    fun cambiarPaso(indice: Int, texto: String) {
        pasos[indice] = texto.replace("\n", " ")
    }

    fun guardar(onListo: () -> Unit) {
        val tituloLimpio = titulo.trim()
        val minutos = tiempo.trim().toIntOrNull()
        val pasosLimpios = pasos.map { it.trim() }.filter { it.isNotEmpty() }

        val problema = when {
            tituloLimpio.isBlank() -> "El título no puede estar vacío"
            recetasExistentes.any { it.id != idEdicion && it.titulo.equals(tituloLimpio, ignoreCase = true) } ->
                "Ya existe una receta con ese título"
            descripcion.isBlank() -> "Agrega una descripción"
            minutos == null || minutos !in 1..999 -> "El tiempo debe ser un número entre 1 y 999"
            lineas.isEmpty() -> "Agrega al menos un ingrediente"
            lineas.any { it.cantidad.isBlank() } -> "Completa la cantidad de todos los ingredientes"
            pasosLimpios.isEmpty() -> "Agrega al menos un paso"
            else -> null
        }
        if (problema != null) {
            error = problema
            return
        }

        error = null
        guardando = true
        viewModelScope.launch {
            try {
                val receta = Receta(
                    id = idEdicion,
                    titulo = tituloLimpio,
                    categoria = categoria,
                    descripcion = descripcion.trim(),
                    ingredientes = lineas.map { IngredienteReceta(it.ingredienteId, it.cantidad.trim()) },
                    pasos = pasosLimpios,
                    tiempoMin = minutos!!,
                    dificultad = dificultad
                )
                // El backend guarda la receta y sus ingredientes juntos (todo o nada)
                if (idEdicion == 0) recetaRepo.crear(receta)
                else recetaRepo.actualizar(idEdicion, receta)
                guardando = false
                onListo()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                guardando = false
                error = ErroresApi.mensaje(e)
            }
        }
    }
}
