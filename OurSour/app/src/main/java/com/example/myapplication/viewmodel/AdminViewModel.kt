package com.example.myapplication.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.DatosFicticios
import com.example.myapplication.data.IngredienteRepository
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.remote.ErroresApi
import com.example.myapplication.model.CategoriaIngrediente
import com.example.myapplication.model.Ingrediente
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class AdminViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = IngredienteRepository()
    private val inventarioDao = AppDatabase.obtener(app).inventarioDao()

    var ingredientes by mutableStateOf(emptyList<Ingrediente>())
        private set

    var cargando by mutableStateOf(true)
        private set

    // Error al traer la lista desde el backend (se muestra con botón Reintentar)
    var errorCarga by mutableStateOf<String?>(null)
        private set

    // Error que se muestra dentro del formulario (nombre vacío, repetido o error del servidor)
    var errorFormulario by mutableStateOf<String?>(null)
        private set

    // Ingrediente pendiente de confirmar su borrado
    var porEliminar by mutableStateOf<Ingrediente?>(null)
        private set

    // Aviso cuando un ingrediente no se puede borrar
    var mensaje by mutableStateOf<String?>(null)
        private set

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch { recargar() }
    }

    private suspend fun recargar() {
        try {
            ingredientes = repo.listar()
            errorCarga = null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorCarga = ErroresApi.mensaje(e)
        }
        cargando = false
    }

    fun limpiarError() { errorFormulario = null }

    /** id = 0 crea un ingrediente nuevo; cualquier otro id edita el existente. */
    fun guardar(id: Int, nombre: String, categoria: CategoriaIngrediente, onListo: () -> Unit) {
        val limpio = nombre.trim()
        when {
            limpio.isBlank() ->
                errorFormulario = "El nombre no puede estar vacío"
            ingredientes.any { it.id != id && it.nombre.equals(limpio, ignoreCase = true) } ->
                errorFormulario = "Ya existe un ingrediente con ese nombre"
            else -> viewModelScope.launch {
                try {
                    if (id == 0) repo.crear(limpio, categoria)
                    else repo.actualizar(id, limpio, categoria)
                    errorFormulario = null
                    recargar()
                    onListo()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    errorFormulario = ErroresApi.mensaje(e)
                }
            }
        }
    }

    /** Pide confirmación, salvo que el ingrediente esté ligado a un producto de la tienda. */
    fun pedirEliminar(ingrediente: Ingrediente) {
        // Si alguna receta lo usa, lo rechaza el backend al confirmar (409)
        if (DatosFicticios.productos.any { it.ingredienteId == ingrediente.id }) {
            mensaje = "\"${ingrediente.nombre}\" está ligado a un producto Our Sour de la tienda."
        } else {
            porEliminar = ingrediente
        }
    }

    fun confirmarEliminar(onListo: () -> Unit) {
        val ingrediente = porEliminar ?: return
        porEliminar = null
        viewModelScope.launch {
            try {
                repo.eliminar(ingrediente.id)
                inventarioDao.quitar(ingrediente.id)
                recargar()
                onListo()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensaje = ErroresApi.mensaje(e)
            }
        }
    }

    fun cancelarEliminar() { porEliminar = null }

    fun cerrarMensaje() { mensaje = null }
}
