package com.example.myapplication.model

import androidx.annotation.DrawableRes

enum class CategoriaIngrediente(val etiqueta: String) {
    OUR_SOUR("Productos Our Sour"),
    DESTILADO("Destilados"),
    FRUTA("Frutas"),
    JUGO("Jugos"),
    MIXER("Mixers"),
    OTRO("Otros")
}

enum class CategoriaReceta(val etiqueta: String, val etiquetaSingular: String) {
    SOUR("Sours", "Sour"),
    LONG_DRINK("Long drinks", "Long drink"),
    MOCKTAIL("Mocktails", "Mocktail")
}

data class Ingrediente(
    val id: Int,
    val nombre: String,
    val categoria: CategoriaIngrediente
)

data class IngredienteReceta(
    val ingredienteId: Int,
    val cantidad: String
)

data class Receta(
    val id: Int,
    val titulo: String,
    val categoria: CategoriaReceta,
    val descripcion: String,
    val ingredientes: List<IngredienteReceta>,
    val pasos: List<String>,
    val tiempoMin: Int = 10,
    /** 1 = Fácil, 2 = Media, 3 = Difícil */
    val dificultad: Int = 2
)

data class Producto(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val precio: Int,
    val stock: Int,
    val ingredienteId: Int,
    /** Ícono del sabor. Es solo de la interfaz: no se envía al backend. */
    @DrawableRes val icono: Int,
    val categoria: CategoriaProducto = CategoriaProducto.BASES
)

enum class CategoriaProducto(val etiqueta: String) {
    BASES("Bases"),
    MIXERS("Mixers"),
    ACCESORIOS("Accesorios")
}
