package com.example.myapplication.data.remote

import com.google.gson.Gson
import java.io.IOException
import retrofit2.HttpException

/** Convierte una excepción de red en un mensaje listo para mostrar al usuario. */
object ErroresApi {

    fun mensaje(e: Throwable): String = when (e) {
        // El servidor respondió con error (400, 401, 409...): usamos su mensaje
        is HttpException -> mensajeDelServidor(e) ?: "Error del servidor (${e.code()})"
        // No hubo respuesta: backend apagado, sin internet, IP incorrecta
        is IOException -> "No se pudo conectar con el servidor. Intenta otra vez"
        else -> "Ocurrió un error inesperado"
    }

    private fun mensajeDelServidor(e: HttpException): String? = try {
        val cuerpo = e.response()?.errorBody()?.string()
        Gson().fromJson(cuerpo, ErrorApi::class.java)?.mensaje
    } catch (_: Exception) {
        null
    }
}
