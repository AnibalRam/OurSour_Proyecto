package com.example.myapplication.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.ProductoRepository
import com.example.myapplication.data.remote.ErroresApi
import com.example.myapplication.data.remote.ProductoResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class AdminProductosViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ProductoRepository()

    var productos by mutableStateOf(emptyList<ProductoResponse>())
        private set

    var cargando by mutableStateOf(true)
        private set

    // Error al traer la lista desde el backend (se muestra con botón Reintentar)
    var errorCarga by mutableStateOf<String?>(null)
        private set

    // Error que se muestra dentro del formulario (número inválido o error del servidor)
    var errorFormulario by mutableStateOf<String?>(null)
        private set

    var guardando by mutableStateOf(false)
        private set

    /** Recarga la lista. La pantalla la llama al abrirse y al reintentar. */
    fun cargar() {
        viewModelScope.launch { recargar() }
    }

    private suspend fun recargar() {
        try {
            productos = repo.listar()
            errorCarga = null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorCarga = ErroresApi.mensaje(e)
        }
        cargando = false
    }

    fun limpiarError() { errorFormulario = null }

    /** Cambia la cantidad disponible de un producto. El backend acepta de 0 a 9999. */
    fun guardarStock(id: Int, texto: String, onListo: () -> Unit) {
        if (guardando) return
        val stock = texto.trim().toIntOrNull()
        if (stock == null || stock !in 0..9999) {
            errorFormulario = "Escribe un número entre 0 y 9999"
            return
        }
        guardando = true
        viewModelScope.launch {
            try {
                repo.actualizarStock(id, stock)
                errorFormulario = null
                recargar()
                onListo()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorFormulario = ErroresApi.mensaje(e)
            }
            guardando = false
        }
    }
}
