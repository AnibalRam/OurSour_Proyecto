package com.example.myapplication.data

import com.example.myapplication.data.remote.LoginRequest
import com.example.myapplication.data.remote.RegistroRequest
import com.example.myapplication.data.remote.RetrofitClient
import com.example.myapplication.data.remote.UsuarioApi
import com.example.myapplication.data.remote.UsuarioResponse

/**
 * Login y registro contra el backend.
 * Si algo falla lanza una excepción (HttpException o IOException);
 * los ViewModels la convierten en mensaje con ErroresApi.mensaje(e).
 */
class UsuarioRepository(private val api: UsuarioApi = RetrofitClient.usuarioApi) {

    /** Lanza HttpException 401 si el correo o la contraseña son incorrectos. */
    suspend fun login(mail: String, pass: String): UsuarioResponse =
        api.login(LoginRequest(mail.trim(), pass))

    /** Lanza HttpException 409 si el correo ya está registrado. */
    suspend fun registrar(nombre: String, mail: String, pass: String): UsuarioResponse =
        api.registro(RegistroRequest(nombre.trim(), mail.trim(), pass))
}
