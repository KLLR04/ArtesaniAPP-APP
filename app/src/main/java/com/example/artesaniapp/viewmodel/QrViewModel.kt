package com.example.artesaniapp.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class QrViewModel : ViewModel() {
    private val _contenidoQR = MutableStateFlow("")
    val contenidoQR = _contenidoQR.asStateFlow()

    fun guardarQR(contenido: String) {
        _contenidoQR.value = contenido
    }
}

