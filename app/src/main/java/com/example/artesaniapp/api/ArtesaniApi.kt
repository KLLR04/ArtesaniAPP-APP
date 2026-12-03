package com.example.artesaniapp.api

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

// ==========================================
// Endpoints del backend. Todas las rutas pasan por el API Gateway (puerto 8080).
// ==========================================
interface ArtesaniApi {

    // ---------- ms-usuario ----------
    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequest): LoginResponse

    @POST("api/usuarios/registro")
    suspend fun registrar(@Body datos: RegistroRequest): UsuarioApi

    @GET("api/usuarios/me")
    suspend fun miCuenta(): UsuarioApi

    @GET("api/usuarios")
    suspend fun listarUsuarios(): List<UsuarioApi>

    @PATCH("api/usuarios/{rut}/bloqueo")
    suspend fun cambiarBloqueo(@Path("rut") rut: Int, @Body datos: BloqueoRequest): UsuarioApi

    // ---------- ms-catalogo ----------
    @GET("api/productos")
    suspend fun listarProductos(): List<ProductoApi>

    @POST("api/productos")
    suspend fun crearProducto(@Body producto: ProductoApi): ProductoApi

    @PUT("api/productos/{id}")
    suspend fun actualizarProducto(@Path("id") id: Int, @Body producto: ProductoApi): ProductoApi

    @DELETE("api/productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Int): Response<Unit>

    @Multipart
    @POST("api/productos/{id}/imagen")
    suspend fun subirImagen(@Path("id") id: Int, @Part archivo: MultipartBody.Part): ProductoApi

    // ---------- ms-pedidos ----------
    @GET("api/carritos")
    suspend fun miCarrito(): CarritoApi

    @POST("api/carritos/productos")
    suspend fun agregarAlCarrito(@Body datos: AgregarCarritoRequest): CarritoApi

    @PUT("api/carritos/productos/{productoId}")
    suspend fun cambiarCantidad(@Path("productoId") productoId: Int, @Body datos: CantidadRequest): CarritoApi

    @DELETE("api/carritos/productos/{productoId}")
    suspend fun quitarDelCarrito(@Path("productoId") productoId: Int): CarritoApi

    @DELETE("api/carritos")
    suspend fun vaciarCarrito(): CarritoApi

    @POST("api/pedidos")
    suspend fun comprar(): PedidoApi

    @GET("api/pedidos")
    suspend fun misPedidos(): List<PedidoApi>

    @GET("api/pedidos/{id}")
    suspend fun pedido(@Path("id") id: Int): PedidoApi
}
