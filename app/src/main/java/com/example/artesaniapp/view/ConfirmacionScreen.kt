package com.example.artesaniapp.view

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.artesaniapp.model.PedidoLocal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ConfirmacionScreen(
    pedido: PedidoLocal?,
    cargando: Boolean = false,
    onHome: () -> Unit = {},
    onCarrito: () -> Unit = {},
    onInformacion: () -> Unit = {},
    onQr: () -> Unit = {},
    onBuscar: (String) -> Unit = {}
) {
    PantallaTienda("Detalle del pedido", onHome, onCarrito, onInformacion, onQr, onBuscar) {
        if (cargando) {
            Text("Cargando pedido…")
        } else if (pedido == null) {
            Text("No se encontró este pedido en el dispositivo.")
        } else {
            Text("¡Pedido confirmado!", fontWeight = FontWeight.Bold)
            Text("Pedido #${pedido.id}")
            Text(fechaPedido(pedido.fecha))
            Text(pedido.resumen)
            Text("Unidades: ${pedido.unidades}")
            Text("Total del pedido: ${pedido.total} CLP", fontWeight = FontWeight.Bold)
            Text("Gracias por tu compra. Puedes consultar este pedido desde Información.")
        }
        Button(onClick = onHome, colors = coloresBotonTienda()) { Text("Seguir comprando") }
    }
}

// Los pedidos del backend guardan solo la fecha (DATE en el MER): sin hora se muestra solo el dia
fun fechaPedido(fecha: Long): String {
    val formato = if (SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(fecha)) == "00:00") "dd/MM/yyyy" else "dd/MM/yyyy HH:mm"
    return SimpleDateFormat(formato, Locale.getDefault()).format(Date(fecha))
}

@Preview(showBackground = true)
@Composable
fun ConfirmacionScreenPreview() {
    com.example.artesaniapp.ui.theme.ArtesaniAPPTheme {
        ConfirmacionScreen(PedidoLocal(1, System.currentTimeMillis(), 8000, "1 × Figura de madera: 8000 CLP", 1))
    }
}
