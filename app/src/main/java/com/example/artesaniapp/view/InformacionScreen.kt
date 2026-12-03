package com.example.artesaniapp.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.artesaniapp.R
import com.example.artesaniapp.data.CatalogoProductos
import com.example.artesaniapp.model.PedidoLocal
import com.example.artesaniapp.ui.theme.*

@Composable
fun InformacionScreen(
    pedidos: List<PedidoLocal>,
    onPedido: (Long) -> Unit = {},
    onCerrarSesion: () -> Unit = {},
    onHome: () -> Unit = {},
    onCarrito: () -> Unit = {},
    onQr: () -> Unit = {},
    onBuscar: (String) -> Unit = {},
    nombre: String = "",
    correo: String = ""
) {
    PantallaTienda("Mi cuenta", onHome, onCarrito, {}, onQr, onBuscar) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(96.dp).clip(CircleShape).background(Vino),
                contentAlignment = Alignment.Center
            ) {
                val inicial = nombre.trim().firstOrNull()?.uppercaseChar()?.toString().orEmpty()
                if (inicial.isNotEmpty()) {
                    Text(inicial, color = FondoBlanco, fontWeight = FontWeight.Bold, fontSize = 44.sp)
                } else {
                    Icon(
                        Icons.Filled.AccountCircle,
                        contentDescription = "Imagen de la cuenta",
                        tint = FondoBlanco,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(nombre.ifBlank { "Mi cuenta" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(correo, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
            }
        }
        Text("Compras recientes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Vino)
        if (pedidos.isEmpty()) Text("Todavía no tienes compras realizadas", color = TextoSecundario)
        pedidos.sortedWith(compareByDescending<PedidoLocal> { it.fecha }.thenByDescending { it.id }).forEach { pedido ->
            OutlinedCard(
                modifier = Modifier.fillMaxWidth().clickable { onPedido(pedido.id) },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BordeSuave),
                colors = CardDefaults.outlinedCardColors(containerColor = FondoBlanco, contentColor = TextoPrincipal)
            ) {
                Row(
                    Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FondoBlanco)
                            .border(1.dp, BordeSuave, RoundedCornerShape(12.dp))
                            .padding(6.dp)
                    ) {
                        ImagenProducto(
                            recurso = CatalogoProductos.buscarPorId(pedido.imagenBase)?.imagen ?: R.drawable.ic_compra,
                            archivo = pedido.imagenArchivo,
                            descripcion = "Artículo del pedido #${pedido.id}",
                            modifier = Modifier.fillMaxSize(),
                            escala = ContentScale.Fit
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(pedido.nombreArticulo.ifBlank { "Compra de artesanías" },
                            style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("Pedido #${pedido.id}", style = MaterialTheme.typography.bodyMedium)
                        Text(fechaPedido(pedido.fecha), style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                        Text("${pedido.unidades} ${if (pedido.unidades == 1) "unidad" else "unidades"} · ${pedido.total} CLP", fontWeight = FontWeight.Bold)
                        Text("Ver detalle", style = MaterialTheme.typography.labelLarge, color = AzulAccion)
                    }
                }
            }
        }
        Button(onClick = onCerrarSesion, modifier = Modifier.fillMaxWidth(), colors = coloresBotonTienda()) {
            Text("Cerrar sesión")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun InformacionScreenPreview() {
    ArtesaniAPPTheme {
        InformacionScreen(
            listOf(PedidoLocal(1, System.currentTimeMillis(), 8000, "1 × Figura de madera: 8000 CLP", 1,
                nombreArticulo = "Figura de madera", imagenBase = 1)),
            nombre = "Ale",
            correo = "ale@artesaniapp.cl"
        )
    }
}

