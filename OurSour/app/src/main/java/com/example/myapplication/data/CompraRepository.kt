package com.example.myapplication.data

import com.example.myapplication.data.remote.CompraApi
import com.example.myapplication.data.remote.CompraItemDto
import com.example.myapplication.data.remote.CompraRequest
import com.example.myapplication.data.remote.CompraResponse
import com.example.myapplication.data.remote.RetrofitClient

/**
 * Compras (pago simulado) contra el backend.
 * Si algo falla lanza una excepción (HttpException o IOException);
 * los ViewModels la convierten en mensaje con ErroresApi.mensaje(e).
 */
class CompraRepository(private val api: CompraApi = RetrofitClient.compraApi) {

    /**
     * carrito: productoId -> cantidad. Lanza HttpException 404 si el usuario no existe,
     * 409 si no hay stock suficiente, o 400 si algún dato no es válido.
     */
    suspend fun comprar(usuarioId: Int, carrito: Map<Int, Int>): CompraResponse =
        api.crear(CompraRequest(usuarioId, carrito.map { (productoId, cantidad) ->
            CompraItemDto(productoId, cantidad)
        }))

    /** Compras del usuario, la más reciente primero. */
    suspend fun historial(usuarioId: Int): List<CompraResponse> = api.historial(usuarioId)
}
