package com.example.artesaniapp.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.artesaniapp.R
import com.example.artesaniapp.data.CatalogoProductos
import kotlinx.coroutines.delay
import com.example.artesaniapp.model.Producto
private val PrimaryBurgundy = Color(0xFF722F37)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenQr: () -> Unit = {},
    onOpenProducto: (Int) -> Unit = {},
    onCarrito: () -> Unit = {},
    onInformacion: () -> Unit = {},
    consulta: String = "",
    onBuscar: (String) -> Unit = {},
    catalogo: List<Producto> = CatalogoProductos.productos
) {
    val productos = catalogo.filter {
        it.nombre.contains(consulta, ignoreCase = true) ||
            it.descripcion.contains(consulta, ignoreCase = true) || it.categoria.contains(consulta, ignoreCase = true)
    }
    val imagenes = listOf(
        R.drawable.artesania_1,
        R.drawable.artesania_2,
        R.drawable.artesania_3
    )

    val estadoCarrusel = rememberPagerState(
        pageCount = { imagenes.size }
    )

    val isDragged by estadoCarrusel.interactionSource.collectIsDraggedAsState()

    LaunchedEffect(estadoCarrusel, isDragged) {
        if (!isDragged) {
            while (true) {
                delay(3000)
                if (imagenes.isNotEmpty()) {
                    val siguientePagina = (estadoCarrusel.currentPage + 1) % imagenes.size
                    estadoCarrusel.animateScrollToPage(siguientePagina)
                }
            }
        }
    }

    Scaffold(
        containerColor = Color.White,
        contentColor = Color.Black,
        topBar = {
            BarraSuperiorTienda(onOpenQr = onOpenQr, consulta = consulta, onBuscar = onBuscar)
        },
        bottomBar = {
            BarraInferiorTienda(onCarrito = onCarrito, onInformacion = onInformacion)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            HorizontalPager(
                state = estadoCarrusel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) { pagina ->
                Image(
                    painter = painterResource(id = imagenes[pagina]),
                    contentDescription = "Artesanía ${pagina + 1}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(imagenes.size) { indice ->
                    val seleccionado = estadoCarrusel.currentPage == indice

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(8.dp)
                            .background(
                                color = if (seleccionado) PrimaryBurgundy else Color.LightGray,
                                shape = CircleShape
                            )
                    )
                }
            }

            if (productos.isEmpty()) {
                Text("No encontramos artesanías con esa búsqueda.")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Dos columnas de igual ancho; los productos se reparten
                // alternados (pares a la izquierda, impares a la derecha).
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    productos.filterIndexed { indice, _ -> indice % 2 == 0 }.forEach { producto ->
                        ProductCard(
                            nombre = producto.nombre,
                            precio = producto.precio,
                            imagen = producto.imagen,
                            onClick = { onOpenProducto(producto.id) },
                            imagenArchivo = producto.imagenArchivo,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    productos.filterIndexed { indice, _ -> indice % 2 == 1 }.forEach { producto ->
                        ProductCard(
                            nombre = producto.nombre,
                            precio = producto.precio,
                            imagen = producto.imagen,
                            onClick = { onOpenProducto(producto.id) },
                            imagenArchivo = producto.imagenArchivo,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    com.example.artesaniapp.ui.theme.ArtesaniAPPTheme {
        HomeScreen()
    }
}
