package com.example.artesaniapp.view

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RecuperacionScreen(onVolver: () -> Unit = {}) {
    var correo by rememberSaveable { mutableStateOf("") }
    var mensaje by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf(false) }
    Scaffold(containerColor = Color.White, contentColor = Color.Black) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding()
                .verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Recuperar contraseña", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF722F37))
            Text("Ingresa el correo asociado a tu cuenta.")
            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it; mensaje = ""; error = false },
                label = { Text("Correo de recuperación") },
                singleLine = true,
                isError = error,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black, focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    error = !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()
                    mensaje = if (error) "Ingresa un correo válido" else
                        "Contacta con la tienda para recuperar el acceso de ${correo.trim()}."
                },
                colors = coloresBotonTienda()
            ) { Text("Continuar") }
            if (mensaje.isNotEmpty()) Text(mensaje, color = if (error) Color(0xFFB3261E) else Color.Black)
            TextButton(onClick = onVolver) { Text("Volver al login", color = Color(0xFF00008B)) }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RecuperacionScreenPreview() {
    com.example.artesaniapp.ui.theme.ArtesaniAPPTheme {
        RecuperacionScreen()
    }
}
