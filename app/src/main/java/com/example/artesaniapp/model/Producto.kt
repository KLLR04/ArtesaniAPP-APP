package com.example.artesaniapp.model

data class Producto(
    val id: Int,
    val nombre: String,
    val imagen: Int,
    val precio: Int,
    val descripcion: String,
    val categoria: String = "Artesanías",
    val imagenArchivo: String = ""
)
