package com.example.myapplication.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.CompraRepository
import com.example.myapplication.data.IngredienteRepository
import com.example.myapplication.data.RecetaRepository
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.EscaneoEntity
import com.example.myapplication.data.local.FavoritoEntity
import com.example.myapplication.data.local.InventarioEntity
import com.example.myapplication.data.remote.CompraResponse
import com.example.myapplication.data.remote.ErroresApi
import com.example.myapplication.model.Ingrediente
import com.example.myapplication.model.Receta
import com.example.myapplication.util.productoDesdeQr
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Estado compartido entre pantallas (catálogo, inventario, favoritos y escaneos).
 * Ingredientes y recetas vienen del backend; inventario, favoritos y escaneos siguen en Room.
 */
class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.obtener(app)
    private val inventarioDao = db.inventarioDao()
    private val favoritoDao = db.favoritoDao()
    private val escaneoDao = db.escaneoDao()
    private val ingredienteRepo = IngredienteRepository()
    private val recetaRepo = RecetaRepository()
    private val compraRepo = CompraRepository()

    // Catálogo leído desde el backend
    var ingredientes by mutableStateOf(emptyList<Ingrediente>())
        private set

    var recetas by mutableStateOf(emptyList<Receta>())
        private set

    // Mensaje si no se pudieron traer los ingredientes (backend apagado, etc.)
    var errorIngredientes by mutableStateOf<String?>(null)
        private set

    // Mensaje si no se pudieron traer las recetas
    var errorRecetas by mutableStateOf<String?>(null)
        private set

    // false hasta que termina el primer intento de traer ingredientes y recetas
    var catalogoListo by mutableStateOf(false)
        private set

    private var ingredientesListos = false
    private var recetasListas = false

    var inventario by mutableStateOf(emptySet<Int>())
        private set

    var favoritos by mutableStateOf(emptySet<Int>())
        private set

    var escaneos by mutableStateOf(emptyList<EscaneoEntity>())
        private set

    // Resultado del último QR leído (se muestra en la pantalla del escáner)
    var mensajeQr by mutableStateOf<String?>(null)
        private set

    // Carrito de compra (productoId -> cantidad). Vive solo en memoria por ahora.
    var carrito by mutableStateOf(emptyMap<Int, Int>())
        private set

    // Compra en curso (pago simulado): estado de carga, error y última compra confirmada
    var comprando by mutableStateOf(false)
        private set

    var errorCompra by mutableStateOf<String?>(null)
        private set

    var compraRealizada by mutableStateOf<CompraResponse?>(null)
        private set

    private var ultimoTexto: String? = null
    private var ultimaLectura = 0L

    init {
        // Cada vez que cambia una tabla, Room emite y actualizamos el estado de Compose.
        viewModelScope.launch { inventarioDao.observar().collect { inventario = it.toSet() } }
        viewModelScope.launch { favoritoDao.observar().collect { favoritos = it.toSet() } }
        viewModelScope.launch { escaneoDao.ultimos().collect { escaneos = it } }

        // Catálogo: ingredientes y recetas vienen del backend
        cargarIngredientes()
        cargarRecetas()
    }

    /** Trae las recetas del backend. Se llama al iniciar, al reintentar y tras cambios del admin. */
    fun cargarRecetas() {
        viewModelScope.launch {
            try {
                recetas = recetaRepo.listar()
                errorRecetas = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Si falla se conserva la última lista que llegó (vacía si nunca cargó)
                errorRecetas = ErroresApi.mensaje(e)
            }
            recetasListas = true
            catalogoListo = ingredientesListos
        }
    }

    /** Trae los ingredientes del backend. Se llama al iniciar, al reintentar y tras cambios del admin. */
    fun cargarIngredientes() {
        viewModelScope.launch {
            try {
                ingredientes = ingredienteRepo.listar()
                errorIngredientes = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Si falla se conserva la última lista que llegó (vacía si nunca cargó)
                errorIngredientes = ErroresApi.mensaje(e)
            }
            ingredientesListos = true
            catalogoListo = recetasListas
        }
    }

    fun recetaPorId(id: Int): Receta? = recetas.find { it.id == id }

    fun ingredientePorId(id: Int): Ingrediente? = ingredientes.find { it.id == id }

    fun toggleInventario(ingredienteId: Int) {
        viewModelScope.launch {
            if (ingredienteId in inventario) inventarioDao.quitar(ingredienteId)
            else inventarioDao.agregar(InventarioEntity(ingredienteId))
        }
    }

    fun agregarAlCarrito(productoId: Int) {
        carrito = carrito + (productoId to ((carrito[productoId] ?: 0) + 1))
    }

    fun vaciarCarrito() {
        carrito = emptyMap()
    }

    /**
     * Confirma la compra (pago simulado) en el backend con el carrito actual.
     * Si sale bien vacía el carrito y deja la compra en compraRealizada; si falla, el carrito queda intacto.
     */
    fun confirmarCompra(usuarioId: Int) {
        if (comprando || carrito.isEmpty()) return
        if (usuarioId == 0) {
            // Sesión abierta antes de guardar el id del usuario
            errorCompra = "Cierra sesión y vuelve a entrar para poder comprar"
            return
        }
        comprando = true
        errorCompra = null
        viewModelScope.launch {
            try {
                compraRealizada = compraRepo.comprar(usuarioId, carrito)
                vaciarCarrito()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorCompra = ErroresApi.mensaje(e)
            }
            comprando = false
        }
    }

    fun limpiarErrorCompra() { errorCompra = null }

    fun cerrarCompraRealizada() { compraRealizada = null }

    fun toggleFavorito(recetaId: Int) {
        viewModelScope.launch {
            if (recetaId in favoritos) favoritoDao.quitar(recetaId)
            else favoritoDao.agregar(FavoritoEntity(recetaId))
        }
    }

    /** Se llama cada vez que la cámara detecta un QR. */
    fun procesarQr(texto: String) {
        val ahora = System.currentTimeMillis()
        // La cámara detecta el mismo QR muchas veces por segundo: ignoramos repetidos por 3 s.
        if (texto == ultimoTexto && ahora - ultimaLectura < 3000) return
        ultimoTexto = texto
        ultimaLectura = ahora

        val producto = productoDesdeQr(texto)
        if (producto != null) {
            viewModelScope.launch { inventarioDao.agregar(InventarioEntity(producto.ingredienteId)) }
            mensajeQr = "Escaneaste ${producto.nombre}: agregado a tu inventario"
        } else {
            mensajeQr = "Código no reconocido: $texto"
        }

        viewModelScope.launch {
            escaneoDao.insertar(
                EscaneoEntity(contenido = texto, fecha = ahora, reconocido = producto != null)
            )
        }
    }
}