package com.example.artesaniapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Estructura compartida por las nuevas pantallas de la tienda.
@Composable
fun PantallaTienda(
    titulo: String,
    onHome: () -> Unit,
    onCarrito: () -> Unit,
    onInformacion: () -> Unit,
    onQr: () -> Unit,
    onBuscar: (String) -> Unit,
    contenido: @Composable () -> Unit
) {
    Scaffold(
        containerColor = Color.White,
        contentColor = Color.Black,
        topBar = { BarraSuperiorTienda(onOpenQr = onQr, onBuscar = onBuscar) },
        bottomBar = {
            BarraInferiorTienda(onHome, onCarrito, onInformacion)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(titulo, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF722F37))
            contenido()
        }
    }
}
