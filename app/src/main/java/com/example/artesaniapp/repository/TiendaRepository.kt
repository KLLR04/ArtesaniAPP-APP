package com.example.artesaniapp.repository

import androidx.room.withTransaction
import com.example.artesaniapp.data.CatalogoProductos
import com.example.artesaniapp.database.AppDatabase
import com.example.artesaniapp.model.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

@OptIn(ExperimentalCoroutinesApi::class)
class TiendaRepository(private val database: AppDatabase, private val acceso: AdministracionRepository? = null) {
    private val dao = database.tiendaDao()
    private val admin = database.administracionDao()
    val cuenta = MutableStateFlow("")

    fun convertir(articulo: ArticuloTienda): Producto = Producto(articulo.id, articulo.nombre,
        CatalogoProductos.buscarPorId(articulo.imagenBase)?.imagen ?: CatalogoProductos.productos.first().imagen,
        articulo.precio, articulo.descripcion, articulo.categoria, articulo.imagenArchivo)

    val catalogo = admin.observarArticulos().map { lista ->
        if (lista.isEmpty() && !admin.inicializado()) CatalogoProductos.productos else lista.map(::convertir)
    }
    private val filasCarrito = cuenta.flatMapLatest { correo ->
        if (correo.isEmpty()) dao.observarCarrito()
        else admin.observarCarrito(correo).map { lista -> lista.map { CarritoItem(it.productoId, it.cantidad) } }
    }
    val carrito = combine(filasCarrito, catalogo) { items, productos ->
        items.mapNotNull { item -> productos.find { it.id == item.productoId }?.let { LineaCarrito(it, item.cantidad) } }
    }
    val pedidos = cuenta.flatMapLatest { correo ->
        if (correo.isEmpty()) dao.observarPedidos()
        else combine(dao.observarPedidos(), admin.observarPedidosCuenta(correo)) { lista, cuentas ->
            lista.filter { pedido -> cuentas.any { it.pedidoId == pedido.id } }
        }
    }

    private suspend fun producto(id: Int): Producto {
        val articulo = admin.buscarArticulo(id)
        if (articulo != null) return convertir(articulo)
        require(!admin.inicializado()) { "El artículo ya no está disponible" }
        return requireNotNull(CatalogoProductos.buscarPorId(id)) { "El producto no existe" }
    }
    private suspend fun filas(): List<CarritoItem> = if (cuenta.value.isEmpty()) dao.leerCarrito()
        else admin.leerCarrito(cuenta.value).map { CarritoItem(it.productoId, it.cantidad) }

    suspend fun agregar(id: Int) = database.withTransaction {
        acceso?.exigirCliente()
        producto(id)
        val cantidad = (filas().find { it.productoId == id }?.cantidad ?: 0) + 1
        require(cantidad <= 99) { "Puedes añadir hasta 99 unidades por producto" }
        if (cuenta.value.isEmpty()) dao.guardarItem(CarritoItem(id, cantidad))
        else admin.guardarCarrito(CarritoCuenta(cuenta.value, id, cantidad))
    }
    suspend fun cambiarCantidad(id: Int, cambio: Int) = database.withTransaction {
        acceso?.exigirCliente()
        producto(id)
        val item = filas().find { it.productoId == id } ?: return@withTransaction
        val cantidad = item.cantidad + cambio
        require(cantidad in 1..99) { "La cantidad debe estar entre 1 y 99" }
        if (cuenta.value.isEmpty()) dao.guardarItem(CarritoItem(id, cantidad))
        else admin.guardarCarrito(CarritoCuenta(cuenta.value, id, cantidad))
    }
    suspend fun eliminar(id: Int) {
        acceso?.exigirCliente()
        if (cuenta.value.isEmpty()) dao.eliminarItem(id) else admin.quitarDelCarrito(cuenta.value, id)
    }
    suspend fun vaciar() {
        acceso?.exigirCliente()
        if (cuenta.value.isEmpty()) dao.vaciarCarrito() else admin.vaciarCarrito(cuenta.value)
    }
    suspend fun buscarPedido(id: Long): PedidoLocal? {
        acceso?.exigirCliente()
        require(cuenta.value.isEmpty() || admin.cuentaDelPedido(id) == cuenta.value) { "No puedes acceder a este pedido" }
        return dao.buscarPedido(id)
    }

    // Las dos operaciones se completan juntas: guardar el pedido y vaciar el carrito.
    suspend fun confirmarCompra(): Long = database.withTransaction {
        acceso?.exigirCliente()
        val items = filas()
        check(items.isNotEmpty()) { "El carrito está vacío" }
        val lineas = items.map { item ->
            val producto = producto(item.productoId)
            LineaCarrito(producto, item.cantidad)
        }
        val total = lineas.sumOf { it.subtotal.toLong() }
        require(total <= Int.MAX_VALUE) { "El total supera el límite permitido por compra" }
        val pedido = PedidoLocal(
            fecha = System.currentTimeMillis(),
            total = total.toInt(),
            resumen = lineas.joinToString("\n") {
                "${it.cantidad} × ${it.producto.nombre}: ${it.subtotal} CLP"
            },
            unidades = lineas.sumOf { it.cantidad },
            nombreArticulo = lineas.first().producto.nombre,
            imagenArchivo = lineas.first().producto.imagenArchivo,
            imagenBase = CatalogoProductos.productos.find { it.imagen == lineas.first().producto.imagen }?.id ?: 0
        )
        val pedidoId = dao.guardarPedido(pedido)
        if (cuenta.value.isNotEmpty()) admin.guardarPedidoCuenta(PedidoCuenta(pedidoId, cuenta.value))
        vaciar()
        pedidoId
    }
}
