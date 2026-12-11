package com.example.myapplication.navigation
import com.example.myapplication.view.components.FondoOurSour
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.remember
import com.example.myapplication.view.AdminScreen
import com.example.myapplication.data.SesionManager
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.ui.theme.OurSourTextoSuave
import com.example.myapplication.view.ComprarScreen
import com.example.myapplication.view.EscanerQrScreen
import com.example.myapplication.view.ExplorarScreen
import com.example.myapplication.view.FavoritosScreen
import com.example.myapplication.view.HomeScreen
import com.example.myapplication.view.InventarioScreen
import com.example.myapplication.view.LoginScreen
import com.example.myapplication.view.MisComprasScreen
import com.example.myapplication.view.RecetaScreen
import com.example.myapplication.view.RecetasScreen
import com.example.myapplication.viewmodel.AppViewModel
import com.example.myapplication.view.RegistroScreen
import com.example.myapplication.view.AdminIngredientesScreen
import com.example.myapplication.view.AdminProductosScreen
import com.example.myapplication.view.AdminRecetaFormScreen
import com.example.myapplication.view.AdminRecetasScreen

/** Pestaña de la barra inferior: Inicio, Recetas, Inventario, Favoritos. */
private data class Pestana(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector,
    val iconoActivo: ImageVector,
    /** Rutas (patrones) que deben marcar esta pestaña como activa. */
    val rutasActivas: Set<String>
)

private val pestanas = listOf(
    Pestana(Routes.HOME, "Inicio", Icons.Outlined.Home, Icons.Filled.Home, setOf(Routes.HOME)),
    Pestana(
        Routes.recetas(Routes.MODO_CATEGORIAS), "Recetas", Icons.Outlined.LocalBar, Icons.Filled.LocalBar,
        setOf(Routes.RECETAS, Routes.EXPLORAR)
    ),
    Pestana(
        Routes.INVENTARIO, "Inventario", Icons.Outlined.Inventory2, Icons.Filled.Inventory2,
        setOf(Routes.INVENTARIO, Routes.ESCANEAR)
    ),
    Pestana(
        Routes.FAVORITOS, "Favoritos", Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite,
        setOf(Routes.FAVORITOS)
    )
)

// Pantallas donde se muestra la barra inferior (no en login ni en el detalle de receta)
private val rutasConBarra = setOf(
    Routes.HOME, Routes.RECETAS, Routes.INVENTARIO, Routes.FAVORITOS,
    Routes.EXPLORAR, Routes.COMPRAR, Routes.ESCANEAR
)

