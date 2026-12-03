package com.example.artesaniapp.dao

import androidx.room.*
import com.example.artesaniapp.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AdministracionDao {
    @Query("SELECT * FROM usuarios_tienda WHERE correo = :correo")
    suspend fun buscarUsuario(correo: String): UsuarioTienda?
    @Query("SELECT * FROM usuarios_tienda WHERE correo = :correo")
    fun observarUsuario(correo: String): Flow<UsuarioTienda?>
    @Query("SELECT * FROM usuarios_tienda ORDER BY administrador DESC, nombre, correo")
    fun observarUsuarios(): Flow<List<UsuarioTienda>>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun crearUsuario(usuario: UsuarioTienda): Long
    @Query("UPDATE usuarios_tienda SET bloqueado = :bloqueado WHERE correo = :correo AND administrador = 0")
    suspend fun bloquearUsuario(correo: String, bloqueado: Boolean)
    @Query("SELECT * FROM articulos_tienda ORDER BY id")
    fun observarArticulos(): Flow<List<ArticuloTienda>>
    @Query("SELECT * FROM articulos_tienda ORDER BY id")
    suspend fun leerArticulos(): List<ArticuloTienda>
    @Query("SELECT * FROM articulos_tienda WHERE id = :id")
    suspend fun buscarArticulo(id: Int): ArticuloTienda?
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun crearArticulo(articulo: ArticuloTienda): Long
    @Update suspend fun actualizarArticulo(articulo: ArticuloTienda)
    @Query("DELETE FROM articulos_tienda WHERE id = :id")
    suspend fun borrarArticulo(id: Int)
    @Query("SELECT EXISTS(SELECT 1 FROM configuracion_tienda WHERE clave = 'inicializado')")
    suspend fun inicializado(): Boolean
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarConfiguracion(valor: ConfiguracionTienda)
    @Query("SELECT * FROM carritos_cuenta WHERE correo = :correo ORDER BY productoId")
    fun observarCarrito(correo: String): Flow<List<CarritoCuenta>>
    @Query("SELECT * FROM carritos_cuenta WHERE correo = :correo ORDER BY productoId")
    suspend fun leerCarrito(correo: String): List<CarritoCuenta>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarCarrito(item: CarritoCuenta)
    @Query("DELETE FROM carritos_cuenta WHERE correo = :correo AND productoId = :id")
    suspend fun quitarDelCarrito(correo: String, id: Int)
    @Query("DELETE FROM carritos_cuenta WHERE correo = :correo")
    suspend fun vaciarCarrito(correo: String)
    @Query("DELETE FROM carritos_cuenta WHERE productoId = :id")
    suspend fun quitarArticuloDeCarritos(id: Int)
    @Insert suspend fun guardarPedidoCuenta(pedido: PedidoCuenta)
    @Query("SELECT * FROM pedidos_cuenta WHERE correo = :correo")
    fun observarPedidosCuenta(correo: String): Flow<List<PedidoCuenta>>
    @Query("SELECT correo FROM pedidos_cuenta WHERE pedidoId = :id")
    suspend fun cuentaDelPedido(id: Long): String?
}
