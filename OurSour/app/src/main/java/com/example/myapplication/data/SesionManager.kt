package com.example.myapplication.data

import android.content.Context

class SesionManager(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    fun guardar(id: Int, mail: String, nombre: String, rol: String) {
        prefs.edit()
            .putInt("id", id)
            .putString("mail", mail)
            .putString("nombre", nombre)
            .putString("rol", rol)
            .apply()
    }

    fun cerrar() {
        prefs.edit().clear().apply()
    }

    val haySesion: Boolean
        get() = prefs.getString("mail", null) != null

    /** Id del usuario en el backend. 0 si la sesión se abrió antes de guardarlo (hay que iniciar sesión de nuevo). */
    val usuarioId: Int
        get() = prefs.getInt("id", 0)

    val nombre: String
        get() = prefs.getString("nombre", "") ?: ""

    val esAdmin: Boolean
        get() = prefs.getString("rol", "") == Roles.ADMIN
}