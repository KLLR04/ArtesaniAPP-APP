package com.example.artesaniapp.repository

import android.content.Context
import android.net.Uri
import android.util.Patterns
import com.example.artesaniapp.api.*
import com.example.artesaniapp.data.CatalogoProductos
import com.example.artesaniapp.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.text.SimpleDateFormat
import java.util.Locale

// ==========================================
// Repositorio conectado al backend.
// Reemplaza a Room: los datos viven en MySQL y se leen por el API Gateway.
// Entrega los mismos modelos que ya usaban las pantallas.
// ==========================================
class TiendaApiRepository(context: Context) {

    private val imagenes = ImagenesArticulos(context.applicationContext)

    private val _usuario = MutableStateFlow<UsuarioTienda?>(null)
    val usuario: StateFlow<UsuarioTienda?> = _usuario.asStateFlow()

    private val _catalogo = MutableStateFlow<List<Producto>>(emptyList())
    val catalogo: StateFlow<List<Producto>> = _catalogo.asStateFlow()

    private val _articulos = MutableStateFlow<List<ArticuloTienda>>(emptyList())
    val articulos: StateFlow<List<ArticuloTienda>> = _articulos.asStateFlow()

    private val _usuarios = MutableStateFlow<List<UsuarioTienda>>(emptyList())
    val usuarios: StateFlow<List<UsuarioTienda>> = _usuarios.asStateFlow()

    private val _carrito = MutableStateFlow<List<LineaCarrito>>(emptyList())
    val carrito: StateFlow<List<LineaCarrito>> = _carrito.asStateFlow()

    private val _pedidos = MutableStateFlow<List<PedidoLocal>>(emptyList())
    val pedidos: StateFlow<List<PedidoLocal>> = _pedidos.asStateFlow()

    // La pantalla de usuarios trabaja con el correo; la API con el RUT
    private var rutPorCorreo: Map<String, Int> = emptyMap()

    private fun correo(texto: String) = texto.trim().lowercase(Locale.ROOT)

    // ==========================================
    // SESION
    // ==========================================
    suspend fun ingresar(email: String, clave: String): UsuarioTienda {
        require(email.isNotBlank() && clave.isNotBlank()) { "Ingresa tu correo y contraseña" }
        val respuesta = ClienteApi.llamar { login(LoginRequest(correo(email), clave)) }
        ClienteApi.token = respuesta.token
        val cuenta = UsuarioTienda(
            correo = respuesta.email.orEmpty(),
            nombre = nombreCompleto(respuesta.nombre, respuesta.apellido),
            claveProtegida = "",
            administrador = respuesta.administrador == true
        )
        _usuario.value = cuenta
        cargarDatosDeSesion()
        return cuenta
    }

    // El RUT se escribe como en Chile: 12.345.678-5
    suspend fun registrar(rut: String, nombre: String, email: String, clave: String): UsuarioTienda {
        val limpio = rut.replace(".", "").replace(" ", "").uppercase(Locale.ROOT)
        val partes = limpio.split("-")
        val numero = partes.getOrNull(0)?.toIntOrNull()
        val dv = partes.getOrNull(1).orEmpty()
        require(partes.size == 2 && numero != null && dv.length == 1) { "Ingresa el RUT con guion, por ejemplo 12.345.678-5" }
        require(nombre.trim().length in 2..80) { "Ingresa un nombre de 2 a 80 caracteres" }
        require(Patterns.EMAIL_ADDRESS.matcher(correo(email)).matches()) { "Ingresa un correo válido" }
        require(clave.length in 6..100) { "La contraseña debe tener entre 6 y 100 caracteres" }
        ClienteApi.llamar { registrar(RegistroRequest(numero, dv, nombre.trim(), correo(email), clave)) }
        return ingresar(email, clave)
    }

    fun cerrarSesion() {
        ClienteApi.token = null
        _usuario.value = null
        _carrito.value = emptyList()
        _pedidos.value = emptyList()
        _usuarios.value = emptyList()
    }

    // Revisa en el servidor si la cuenta sigue habilitada.
    // Devuelve false si el administrador la bloqueo.
    suspend fun cuentaSigueHabilitada(): Boolean = try {
        val cuenta = ClienteApi.llamar { miCuenta() }
        cuenta.bloqueado != true
    } catch (error: ErrorDeApi) {
        if (error.codigo == 401 || error.codigo == 403) false else true
    }

    private suspend fun cargarDatosDeSesion() {
        recargarCatalogo()
        if (_usuario.value?.administrador == true) recargarUsuarios()
        else { recargarCarrito(); recargarPedidos() }
    }

    private fun exigirCliente() {
        val cuenta = _usuario.value
        require(cuenta != null && !cuenta.administrador) { "Inicia sesión con una cuenta de cliente habilitada" }
    }

