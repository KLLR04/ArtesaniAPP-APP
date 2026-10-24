package com.example.artesaniapp.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

//https://developer.android.com/develop/ui/compose/components/search-bar?hl=es-419
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleSearchBar() {
    var texto by rememberSaveable { mutableStateOf("") }
    var expandida by rememberSaveable { mutableStateOf(false) }

    DockedSearchBar(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16
                .dp),
        shape = RoundedCornerShape(28.dp),
        inputField = {
            SearchBarDefaults.InputField(
                query = texto,
                onQueryChange = { texto = it },
                onSearch = { expandida = false },
                expanded = expandida,
                onExpandedChange = { expandida = it },
                placeholder = {
                    Text(text = "Buscar artesanías")
                }
            )
        },
        expanded = expandida,
        onExpandedChange = { expandida = it }
    ) {
    }
}

@Preview(showBackground = true)
@Composable
fun SimpleSearchBarPreview() {
    SimpleSearchBar()
}