package com.example.myapplication.data

import com.example.myapplication.data.remote.ProductoApi
import com.example.myapplication.data.remote.ProductoResponse
import com.example.myapplication.data.remote.RetrofitClient
import com.example.myapplication.data.remote.StockRequest

/**
 * Productos de la tienda y su stock contra el backend.
 * Si algo falla lanza una excepción (HttpException o IOException);
 * los ViewModels la convierten en mensaje con ErroresApi.mensaje(e).
 */
class ProductoRepository(private val api: ProductoApi = RetrofitClient.productoApi) {

    suspend fun listar(): List<ProductoResponse> = api.listar()

    /** Lanza HttpException 404 si el producto no existe, o 400 si el stock no es válido (0 a 9999). */
    suspend fun actualizarStock(id: Int, stock: Int): ProductoResponse =
        api.actualizarStock(id, StockRequest(stock))
}
