package com.example.artesaniapp.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.artesaniapp.data.CatalogoProductos
import com.example.artesaniapp.model.PedidoLocal
import com.example.artesaniapp.view.CarritoScreen
import com.example.artesaniapp.view.ConfirmacionScreen
import com.example.artesaniapp.view.DetalleProductoScreen
import com.example.artesaniapp.view.HomeScreen
import com.example.artesaniapp.view.InformacionScreen
import com.example.artesaniapp.view.QrScreen
import com.example.artesaniapp.view.RecuperacionScreen
import com.example.artesaniapp.view.loginScreen
import com.example.artesaniapp.viewmodel.TiendaViewModel
import com.example.artesaniapp.view.*

@Composable
fun AppNavigation(tienda: TiendaViewModel = viewModel()) {
    val navController = rememberNavController()
    val carrito by tienda.carrito.collectAsStateWithLifecycle()
    val pedidos by tienda.pedidos.collectAsStateWithLifecycle()
    val catalogo by tienda.catalogo.collectAsStateWithLifecycle()
    val articulos by tienda.articulos.collectAsStateWithLifecycle()
    val usuarios by tienda.usuarios.collectAsStateWithLifecycle()
    val esAdministrador = tienda.usuario?.let { it.administrador && !it.bloqueado } == true
    val esCliente = tienda.usuario?.let { !it.administrador && !it.bloqueado } == true
    var consulta by rememberSaveable { mutableStateOf("") }
    val entradaActual by navController.currentBackStackEntryAsState()

    LaunchedEffect(entradaActual) {
        tienda.limpiarAvisos()
        // Al abrir una pantalla con datos se piden actualizados al backend
        if (entradaActual?.destination?.route in setOf(Routes.HOME, Routes.CARRITO, Routes.INFORMACION,
                Routes.ADMIN, Routes.ADMIN_USUARIOS)) tienda.recargar()
    }

    fun abrirSesion(administrador: Boolean) {
        navController.navigate(if (administrador) Routes.ADMIN else Routes.HOME) {
            popUpTo(Routes.LOGIN)
            launchSingleTop = true
        }
    }
    fun salir() {
        if (tienda.ocupado) return
        tienda.cerrarSesion()
        consulta = ""
        navController.navigate(Routes.LOGIN) { popUpTo(navController.graph.id); launchSingleTop = true }
    }
    val rutasAdmin = setOf(Routes.ADMIN, Routes.ADMIN_USUARIOS, Routes.ADMIN_ARTICULO)
    val rutasCliente = setOf(Routes.HOME, Routes.QR, Routes.CARRITO, Routes.INFORMACION, Routes.PEDIDO, Routes.DETALLE_PRODUCTO)
    LaunchedEffect(entradaActual?.destination?.route, tienda.usuario) {
        val ruta = entradaActual?.destination?.route
        val destino = when {
            ruta in (rutasAdmin + rutasCliente) && tienda.usuario == null -> Routes.LOGIN
            ruta in rutasAdmin && !esAdministrador -> Routes.HOME
            ruta in rutasCliente && !esCliente -> Routes.ADMIN
            else -> null
        }
        if (destino != null) navController.navigate(destino) { popUpTo(navController.graph.id); launchSingleTop = true }
    }

    fun irAInicio() {
        consulta = ""
        navController.popBackStack(Routes.HOME, inclusive = false)
    }

    fun irASeccion(ruta: String) {
        if (navController.currentDestination?.route != ruta) {
            navController.navigate(ruta) {
                popUpTo(Routes.HOME)
                launchSingleTop = true
            }
        }
    }

    val abrirCarrito = { irASeccion(Routes.CARRITO) }
    val abrirInformacion = { irASeccion(Routes.INFORMACION) }
    val abrirQr = { navController.navigate(Routes.QR) { launchSingleTop = true } }
    val buscar: (String) -> Unit = { texto ->
        consulta = texto
        navController.popBackStack(Routes.HOME, inclusive = false)
    }

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN,
        // Transiciones entre pantallas: deslizar + desvanecer (300ms).
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) + fadeIn(tween(300))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) + fadeOut(tween(300))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) + fadeIn(tween(300))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) + fadeOut(tween(300))
        }
    ) {
        composable(Routes.LOGIN) {
            loginScreen(
                onIngresar = { correo, clave -> tienda.ingresar(correo, clave) { abrirSesion(it) } },
                onRecuperar = { navController.navigate(Routes.RECUPERACION) { launchSingleTop = true } },
                onRegistro = { navController.navigate(Routes.REGISTRO) { launchSingleTop = true } },
                ocupado = tienda.ocupado || !tienda.listo, error = tienda.error
            )
        }
        composable(Routes.REGISTRO) {
            RegistroUsuarioScreen(tienda.ocupado, tienda.error,
                { rut, nombre, correo, clave -> tienda.registrar(rut, nombre, correo, clave) { abrirSesion(false) } },
                { navController.popBackStack() })
        }
        composable(Routes.RECUPERACION) {
            RecuperacionScreen(onVolver = { navController.popBackStack() })
        }
        composable(Routes.HOME) {
            if (esCliente) HomeScreen(
                onOpenQr = abrirQr,
                onOpenProducto = { id ->
                    navController.navigate(Routes.detalleProducto(id)) { launchSingleTop = true }
                },
                onCarrito = abrirCarrito,
                onInformacion = abrirInformacion,
                consulta = consulta,
                onBuscar = buscar,
                catalogo = catalogo
            )
        }
        composable(Routes.QR) { if (esCliente) QrScreen(onBack = { irAInicio() }) }
        composable(
            Routes.DETALLE_PRODUCTO,
            arguments = listOf(navArgument("productoId") { type = NavType.IntType })
        ) { entrada ->
            val producto = catalogo.find { it.id == entrada.arguments?.getInt("productoId") }
            if (esCliente && producto != null) {
                DetalleProductoScreen(
                    nombre = producto.nombre, imagen = producto.imagen,
                    precio = producto.precio, descripcion = producto.descripcion,
                    onHome = { irAInicio() }, onOpenQr = abrirQr,
                    onCarrito = abrirCarrito, onInformacion = abrirInformacion,
                    onBuscar = buscar, onAgregar = { tienda.agregar(producto.id) },
                    ocupado = tienda.ocupado, mensaje = tienda.mensaje, error = tienda.error,
                    imagenArchivo = producto.imagenArchivo, categoria = producto.categoria
                )
            } else if (esCliente) {
                Text("Producto no encontrado")
            }
        }
        composable(Routes.CARRITO) {
            if (esCliente) CarritoScreen(
                items = carrito, ocupado = tienda.ocupado, error = tienda.error,
                onCantidad = { id, cambio -> tienda.cambiarCantidad(id, cambio) },
                onEliminar = { tienda.eliminar(it) }, onVaciar = { tienda.vaciar() },
                onComprar = {
                    tienda.confirmarCompra { id ->
                        navController.navigate(Routes.pedido(id)) {
                            popUpTo(Routes.HOME)
                            launchSingleTop = true
                        }
                    }
                },
                onHome = { irAInicio() }, onInformacion = abrirInformacion,
                onQr = abrirQr, onBuscar = buscar
            )
        }
        composable(Routes.INFORMACION) {
            if (esCliente) InformacionScreen(
                pedidos = pedidos,
                onPedido = { id -> navController.navigate(Routes.pedido(id)) { launchSingleTop = true } },
                onCerrarSesion = { salir() },
                onHome = { irAInicio() }, onCarrito = abrirCarrito,
                onQr = abrirQr, onBuscar = buscar,
                nombre = tienda.usuario?.nombre.orEmpty(), correo = tienda.usuario?.correo.orEmpty()
            )
        }
        composable(
            Routes.PEDIDO,
            arguments = listOf(navArgument("pedidoId") { type = NavType.LongType })
        ) { entrada ->
            val id = entrada.arguments?.getLong("pedidoId") ?: 0
            var pedido by remember(id) { mutableStateOf<PedidoLocal?>(null) }
            var cargando by remember(id) { mutableStateOf(true) }
            LaunchedEffect(id) {
                if (esCliente) try { pedido = tienda.buscarPedido(id) }
                catch (cancelacion: kotlinx.coroutines.CancellationException) { throw cancelacion }
                catch (_: Exception) { pedido = null }
                finally { cargando = false }
            }
            if (esCliente) ConfirmacionScreen(
                pedido = pedido, cargando = cargando,
                onHome = { irAInicio() }, onCarrito = abrirCarrito,
                onInformacion = abrirInformacion, onQr = abrirQr, onBuscar = buscar
            )
        }
        composable(Routes.ADMIN) {
            if (esAdministrador) MarcoAdministracion("Artículos de la tienda", tienda.ocupado,
                { navController.popBackStack(Routes.ADMIN, false) },
                { navController.navigate(Routes.ADMIN_USUARIOS) { launchSingleTop = true } }, { salir() }) {
                CatalogoAdministracion(articulos, tienda.ocupado, tienda.mensaje, tienda.error,
                    { navController.navigate(Routes.editarArticulo(0)) },
                    { navController.navigate(Routes.editarArticulo(it)) }, { tienda.eliminarArticulo(it) })
            }
        }
        composable(Routes.ADMIN_USUARIOS) {
            if (esAdministrador) MarcoAdministracion("Usuarios de la aplicación", tienda.ocupado,
                { navController.popBackStack(Routes.ADMIN, false) }, {}, { salir() }) {
                UsuariosAdministracion(usuarios, tienda.ocupado, tienda.mensaje, tienda.error) { correo, bloquear ->
                    tienda.bloquearUsuario(correo, bloquear)
                }
            }
        }
        composable(Routes.ADMIN_ARTICULO, arguments = listOf(navArgument("articuloId") { type = NavType.IntType })) { entrada ->
            val id = entrada.arguments?.getInt("articuloId") ?: 0
            if (esAdministrador) MarcoAdministracion(if (id == 0) "Crear artículo" else "Editar artículo", tienda.ocupado,
                { navController.popBackStack(Routes.ADMIN, false) },
                { navController.navigate(Routes.ADMIN_USUARIOS) { popUpTo(Routes.ADMIN); launchSingleTop = true } }, { salir() }) {
                if (id == 0 || articulos.any { it.id == id }) FormularioArticulo(articulos.find { it.id == id }, tienda.ocupado, tienda.error,
                    { articulo, imagen -> tienda.guardarArticulo(articulo, imagen) { navController.popBackStack(Routes.ADMIN, false) } },
                    { navController.popBackStack(Routes.ADMIN, false) })
                else Text("El artículo ya no existe")
            }
        }
    }
}
