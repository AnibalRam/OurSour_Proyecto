package com.example.myapplication

import com.example.myapplication.data.DatosFicticios
import com.example.myapplication.data.MotorRecetas
import com.example.myapplication.model.CategoriaIngrediente
import com.example.myapplication.model.CategoriaReceta
import com.example.myapplication.model.IngredienteReceta
import com.example.myapplication.model.Receta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MotorRecetasTest {

    private fun receta(id: Int, vararg ingredientes: Int) = Receta(
        id = id, titulo = "R$id", categoria = CategoriaReceta.SOUR, descripcion = "",
        ingredientes = ingredientes.map { IngredienteReceta(it, "1") },
        pasos = emptyList()
    )

    @Test
    fun porcentaje_cuentaIngredientesDisponibles() {
        val r = receta(1, 1, 2, 3, 4)
        assertEquals(50, MotorRecetas.porcentaje(r, setOf(1, 2)))
        assertEquals(100, MotorRecetas.porcentaje(r, setOf(1, 2, 3, 4)))
        assertEquals(0, MotorRecetas.porcentaje(r, emptySet()))
    }

    @Test
    fun compatibles_filtraYOrdenaDeMayorAMenor() {
        val recetas = listOf(receta(1, 1, 2), receta(2, 3, 4), receta(3, 1, 5))
        val resultado = MotorRecetas.compatibles(recetas, setOf(1, 2))
        assertEquals(listOf(1, 3), resultado.map { it.first.id }) // la 2 no coincide
        assertEquals(100, resultado.first().second)
    }

    @Test
    fun faltantes_devuelveSoloLosQueNoTiene() {
        val r = receta(1, 1, 16)
        val faltantes = MotorRecetas.faltantes(r, setOf(1))
        assertEquals(1, faltantes.size)
        assertEquals(CategoriaIngrediente.OUR_SOUR, faltantes.first().categoria)
    }

    @Test
    fun datosFicticios_sonConsistentes() {
        val idsIngredientes = DatosFicticios.ingredientes.map { it.id }.toSet()
        // todos los ingredientes de cada receta existen en el catálogo
        DatosFicticios.recetas.forEach { r ->
            r.ingredientes.forEach { assertTrue(it.ingredienteId in idsIngredientes) }
        }
        // cada ingrediente Our Sour tiene un producto para comprar
        val conProducto = DatosFicticios.productos.map { it.ingredienteId }.toSet()
        DatosFicticios.ingredientes
            .filter { it.categoria == CategoriaIngrediente.OUR_SOUR }
            .forEach { assertTrue(it.id in conProducto) }
    }
}
