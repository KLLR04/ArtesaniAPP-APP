package com.example.artesaniapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios_tienda")
data class UsuarioTienda(
    @PrimaryKey val correo: String,
    val nombre: String,
    val claveProtegida: String,
    val administrador: Boolean = false,
    val bloqueado: Boolean = false
)

@Entity(tableName = "articulos_tienda")
data class ArticuloTienda(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val categoria: String,
    val precio: Int,
    val descripcion: String = "",
    val imagenArchivo: String = "",
    val imagenBase: Int = 1
)

@Entity(tableName = "configuracion_tienda")
data class ConfiguracionTienda(@PrimaryKey val clave: String, val valor: String)

@Entity(tableName = "carritos_cuenta", primaryKeys = ["correo", "productoId"])
data class CarritoCuenta(val correo: String, val productoId: Int, val cantidad: Int)

@Entity(tableName = "pedidos_cuenta")
data class PedidoCuenta(@PrimaryKey val pedidoId: Long, val correo: String)
