package com.example.myapplication.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.Roles
import com.example.myapplication.data.SesionManager
import com.example.myapplication.data.UsuarioRepository
import com.example.myapplication.data.remote.ErroresApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class LoginViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = UsuarioRepository()
    private val sesion = SesionManager(app)

    var mail by mutableStateOf("")
        private set
    var pass by mutableStateOf("")
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set

    fun cambiarMail(valor: String) { mail = valor; error = null }
    fun cambiarPass(valor: String) { pass = valor; error = null }

    fun iniciarSesion(onExito: (esAdmin: Boolean) -> Unit) {
        if (mail.isBlank() || pass.isBlank()) {
            error = "Completa correo y contraseña"
            return
        }
        viewModelScope.launch {
            cargando = true
            try {
                val usuario = repo.login(mail, pass)
                sesion.guardar(usuario.id, usuario.mail, usuario.nombre, usuario.rol)
                onExito(usuario.rol == Roles.ADMIN)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = ErroresApi.mensaje(e)
            }
            cargando = false
        }
    }
}
