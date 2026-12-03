package com.example.artesaniapp.navigation

//Aca se definiran las rutas con las que trabajara el programa
//Routes guardará los nombres con los que identificaremos cada pantalla dentro de la navegación
//login/home

object Routes {
    val LOGIN = "login"
    val HOME = "home"
    val QR = "qr"
    val CARRITO = "carrito"
    val INFORMACION = "informacion"
    val RECUPERACION = "recuperacion"
    val PEDIDO = "pedido/{pedidoId}"
    val DETALLE_PRODUCTO = "detalle/{productoId}"
    val REGISTRO = "registro"
    val ADMIN = "admin"
    val ADMIN_USUARIOS = "admin/usuarios"
    val ADMIN_ARTICULO = "admin/articulo/{articuloId}"

    fun detalleProducto(productoId: Int) = "detalle/$productoId"
    fun pedido(pedidoId: Long) = "pedido/$pedidoId"
    fun editarArticulo(id: Int) = "admin/articulo/$id"
}
