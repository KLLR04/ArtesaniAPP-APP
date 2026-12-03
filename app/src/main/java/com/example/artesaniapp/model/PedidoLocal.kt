package com.example.artesaniapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "pedidos")
data class PedidoLocal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fecha: Long,
    val total: Int,
    val resumen: String,
    val unidades: Int,
    @ColumnInfo(defaultValue = "''") val nombreArticulo: String = "",
    @ColumnInfo(defaultValue = "''") val imagenArchivo: String = "",
    @ColumnInfo(defaultValue = "0") val imagenBase: Int = 0
)
