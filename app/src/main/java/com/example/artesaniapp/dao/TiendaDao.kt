package com.example.artesaniapp.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.artesaniapp.model.CarritoItem
import com.example.artesaniapp.model.PedidoLocal
import kotlinx.coroutines.flow.Flow

@Dao
interface TiendaDao {
    @Query("SELECT * FROM carrito ORDER BY productoId")
    fun observarCarrito(): Flow<List<CarritoItem>>

    @Query("SELECT * FROM carrito ORDER BY productoId")
    suspend fun leerCarrito(): List<CarritoItem>

    @Query("SELECT * FROM carrito WHERE productoId = :id")
    suspend fun buscarItem(id: Int): CarritoItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarItem(item: CarritoItem)

    @Query("DELETE FROM carrito WHERE productoId = :id")
    suspend fun eliminarItem(id: Int)

    @Query("DELETE FROM carrito")
    suspend fun vaciarCarrito()

    @Transaction
    suspend fun agregarProducto(id: Int) {
        val cantidad = buscarItem(id)?.cantidad ?: 0
        require(cantidad < 99) { "Puedes añadir hasta 99 unidades por producto" }
        guardarItem(CarritoItem(id, cantidad + 1))
    }

    @Transaction
    suspend fun cambiarCantidad(id: Int, cambio: Int) {
        val item = buscarItem(id) ?: return
        val cantidad = item.cantidad + cambio
        require(cantidad in 1..99) { "La cantidad debe estar entre 1 y 99" }
        guardarItem(item.copy(cantidad = cantidad))
    }

    @Query("SELECT * FROM pedidos ORDER BY id DESC")
    fun observarPedidos(): Flow<List<PedidoLocal>>

    @Query("SELECT * FROM pedidos WHERE id = :id")
    suspend fun buscarPedido(id: Long): PedidoLocal?

    @Insert
    suspend fun guardarPedido(pedido: PedidoLocal): Long

    @Query("SELECT COUNT(*) FROM pedidos WHERE imagenArchivo = :archivo")
    suspend fun pedidosConImagen(archivo: String): Int
}