    private fun exigirAdministrador() {
        require(_usuario.value?.administrador == true) { "Acceso exclusivo del administrador" }
    }

    // ==========================================
    // CATALOGO
    // ==========================================
    suspend fun recargarCatalogo() {
        val productos = ClienteApi.llamar { listarProductos() }
        _articulos.value = productos.map(::aArticulo)
        _catalogo.value = _articulos.value.map(::aProducto)
    }

    // ==========================================
    // CARRITO (cliente)
    // ==========================================
    private fun cantidadActual(id: Int) = _carrito.value.find { it.producto.id == id }?.cantidad ?: 0

    suspend fun agregar(id: Int) {
        exigirCliente()
        require(cantidadActual(id) + 1 <= 99) { "Puedes añadir hasta 99 unidades por producto" }
        mostrarCarrito(ClienteApi.llamar { agregarAlCarrito(AgregarCarritoRequest(id, 1)) })
    }

    suspend fun cambiarCantidad(id: Int, cambio: Int) {
        exigirCliente()
        val actual = cantidadActual(id)
        if (actual == 0) return
        val nueva = actual + cambio
        require(nueva in 1..99) { "La cantidad debe estar entre 1 y 99" }
        mostrarCarrito(ClienteApi.llamar { cambiarCantidad(id, CantidadRequest(nueva)) })
    }

    suspend fun eliminar(id: Int) {
        exigirCliente()
        mostrarCarrito(ClienteApi.llamar { quitarDelCarrito(id) })
    }

    suspend fun vaciar() {
        exigirCliente()
        mostrarCarrito(ClienteApi.llamar { vaciarCarrito() })
    }

    suspend fun recargarCarrito() {
        mostrarCarrito(ClienteApi.llamar { miCarrito() })
    }

    private fun mostrarCarrito(carrito: CarritoApi) {
        _carrito.value = carrito.productos.orEmpty().map { linea ->
            val base = baseDeImagen(linea.imagenUrl)
            LineaCarrito(
                Producto(
                    id = linea.productoId ?: 0,
                    nombre = linea.nombre.orEmpty(),
                    imagen = recursoDeImagen(base),
                    precio = (linea.precio ?: 0.0).toInt(),
                    descripcion = "",
                    imagenArchivo = archivoDeImagen(linea.imagenUrl)
                ),
                linea.cantidad ?: 0
            )
        }
    }

    // ==========================================
    // COMPRA E HISTORIAL (cliente)
    // ==========================================
    suspend fun confirmarCompra(): Long {
        exigirCliente()
        check(_carrito.value.isNotEmpty()) { "El carrito está vacío" }
        val pedido = ClienteApi.llamar { comprar() }
        recargarCarrito()
        recargarPedidos()
        recargarCatalogo()
        return (pedido.idPedido ?: 0).toLong()
    }

    suspend fun recargarPedidos() {
        _pedidos.value = ClienteApi.llamar { misPedidos() }.map(::aPedido)
    }

    suspend fun buscarPedido(id: Long): PedidoLocal? {
        exigirCliente()
        return try {
            aPedido(ClienteApi.llamar { pedido(id.toInt()) })
        } catch (error: ErrorDeApi) {
            if (error.codigo == 404) null else throw error
        }
    }

    // ==========================================
    // ADMINISTRACION: ARTICULOS
    // ==========================================
    suspend fun guardar(articulo: ArticuloTienda, imagenElegida: Uri?): Int {
        exigirAdministrador()
        require(articulo.nombre.trim().length in 2..100) { "El nombre debe tener entre 2 y 100 caracteres" }
        require(articulo.categoria.trim().length in 1..60) { "Ingresa una categoría de hasta 60 caracteres" }
        require(articulo.precio in 1..10000000) { "Ingresa un precio entre 1 y 10000000 CLP" }
        require(articulo.id != 0 || imagenElegida != null) { "Selecciona una imagen para el artículo" }

        // La imagen se comprime en el telefono antes de subirla
        val archivoLocal = imagenElegida?.let { imagenes.importar(it) }
        try {
            val datos = ProductoApi(
                nombre = articulo.nombre.trim(),
                descripcion = articulo.descripcion.trim(),
                precio = articulo.precio.toDouble(),
                categoria = CategoriaApi(nombre = articulo.categoria.trim())
            )
            val guardado = if (articulo.id == 0) ClienteApi.llamar { crearProducto(datos) }
            else ClienteApi.llamar { actualizarProducto(articulo.id, datos) }
            val id = guardado.idProducto ?: 0

            val fichero = archivoLocal?.let { imagenes.archivo(it) }
            if (fichero != null) {
                val parte = MultipartBody.Part.createFormData(
                    "archivo", fichero.name, fichero.asRequestBody("image/jpeg".toMediaType()))
                try {
                    ClienteApi.llamar { subirImagen(id, parte) }
                } catch (error: Exception) {
                    // Un articulo nuevo sin imagen no se deja a medias
                    if (articulo.id == 0) try { ClienteApi.llamar { eliminarProducto(id) } } catch (_: Exception) { }
                    throw error
                }
            }
            recargarCatalogo()
            return id
        } finally {
            archivoLocal?.let { imagenes.borrar(it) }
        }
    }

