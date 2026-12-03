package com.example.artesaniapp.view

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.artesaniapp.R

@Composable
fun DetalleProductoScreen(
    nombre: String,
    imagen: Int,
    precio: Int,
    descripcion: String,
    onHome: () -> Unit = {},
    onOpenQr: () -> Unit = {},
    onCarrito: () -> Unit = {},
    onInformacion: () -> Unit = {},
    onBuscar: (String) -> Unit = {},
    onAgregar: () -> Unit = {},
    ocupado: Boolean = false,
    mensaje: String = "",
    error: String = "",
    imagenArchivo: String = "",
    categoria: String = ""
) {
    Scaffold(
        containerColor = Color.White,
        contentColor = Color.Black,
        topBar = {
            BarraSuperiorTienda(onOpenQr = onOpenQr, onBuscar = onBuscar)
        },
        bottomBar = {
            BarraInferiorTienda(onHome = onHome, onCarrito = onCarrito, onInformacion = onInformacion)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            ImagenProducto(
                recurso = imagen,
                archivo = imagenArchivo,
                descripcion = nombre,
                escala = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            )
            Text(
                text = nombre
            )
            if (categoria.isNotBlank()) Text(text = categoria)

            Text(
                text = "$precio CLP"
            )

            Text(
                text = descripcion
            )
            Button(
                onClick = onAgregar,
                enabled = !ocupado,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00008B),
                    contentColor = Color.White
                )
            ) {
                Text(text = "Añadir al carrito")
            }
            if (mensaje.isNotEmpty()) {
                Text(text = mensaje, modifier = Modifier.padding(horizontal = 16.dp))
                TextButton(onClick = onCarrito) { Text("Ver carrito", color = Color(0xFF00008B)) }
            }
            if (error.isNotEmpty()) {
                Text(text = error, color = Color(0xFFB3261E), modifier = Modifier.padding(16.dp))
            }
            CalificacionesProducto()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetalleProductoScreenPreview() {
    com.example.artesaniapp.ui.theme.ArtesaniAPPTheme {
        DetalleProductoScreen(
            nombre = "Nombre del Producto",
            imagen = R.drawable.figura_madera,
            precio = 8000,
            descripcion = "Descripción del producto"
        )
    }
}
