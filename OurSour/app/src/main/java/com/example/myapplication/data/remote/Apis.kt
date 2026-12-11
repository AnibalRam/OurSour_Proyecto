package com.example.myapplication.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface UsuarioApi {
    @POST("api/usuarios/registro")
    suspend fun registro(@Body req: RegistroRequest): UsuarioResponse

    @POST("api/usuarios/login")
    suspend fun login(@Body req: LoginRequest): UsuarioResponse
}

interface IngredienteApi {
    @GET("api/ingredientes")
    suspend fun listar(): List<IngredienteResponse>

    @POST("api/ingredientes")
    suspend fun crear(@Body req: IngredienteRequest): IngredienteResponse

    @PUT("api/ingredientes/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body req: IngredienteRequest): IngredienteResponse

    // El backend responde 204 sin cuerpo
    @DELETE("api/ingredientes/{id}")
    suspend fun eliminar(@Path("id") id: Int): Response<Unit>
}

interface ProductoApi {
    @GET("api/productos")
    suspend fun listar(): List<ProductoResponse>

    @PUT("api/productos/{id}/stock")
    suspend fun actualizarStock(@Path("id") id: Int, @Body req: StockRequest): ProductoResponse
}

interface CompraApi {
    @POST("api/compras")
    suspend fun crear(@Body req: CompraRequest): CompraResponse

    // De la más reciente a la más antigua
    @GET("api/compras")
    suspend fun historial(@Query("usuarioId") usuarioId: Int): List<CompraResponse>
}

interface RecetaApi {
    @GET("api/recetas")
    suspend fun listar(): List<RecetaResponse>

    @GET("api/recetas/{id}")
    suspend fun obtener(@Path("id") id: Int): RecetaResponse

    @POST("api/recetas")
    suspend fun crear(@Body req: RecetaRequest): RecetaResponse

    @PUT("api/recetas/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body req: RecetaRequest): RecetaResponse

    @DELETE("api/recetas/{id}")
    suspend fun eliminar(@Path("id") id: Int): Response<Unit>
}
