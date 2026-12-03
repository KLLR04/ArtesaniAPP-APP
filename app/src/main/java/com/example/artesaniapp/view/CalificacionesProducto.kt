package com.example.artesaniapp.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CalificacionesProducto() {
    val opiniones = listOf(
        5 to "Me gustó el diseño y el acabado del artículo.",
        4 to "Una bonita pieza para decorar o regalar."
    )
    val promedio = opiniones.map { it.first }.average()
    val promedioTexto = promedio.toString().replace('.', ',')

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Calificaciones del artículo",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF722F37)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$promedioTexto / 5",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            EstrellasCalificacion(valor = promedio)
        }
        Text(
            text = "${opiniones.size} Opiniones",
            fontSize = 13.sp,
            color = Color.DarkGray
        )
        opiniones.forEachIndexed { indice, opinion ->
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Opinión ${indice + 1}",
                        fontWeight = FontWeight.Medium
                    )
                    EstrellasCalificacion(valor = opinion.first.toDouble())
                    Text(text = opinion.second)
                }
            }
        }
    }
}

@Composable
private fun EstrellasCalificacion(valor: Double) {
    Row(
        modifier = Modifier.semantics {
            contentDescription = "Calificación: ${valor.toString().replace('.', ',')} de 5 estrellas"
        },
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        repeat(5) { indice ->
            val estrella = when {
                valor >= indice + 1 -> Icons.Filled.Star
                valor >= indice + 0.5 -> Icons.AutoMirrored.Filled.StarHalf
                else -> Icons.Filled.StarBorder
            }
            Icon(
                imageVector = estrella,
                contentDescription = null,
                tint = Color(0xFF722F37),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalificacionesProductoPreview() {
    com.example.artesaniapp.ui.theme.ArtesaniAPPTheme {
        CalificacionesProducto()
    }
}
