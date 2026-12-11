package com.example.myapplication.data

import com.example.myapplication.data.remote.IngredienteApi
import com.example.myapplication.data.remote.IngredienteRequest
import com.example.myapplication.data.remote.IngredienteResponse
import com.example.myapplication.data.remote.RetrofitClient
import com.example.myapplication.model.CategoriaIngrediente
import com.example.myapplication.model.Ingrediente
import retrofit2.HttpException

/**
 * CRUD de ingredientes contra el backend.
 * Si algo falla lanza una excepción (HttpException o IOException);
 * los ViewModels la convierten en mensaje con ErroresApi.mensaje(e).
 */
class IngredienteRepository(private val api: IngredienteApi = RetrofitClient.ingredienteApi) {

    suspend fun listar(): List<Ingrediente> = api.listar().map { it.aModelo() }

    /** Lanza HttpException 409 si ya existe un ingrediente con ese nombre. */
    suspend fun crear(nombre: String, categoria: CategoriaIngrediente): Ingrediente =
        api.crear(IngredienteRequest(nombre.trim(), categoria)).aModelo()

    /** Lanza HttpException 404 si no existe, o 409 si el nombre ya lo usa otro ingrediente. */
    suspend fun actualizar(id: Int, nombre: String, categoria: CategoriaIngrediente): Ingrediente =
        api.actualizar(id, IngredienteRequest(nombre.trim(), categoria)).aModelo()

    /** Lanza HttpException 409 si alguna receta usa el ingrediente. */
    suspend fun eliminar(id: Int) {
        // Con Response<Unit> Retrofit no lanza la excepción solo: hay que revisar el código
        val respuesta = api.eliminar(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }

    private fun IngredienteResponse.aModelo() = Ingrediente(id, nombre, categoria)
}
