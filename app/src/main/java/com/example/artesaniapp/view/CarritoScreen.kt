package com.example.artesaniapp.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.artesaniapp.data.CatalogoProductos
import com.example.artesaniapp.model.LineaCarrito

@Composable
fun CarritoScreen(
    items: List<LineaCarrito>,
    ocupado: Boolean = false,
    error: String = "",
    onCantidad: (Int, Int) -> Unit = { _, _ -> },
    onEliminar: (Int) -> Unit = {},
    onVaciar: () -> Unit = {},
    onComprar: () -> Unit = {},
    onHome: () -> Unit = {},
    onInformacion: () -> Unit = {},
    onQr: () -> Unit = {},
    onBuscar: (String) -> Unit = {}
) {
    PantallaTienda("Mi carrito", onHome, {}, onInformacion, onQr, onBuscar) {
        if (items.isEmpty()) {
            Text("Tu carrito está vacío")
            Button(onClick = onHome, colors = coloresBotonTienda()) { Text("Ver artesanías") }
        } else {
            items.forEach { linea ->
                val producto = linea.producto
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.outlinedCardColors(containerColor = Color.White, contentColor = Color.Black)
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ImagenProducto(
                                producto.imagen, producto.imagenArchivo, producto.nombre,
                                modifier = Modifier.size(72.dp), escala = ContentScale.Fit
                            )
                            Column(Modifier.weight(1f)) {
                                Text(producto.nombre, fontWeight = FontWeight.Bold)
                                Text("${producto.precio} CLP por unidad")
                            }
                            IconButton(onClick = { onEliminar(producto.id) }, enabled = !ocupado) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar ${producto.nombre}", tint = Color(0xFF722F37))
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onCantidad(producto.id, -1) }, enabled = !ocupado && linea.cantidad > 1) {
                                Icon(Icons.Filled.Remove, contentDescription = "Restar ${producto.nombre}")
                            }
                            Text("Cantidad: ${linea.cantidad}")
                            IconButton(onClick = { onCantidad(producto.id, 1) }, enabled = !ocupado && linea.cantidad < 99) {
                                Icon(Icons.Filled.Add, contentDescription = "Sumar ${producto.nombre}")
                            }
                        }
                        Text("Subtotal: ${linea.subtotal} CLP", fontWeight = FontWeight.Medium)
                    }
                }
            }
            Text("Total: ${items.sumOf { it.subtotal.toLong() }} CLP", fontWeight = FontWeight.Bold)
            
            Button(onClick = onComprar, enabled = !ocupado, modifier = Modifier.fillMaxWidth(), colors = coloresBotonTienda()) {
                Text(if (ocupado) "Guardando…" else "Confirmar compra")
            }
            TextButton(onClick = onVaciar, enabled = !ocupado) {
                Text("Vaciar carrito", color = Color(0xFF722F37))
            }
        }
        if (error.isNotEmpty()) Text(error, color = Color(0xFFB3261E))
    }
}

@Composable
fun coloresBotonTienda() = ButtonDefaults.buttonColors(
    containerColor = Color(0xFF00008B), contentColor = Color.White
)

@Preview(showBackground = true)
@Composable
fun CarritoScreenPreview() {
    com.example.artesaniapp.ui.theme.ArtesaniAPPTheme {
        CarritoScreen(listOf(LineaCarrito(CatalogoProductos.productos.first(), 2)))
    }
}