    suspend fun eliminarArticulo(id: Int) {
        exigirAdministrador()
        val respuesta = ClienteApi.llamar { eliminarProducto(id) }
        if (!respuesta.isSuccessful && respuesta.code() != 404) {
            throw ErrorDeApi("No se pudo eliminar el artículo (${respuesta.code()})", respuesta.code())
        }
        recargarCatalogo()
    }

    // ==========================================
    // ADMINISTRACION: USUARIOS
    // ==========================================
    suspend fun recargarUsuarios() {
        val lista = ClienteApi.llamar { listarUsuarios() }
        rutPorCorreo = lista.filter { it.email != null && it.numRut != null }
            .associate { it.email!! to it.numRut!! }
        _usuarios.value = lista.map {
            UsuarioTienda(
                correo = it.email.orEmpty(),
                nombre = nombreCompleto(it.nombre, it.apellido),
                claveProtegida = "",
                administrador = it.administrador == true,
                bloqueado = it.bloqueado == true
            )
        }.sortedWith(compareByDescending<UsuarioTienda> { it.administrador }.thenBy { it.nombre })
    }

    suspend fun bloquear(email: String, bloquear: Boolean) {
        exigirAdministrador()
        val rut = requireNotNull(rutPorCorreo[email]) { "No se encontró el usuario" }
        ClienteApi.llamar { cambiarBloqueo(rut, BloqueoRequest(bloquear)) }
        recargarUsuarios()
    }

    // ==========================================
    // CONVERSIONES API -> MODELOS DE LA APP
    // ==========================================
    private fun nombreCompleto(nombre: String?, apellido: String?) =
        listOf(nombre.orEmpty(), apellido.orEmpty()).filter { it.isNotBlank() }.joinToString(" ")

    // Las imagenes iniciales son drawables de la app (ej. "figura_madera");
    // las que sube el administrador se descargan del backend.
    private val drawablesIniciales = mapOf(
        "figura_madera" to 1, "aves_madera" to 2, "mortero_marmol" to 3, "vasija_greda" to 4
    )

    private fun baseDeImagen(imagenUrl: String?): Int = drawablesIniciales[imagenUrl] ?: 1

    private fun recursoDeImagen(base: Int): Int =
        CatalogoProductos.buscarPorId(base)?.imagen ?: CatalogoProductos.productos.first().imagen

    private fun archivoDeImagen(imagenUrl: String?): String =
        if (imagenUrl != null && imagenUrl.startsWith("/")) ClienteApi.urlCompleta(imagenUrl) else ""

    private fun aArticulo(p: ProductoApi) = ArticuloTienda(
        id = p.idProducto ?: 0,
        nombre = p.nombre.orEmpty(),
        categoria = p.categoria?.nombre.orEmpty(),
        precio = (p.precio ?: 0.0).toInt(),
        descripcion = p.descripcion.orEmpty(),
        imagenArchivo = archivoDeImagen(p.imagenUrl),
        imagenBase = baseDeImagen(p.imagenUrl)
    )

    private fun aProducto(a: ArticuloTienda) = Producto(
        a.id, a.nombre, recursoDeImagen(a.imagenBase), a.precio, a.descripcion, a.categoria, a.imagenArchivo
    )

    private fun aPedido(p: PedidoApi): PedidoLocal {
        val lineas = p.productos.orEmpty()
        val primero = lineas.firstOrNull()
        // "2026-12-03" -> milisegundos (SimpleDateFormat funciona desde Android 7)
        val fecha = try {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(p.fechaPedido.orEmpty())?.time ?: 0L
        } catch (_: Exception) { 0L }
        return PedidoLocal(
            id = (p.idPedido ?: 0).toLong(),
            fecha = fecha,
            total = (p.totalAPagar ?: 0.0).toInt(),
            resumen = lineas.joinToString("\n") {
                "${it.cantidad ?: 0} × ${it.nombre ?: "Artículo"}: ${(it.subtotal ?: 0.0).toInt()} CLP"
            },
            unidades = p.unidades ?: lineas.sumOf { it.cantidad ?: 0 },
            nombreArticulo = primero?.nombre.orEmpty(),
            imagenArchivo = archivoDeImagen(primero?.imagenUrl),
            imagenBase = if (primero == null) 0 else baseDeImagen(primero.imagenUrl)
        )
    }
}
