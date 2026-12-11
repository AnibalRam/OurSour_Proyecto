package com.example.myapplication.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.RecetaRepository
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.remote.ErroresApi
import com.example.myapplication.model.Receta
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class AdminRecetasViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = RecetaRepository()
    private val favoritoDao = AppDatabase.obtener(app).favoritoDao()

    var recetas by mutableStateOf(emptyList<Receta>())
        private set

    var cargando by mutableStateOf(true)
        private set

    // Error al traer la lista desde el backend (se muestra con botón Reintentar)
    var errorCarga by mutableStateOf<String?>(null)
        private set

    // Receta pendiente de confirmar su borrado
    var porEliminar by mutableStateOf<Receta?>(null)
        private set

    // Aviso cuando una receta no se pudo borrar
    var mensaje by mutableStateOf<String?>(null)
        private set

    /** Recarga la lista. La pantalla la llama al abrirse (también al volver del formulario) y al reintentar. */
    fun cargar() {
        viewModelScope.launch { recargar() }
    }

    private suspend fun recargar() {
        try {
            recetas = repo.listar()
            errorCarga = null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorCarga = ErroresApi.mensaje(e)
        }
        cargando = false
    }

    fun pedirEliminar(receta: Receta) { porEliminar = receta }

    fun cancelarEliminar() { porEliminar = null }

    fun confirmarEliminar(onListo: () -> Unit) {
        val receta = porEliminar ?: return
        porEliminar = null
        viewModelScope.launch {
            try {
                // El backend borra la receta junto con sus ingredientes
                repo.eliminar(receta.id)
                favoritoDao.quitar(receta.id)
                recargar()
                onListo()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensaje = ErroresApi.mensaje(e)
            }
        }
    }

    fun cerrarMensaje() { mensaje = null }
}
