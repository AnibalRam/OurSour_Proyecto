package com.example.myapplication.data

import com.example.myapplication.model.Ingrediente
import com.example.myapplication.model.Receta

/**
 * Motor de sugerencia de recetas: compara los ingredientes disponibles
 * del usuario con los ingredientes de cada receta.
 */
object MotorRecetas {

    /** Porcentaje (0..100) de ingredientes de la receta que el usuario tiene. */
    fun porcentaje(receta: Receta, inventario: Set<Int>): Int {
        if (receta.ingredientes.isEmpty()) return 0
        val disponibles = receta.ingredientes.count { it.ingredienteId in inventario }
        return disponibles * 100 / receta.ingredientes.size
    }

    /** Recetas con al menos un ingrediente en común, de mayor a menor compatibilidad. */
    fun compatibles(recetas: List<Receta>, inventario: Set<Int>): List<Pair<Receta, Int>> =
        recetas
            .map { it to porcentaje(it, inventario) }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }

    /** Ingredientes de la receta que el usuario todavía no tiene. */
    fun faltantes(
        receta: Receta,
        inventario: Set<Int>,
        catalogo: List<Ingrediente> = DatosFicticios.ingredientes
    ): List<Ingrediente> =
        receta.ingredientes
            .filter { it.ingredienteId !in inventario }
            .mapNotNull { ri -> catalogo.find { it.id == ri.ingredienteId } }
}
