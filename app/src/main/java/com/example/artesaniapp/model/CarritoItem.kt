package com.example.artesaniapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Se guarda el identificador del producto y cuántas unidades hay en el carrito.
@Entity(tableName = "carrito")
data class CarritoItem(
    @PrimaryKey val productoId: Int,
    val cantidad: Int
)

data class LineaCarrito(val producto: Producto, val cantidad: Int) {
    val subtotal: Int get() = producto.precio * cantidad
}
