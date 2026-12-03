package com.example.artesaniapp.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

@Composable
fun RegistroUsuarioScreen(ocupado: Boolean, error: String, onRegistrar: (String, String, String, String) -> Unit, onVolver: () -> Unit) {
    // El RUT es obligatorio: es la clave del usuario en la base de datos
    var rut by rememberSaveable { mutableStateOf("") }
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var errorLocal by remember { mutableStateOf("") }
    Scaffold(containerColor = Color.White, contentColor = Color.Black) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Crear cuenta", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF722F37))
            CampoAdministracion("RUT (ej: 12.345.678-5)", rut, { rut = it })
            CampoAdministracion("Nombre", nombre, { nombre = it })
            CampoAdministracion("Correo", correo, { correo = it })
            OutlinedTextField(value = clave, onValueChange = { clave = it }, label = { Text("Contraseña nueva") },
                singleLine = true, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black))
            OutlinedTextField(value = confirmar, onValueChange = { confirmar = it }, label = { Text("Confirmar contraseña") },
                singleLine = true, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black))
            Button(onClick = {
                errorLocal = if (clave != confirmar) "Las contraseñas no coinciden" else ""
                if (errorLocal.isEmpty()) onRegistrar(rut, nombre, correo, clave)
            }, enabled = !ocupado, colors = coloresBotonTienda()) { Text("Crear mi cuenta") }
            AvisosAdministracion("", errorLocal.ifEmpty { error })
            TextButton(onClick = onVolver, enabled = !ocupado) { Text("Volver al login", color = Color(0xFF00008B)) }
        }
    }
}
