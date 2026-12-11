package com.example.myapplication.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.UsuarioRepository
import com.example.myapplication.data.remote.ErroresApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class RegistroViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = UsuarioRepository()

    var nombre by mutableStateOf("")
        private set
    var mail by mutableStateOf("")
        private set
    var pass by mutableStateOf("")
        private set
    var confirmar by mutableStateOf("")
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(false)
        private set

    fun cambiarNombre(valor: String) { nombre = valor; error = null }
    fun cambiarMail(valor: String) { mail = valor; error = null }
    fun cambiarPass(valor: String) { pass = valor; error = null }
    fun cambiarConfirmar(valor: String) { confirmar = valor; error = null }

    fun registrar(onExito: () -> Unit) {
        val nombreLimpio = nombre.trim()
        val correo = mail.trim()
        when {
            nombreLimpio.isBlank() || correo.isBlank() || pass.isBlank() || confirmar.isBlank() ->
                error = "Completa todos los campos"
            !Patterns.EMAIL_ADDRESS.matcher(correo).matches() ->
                error = "El correo no es válido"
            pass.length < 6 ->
                error = "La contraseña debe tener al menos 6 caracteres"
            pass != confirmar ->
                error = "Las contraseñas no coinciden"
            else -> viewModelScope.launch {
                cargando = true
                try {
                    repo.registrar(nombreLimpio, correo, pass)
                    onExito()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Si el correo ya existe, el backend responde 409 con su mensaje
                    error = ErroresApi.mensaje(e)
                }
                cargando = false
            }
        }
    }
}
