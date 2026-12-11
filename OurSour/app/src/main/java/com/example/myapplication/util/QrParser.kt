package com.example.myapplication.util

import com.example.myapplication.data.DatosFicticios
import com.example.myapplication.model.Producto

/**
 * Formato de los QR de Our Sour: "oursour:producto:<id>"
 * Ejemplo: "oursour:producto:1" -> Our Sour Limón.
 * Devuelve null si el texto no tiene ese formato o el producto no existe.
 */
fun productoDesdeQr(texto: String): Producto? {
    val partes = texto.trim().split(":")
    if (partes.size != 3 || partes[0] != "oursour" || partes[1] != "producto") return null
    val id = partes[2].toIntOrNull() ?: return null
    return DatosFicticios.productos.firstOrNull { it.id == id }
}
