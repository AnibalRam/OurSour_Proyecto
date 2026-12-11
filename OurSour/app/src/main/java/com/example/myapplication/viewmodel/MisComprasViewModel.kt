package com.example.myapplication.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.CompraRepository
import com.example.myapplication.data.SesionManager
import com.example.myapplication.data.remote.CompraResponse
import com.example.myapplication.data.remote.ErroresApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class MisComprasViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = CompraRepository()
    private val sesion = SesionManager(app)

    var compras by mutableStateOf(emptyList<CompraResponse>())
        private set

    var cargando by mutableStateOf(true)
        private set

    // Error al traer el historial (se muestra con botón Reintentar)
    var error by mutableStateOf<String?>(null)
        private set

    /** Trae el historial del usuario con sesión iniciada. La pantalla lo llama al abrirse. */
    fun cargar() {
        val usuarioId = sesion.usuarioId
        if (usuarioId == 0) {
            error = "Cierra sesión y vuelve a entrar para ver tus compras"
            cargando = false
            return
        }
        viewModelScope.launch {
            try {
                compras = repo.historial(usuarioId)
                error = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = ErroresApi.mensaje(e)
            }
            cargando = false
        }
    }
}
