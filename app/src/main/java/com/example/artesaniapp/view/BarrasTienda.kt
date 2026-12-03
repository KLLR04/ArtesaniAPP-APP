package com.example.artesaniapp.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.artesaniapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperiorTienda(
    onOpenQr: () -> Unit = {},
    consulta: String = "",
    onBuscar: (String) -> Unit = {}
) {
    TopAppBar(
        navigationIcon = {
            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(5.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "ArtesaniApp",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        },
        title = { SimpleSearchBar(textoInicial = consulta, onBuscar = onBuscar) },
        actions = {
            IconButton(onClick = onOpenQr) {
                Icon(Icons.Filled.QrCodeScanner, contentDescription = "Abrir lector QR")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF722F37),
            actionIconContentColor = Color.White
        )
    )
}

@Composable
fun BarraInferiorTienda(
    onHome: () -> Unit = {},
    onCarrito: () -> Unit = {},
    onInformacion: () -> Unit = {}
) {
    BottomAppBar(
        containerColor = Color(0xFF722F37),
        contentColor = Color.White,
        actions = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onHome) {
                    Icon(Icons.Filled.Home, contentDescription = "Inicio")
                }
                IconButton(onClick = onCarrito) {
                    Icon(Icons.Filled.ShoppingCart, contentDescription = "Carrito")
                }
                IconButton(onClick = onInformacion) {
                    Icon(Icons.Filled.Info, contentDescription = "Información")
                }
            }
        }
    )
}