private fun NavController.irAPestana(ruta: String) {
    navigate(ruta) {
        // Las pestañas cuelgan de Inicio: "atrás" desde una pestaña vuelve a Inicio
        popUpTo(Routes.HOME) { inclusive = false }
        launchSingleTop = true
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val sesion = remember { SesionManager(navController.context) }
    // Se decide una sola vez al abrir la app
    val inicio = remember {
        when {
            !sesion.haySesion -> Routes.LOGIN
            sesion.esAdmin -> Routes.ADMIN
            else -> Routes.HOME
        }
    }
    // Estado compartido (inventario, favoritos, carrito), ligado a la Activity
    val appVm: AppViewModel = viewModel()

    val volver: () -> Unit = { navController.popBackStack() }

    val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route

    Box(Modifier.fillMaxSize()) {
    FondoOurSour()
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            if (rutaActual in rutasConBarra) {
                NavigationBar(containerColor = Color.White) {
                    pestanas.forEach { p ->
                        val activa = rutaActual in p.rutasActivas
                        NavigationBarItem(
                            selected = activa,
                            onClick = { if (!activa) navController.irAPestana(p.ruta) },
                            icon = { Icon(if (activa) p.iconoActivo else p.icono, contentDescription = p.etiqueta) },
                            label = { Text(p.etiqueta) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = OurSourTextoSuave,
                                unselectedTextColor = OurSourTextoSuave
                            )
                        )
                    }
                }
            }
        }
    ) { interior ->
        // En el detalle de receta la foto llega hasta arriba (bajo la barra de estado)
        val arriba = if (rutaActual == Routes.RECETA) 0.dp else interior.calculateTopPadding()

        NavHost(
            navController = navController,
            startDestination = inicio,
            modifier = Modifier.padding(top = arriba, bottom = interior.calculateBottomPadding())
        ) {

            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoginSuccess = { esAdmin ->
                        navController.navigate(if (esAdmin) Routes.ADMIN else Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onRegistroClick = { navController.navigate(Routes.REGISTRO) }
                )
            }

            composable(Routes.ADMIN) {
                AdminScreen(
                    nombre = sesion.nombre,
                    onRecetas = { navController.navigate(Routes.ADMIN_RECETAS) },
                    onIngredientes = { navController.navigate(Routes.ADMIN_INGREDIENTES) },
                    onProductos = { navController.navigate(Routes.ADMIN_PRODUCTOS) },
                    onLogout = {
                        sesion.cerrar()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.ADMIN) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.ADMIN_INGREDIENTES) {
                AdminIngredientesScreen(onBack = volver, onCambio = appVm::cargarIngredientes)
            }

            composable(Routes.ADMIN_PRODUCTOS) {
                AdminProductosScreen(onBack = volver)
            }

            composable(Routes.ADMIN_RECETAS) {
                AdminRecetasScreen(
                    onBack = volver,
                    onNueva = { navController.navigate(Routes.adminRecetaForm(0)) },
                    onEditar = { id -> navController.navigate(Routes.adminRecetaForm(id)) },
                    onCambio = appVm::cargarRecetas
                )
            }

            composable(
                route = Routes.ADMIN_RECETA_FORM,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                AdminRecetaFormScreen(
                    id = entry.arguments?.getInt("id") ?: 0,
                    onTerminar = volver,
                    onCambio = appVm::cargarRecetas
                )
            }

            composable(Routes.REGISTRO) {
                RegistroScreen(
                    onRegistroExitoso = volver,
                    onVolver = volver
                )
            }

            composable(Routes.HOME) {
                HomeScreen(
                    nombre = sesion.nombre,
                    recetas = appVm.recetas,
                    onInventario = { navController.irAPestana(Routes.INVENTARIO) },
                    onExplorar = { navController.navigate(Routes.EXPLORAR) },
                    onFavoritos = { navController.irAPestana(Routes.FAVORITOS) },
                    onComprar = { navController.navigate(Routes.COMPRAR) },
                    onEscanear = { navController.navigate(Routes.ESCANEAR) },
                    onReceta = { id -> navController.navigate(Routes.receta(id)) },
                    onLogout = {
                        sesion.cerrar()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.INVENTARIO) {
                InventarioScreen(
                    appVm = appVm,
                    onBuscarRecetas = { navController.navigate(Routes.recetas(Routes.MODO_TENGO)) }
                )
            }

            composable(Routes.EXPLORAR) {
                ExplorarScreen(
                    onConLoQueTengo = { navController.navigate(Routes.recetas(Routes.MODO_TENGO)) },
                    onCategoria = { c -> navController.navigate(Routes.recetas(Routes.modoCategoria(c))) }
                )
            }

            composable(
                route = Routes.RECETAS,
                arguments = listOf(navArgument("modo") { type = NavType.StringType })
            ) { entry ->
                RecetasScreen(
                    modo = entry.arguments?.getString("modo") ?: Routes.MODO_CATEGORIAS,
                    appVm = appVm,
                    onReceta = { id -> navController.navigate(Routes.receta(id)) }
                )
            }

            composable(
                route = Routes.RECETA,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                RecetaScreen(
                    id = entry.arguments?.getInt("id") ?: -1,
                    appVm = appVm,
                    onBack = volver,
                    onComprar = { navController.navigate(Routes.COMPRAR) }
                )
            }

            composable(Routes.FAVORITOS) {
                FavoritosScreen(
                    appVm = appVm,
                    onExplorar = { navController.navigate(Routes.EXPLORAR) },
                    onReceta = { id -> navController.navigate(Routes.receta(id)) }
                )
            }

            composable(Routes.COMPRAR) {
                ComprarScreen(
                    appVm = appVm,
                    usuarioId = sesion.usuarioId,
                    onMisCompras = { navController.navigate(Routes.MIS_COMPRAS) }
                )
            }

            composable(Routes.MIS_COMPRAS) {
                MisComprasScreen(onBack = volver)
            }

            composable(Routes.ESCANEAR) {
                EscanerQrScreen(appVm = appVm)
            }
        }
    }
    }
}
