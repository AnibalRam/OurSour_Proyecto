package com.example.myapplication.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // Emulador: 10.0.2.2 es el localhost del PC.
    // Celular físico: cambia por la IP de tu PC (ej. "http://192.168.1.50:8080/")
    // y agrégala también en res/xml/network_security_config.xml
    const val BASE_URL = "http://10.0.2.2:8080/"

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val usuarioApi: UsuarioApi by lazy { retrofit.create(UsuarioApi::class.java) }
    val ingredienteApi: IngredienteApi by lazy { retrofit.create(IngredienteApi::class.java) }
    val recetaApi: RecetaApi by lazy { retrofit.create(RecetaApi::class.java) }
    val productoApi: ProductoApi by lazy { retrofit.create(ProductoApi::class.java) }
    val compraApi: CompraApi by lazy { retrofit.create(CompraApi::class.java) }
}
