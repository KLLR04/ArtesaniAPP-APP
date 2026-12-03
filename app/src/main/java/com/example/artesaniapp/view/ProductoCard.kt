package com.example.artesaniapp.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.artesaniapp.R
import com.example.artesaniapp.ui.theme.BordeSuave

@Composable
fun ProductCard(
    nombre: String,
    precio: Int,
    imagen: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    imagenArchivo: String = ""
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
            contentColor = Color.Black
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            // Marco uniforme: mismo cuadrado, fondo blanco, borde suave,
            // esquinas redondeadas y margen interno para cualquier imagen.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, BordeSuave, RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                ImagenProducto(
                    recurso = imagen,
                    archivo = imagenArchivo,
                    descripcion = nombre,
                    modifier = Modifier.fillMaxSize(),
                    escala = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = nombre,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$precio CLP",
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProductCardPreview() {
    com.example.artesaniapp.ui.theme.ArtesaniAPPTheme {
        ProductCard(
            nombre = "Nombre del Producto",
            precio = 8000,
            imagen = R.drawable.figura_madera,
            modifier = Modifier.width(180.dp)
        )
    }
}
