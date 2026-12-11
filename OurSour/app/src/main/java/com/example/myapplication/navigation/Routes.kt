package com.example.myapplication.navigation

object Routes {
    const val ADMIN_INGREDIENTES = "admin/ingredientes"
    const val ADMIN_PRODUCTOS = "admin/productos"
    const val LOGIN = "login"
    const val HOME = "home"
    const val INVENTARIO = "inventario"
    const val EXPLORAR = "explorar"
    const val FAVORITOS = "favoritos"
    const val COMPRAR = "comprar"
    const val MIS_COMPRAS = "mis-compras"
    const val ESCANEAR = "escanear"

    const val RECETAS = "recetas/{modo}"
    const val RECETA = "receta/{id}"

    const val MODO_TENGO = "tengo"
    const val MODO_CATEGORIAS = "categorias"

    const val REGISTRO = "registro"

    /** Modo de la lista de recetas con una categoría ya filtrada. */
    fun modoCategoria(c: com.example.myapplication.model.CategoriaReceta) = "cat_${c.name}"

    fun recetas(modo: String) = "recetas/$modo"
    fun receta(id: Int) = "receta/$id"

    const val ADMIN = "admin"

    const val ADMIN_RECETAS = "admin/recetas"
    const val ADMIN_RECETA_FORM = "admin/recetas/form/{id}"

    fun adminRecetaForm(id: Int) = "admin/recetas/form/$id"
}
