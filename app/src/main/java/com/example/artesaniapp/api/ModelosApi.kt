package com.example.artesaniapp.api

// ==========================================
// JSON que intercambia la app con el backend (API Gateway).
// Los campos son opcionales para que un dato ausente no cierre la app.
// ==========================================

// ---------- ms-usuario ----------
data class LoginRequest(val email: String, val password: String)

data class LoginResponse(
    val token: String?,
    val numRut: Int?,
    val nombre: String?,
    val apellido: String?,
    val email: String?,
    val rol: String?,
    val administrador: Boolean?
)

data class RegistroRequest(
    val numRut: Int,
    val dvRut: String,
    val nombre: String,
    val email: String,
    val password: String
)

data class UsuarioApi(
    val numRut: Int?,
    val dvRut: String?,
    val nombre: String?,
    val apellido: String?,
    val email: String?,
    val rol: String?,
    val administrador: Boolean?,
    val bloqueado: Boolean?
)

data class BloqueoRequest(val bloqueado: Boolean)

// ---------- ms-catalogo ----------
data class CategoriaApi(
    val idCategoria: Int? = null,
    val nombre: String? = null,
    val descripcion: String? = null
)

data class ProductoApi(
    val idProducto: Int? = null,
    val nombre: String? = null,
    val descripcion: String? = null,
    val precio: Double? = null,
    val stock: Int? = null,
    val disponibilidad: String? = null,
    val imagenUrl: String? = null,
    val categoria: CategoriaApi? = null
)

// ---------- ms-pedidos ----------
data class AgregarCarritoRequest(val productoId: Int, val cantidad: Int)

data class CantidadRequest(val cantidad: Int)

data class DetalleCarritoApi(
    val productoId: Int?,
    val nombre: String?,
    val imagenUrl: String?,
    val precio: Double?,
    val cantidad: Int?,
    val subtotal: Double?
)

data class CarritoApi(
    val idCarrito: Int?,
    val productos: List<DetalleCarritoApi>?,
    val unidades: Int?,
    val total: Double?
)

data class DetallePedidoApi(
    val productoId: Int?,
    val nombre: String?,
    val imagenUrl: String?,
    val cantidad: Int?,
    val precioUnitario: Double?,
    val subtotal: Double?
)

data class PedidoApi(
    val idPedido: Int?,
    val usuarioNumRut: Int?,
    val fechaPedido: String?,
    val estado: String?,
    val totalAPagar: Double?,
    val unidades: Int?,
    val resumen: String?,
    val productos: List<DetallePedidoApi>?
)

// Cuerpo de error de Spring Boot
data class ErrorApi(val status: Int?, val error: String?, val message: String?)
