package com.example.artesaniapp.data

import com.example.artesaniapp.R
import com.example.artesaniapp.model.Producto

object CatalogoProductos {
    val productos = listOf(
        Producto(
            id = 1,
            nombre = "Figura de madera",
            imagen = R.drawable.figura_madera,
            precio = 8000,
            descripcion = "Figura decorativa de madera.",
            categoria = "Madera"
        ),
        Producto(
            id = 2,
            nombre = "Aves de madera",
            imagen = R.drawable.aves_madera,
            precio = 8000,
            descripcion = "Figuras de aves de madera para decorar.",
            categoria = "Madera"
        ),
        Producto(
            id = 3,
            nombre = "Mortero de mármol",
            imagen = R.drawable.mortero_marmol,
            precio = 8000,
            descripcion = "Mortero de mármol para moler ingredientes.",
            categoria = "Piedra"
        ),
        Producto(
            id = 4,
            nombre = "Vasija de greda",
            imagen = R.drawable.vasija_greda,
            precio = 12000,
            descripcion = "Vasija de greda pintada a mano, artesanía chilena tradicional.",
            categoria = "Greda"
        )
    )

    fun buscarPorId(id: Int): Producto? = productos.firstOrNull { it.id == id }
}
