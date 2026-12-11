package com.example.myapplication.data

import com.example.myapplication.data.remote.RecetaApi
import com.example.myapplication.data.remote.RecetaIngredienteDto
import com.example.myapplication.data.remote.RecetaRequest
import com.example.myapplication.data.remote.RecetaResponse
import com.example.myapplication.data.remote.RetrofitClient
import com.example.myapplication.model.IngredienteReceta
import com.example.myapplication.model.Receta
import retrofit2.HttpException

/**
 * CRUD de recetas contra el backend (incluye sus ingredientes y pasos).
 * Si algo falla lanza una excepción (HttpException o IOException);
 * los ViewModels la convierten en mensaje con ErroresApi.mensaje(e).
 */
class RecetaRepository(private val api: RecetaApi = RetrofitClient.recetaApi) {

    suspend fun listar(): List<Receta> = api.listar().map { it.aModelo() }

    /** Lanza HttpException 404 si la receta no existe. */
    suspend fun obtener(id: Int): Receta = api.obtener(id).aModelo()

    /** Lanza HttpException 409 si el título ya existe, o 400 si algún dato no es válido. */
    suspend fun crear(receta: Receta): Receta = api.crear(receta.aRequest()).aModelo()

    /** Lanza HttpException 404 si no existe, 409 si el título lo usa otra receta, o 400. */
    suspend fun actualizar(id: Int, receta: Receta): Receta =
        api.actualizar(id, receta.aRequest()).aModelo()

    suspend fun eliminar(id: Int) {
        // Con Response<Unit> Retrofit no lanza la excepción solo: hay que revisar el código
        val respuesta = api.eliminar(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }

    private fun RecetaResponse.aModelo() = Receta(
        id = id,
        titulo = titulo,
        categoria = categoria,
        descripcion = descripcion,
        ingredientes = ingredientes.map { IngredienteReceta(it.ingredienteId, it.cantidad) },
        pasos = pasos,
        tiempoMin = tiempoMin,
        dificultad = dificultad
    )

    private fun Receta.aRequest() = RecetaRequest(
        titulo = titulo.trim(),
        categoria = categoria,
        descripcion = descripcion.trim(),
        ingredientes = ingredientes.map { RecetaIngredienteDto(it.ingredienteId, it.cantidad.trim()) },
        pasos = pasos.map { it.trim() }.filter { it.isNotEmpty() },
        tiempoMin = tiempoMin,
        dificultad = dificultad
    )
}
