package com.example.myapplication.data.remote

import com.example.myapplication.model.CategoriaIngrediente
import com.example.myapplication.model.CategoriaReceta

// Objetos que viajan por la API. Los nombres coinciden con el JSON del backend.

// ----- Usuarios -----
data class RegistroRequest(val nombre: String, val mail: String, val pass: String)

data class LoginRequest(val mail: String, val pass: String)

data class UsuarioResponse(val id: Int, val nombre: String, val mail: String, val rol: String)

// ----- Ingredientes -----
data class IngredienteRequest(val nombre: String, val categoria: CategoriaIngrediente)

data class IngredienteResponse(val id: Int, val nombre: String, val categoria: CategoriaIngrediente)

// ----- Recetas -----
data class RecetaIngredienteDto(val ingredienteId: Int, val cantidad: String)

data class RecetaRequest(
    val titulo: String,
    val categoria: CategoriaReceta,
    val descripcion: String,
    val ingredientes: List<RecetaIngredienteDto>,
    val pasos: List<String>,
    val tiempoMin: Int,
    val dificultad: Int
)

data class RecetaResponse(
    val id: Int,
    val titulo: String,
    val categoria: CategoriaReceta,
    val descripcion: String,
    val ingredientes: List<RecetaIngredienteDto>,
    val pasos: List<String>,
    val tiempoMin: Int,
    val dificultad: Int
)

// ----- Productos (stock) -----
data class ProductoResponse(
    val id: Int,
    val nombre: String,
    val precio: Int,
    val stock: Int,
    val ingredienteId: Int?
)

data class StockRequest(val stock: Int)

// ----- Compras (pago simulado) -----
// El total y los precios los calcula el backend: la app solo envía qué compra y cuánto.
data class CompraItemDto(val productoId: Int, val cantidad: Int)

data class CompraRequest(val usuarioId: Int, val items: List<CompraItemDto>)

data class CompraItemResponse(
    val productoId: Int,
    val nombre: String,
    val ingredienteId: Int?,
    val cantidad: Int,
    val precioUnitario: Int,
    val subtotal: Int
)

data class CompraResponse(
    val id: Int,
    val usuarioId: Int,
    /** Fecha ISO, por ejemplo "2026-11-30T02:37:08.55". */
    val fecha: String,
    val total: Int,
    val estado: String,
    val items: List<CompraItemResponse>
)

// Error que devuelve el backend: { "status": 409, "mensaje": "..." }
data class ErrorApi(val status: Int?, val mensaje: String?)
