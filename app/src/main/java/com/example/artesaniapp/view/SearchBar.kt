package com.example.artesaniapp.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

//https://developer.android.com/develop/ui/compose/components/search-bar?hl=es-419
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleSearchBar(textoInicial: String = "", onBuscar: (String) -> Unit = {}) {
    var texto by rememberSaveable(textoInicial) { mutableStateOf(textoInicial) }
    val teclado = LocalSoftwareKeyboardController.current
    val foco = LocalFocusManager.current
    fun buscar() {
        onBuscar(texto.trim())
        teclado?.hide()
        foco.clearFocus()
    }

    DockedSearchBar(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(28.dp),
        colors = SearchBarDefaults.colors(containerColor = Color.White),
        tonalElevation = 0.dp,
        inputField = {
            SearchBarDefaults.InputField(
                query = texto,
                onQueryChange = { texto = it },
                onSearch = { buscar() },
                expanded = false,
                onExpandedChange = {},
                leadingIcon = {
                    IconButton(onClick = { buscar() }) {
                        Icon(Icons.Filled.Search, contentDescription = "Buscar productos")
                    }
                },
                trailingIcon = {
                    if (texto.isNotEmpty()) {
                        IconButton(onClick = { texto = ""; buscar() }) {
                            Icon(Icons.Filled.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                colors = SearchBarDefaults.inputFieldColors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                placeholder = {
                    Text(text = "Buscar artesanías", color = Color.DarkGray)
                }
            )
        },
        expanded = false,
        onExpandedChange = {}
    ) {
    }
}

@Preview(showBackground = true)
@Composable
fun SimpleSearchBarPreview() {
    com.example.artesaniapp.ui.theme.ArtesaniAPPTheme {
        SimpleSearchBar()
    }
}
