package com.example.artesaniapp.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.artesaniapp.R //Import de Resources ... (Imagen)

// Muestra el título de nuestra pantalla de inicio de sesión.
@Composable //Forma parte de interfaz de Compose.
fun loginScreen(){
    val correo = remember { mutableStateOf("") }
    val contrasena = remember { mutableStateOf("")}
    val mensaje = remember { mutableStateOf("") }
    val recuperacion = remember { mutableStateOf("") }

    val colorFondoTarjeta = Color(0xFFFAF9F6)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painterResource(id = R.drawable.background),
                contentScale = ContentScale.Crop
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = colorFondoTarjeta
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "LOGO APP",
                        modifier = Modifier.size(100.dp)
                    )
                }

                Column(
                    modifier = Modifier.padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Iniciar sesion",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00008B),
                        fontFamily = FontFamily.SansSerif
                    )

                    Text(
                        text = "Ingrese sus datos para continuar",
                        fontSize = 14.sp,
                        color = Color.DarkGray,
                        fontFamily = FontFamily.SansSerif
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = correo.value,
                        onValueChange = { nuevoTexto -> correo.value = nuevoTexto },
                        label = {
                            Text(text = "Correo Electronico")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedLabelColor = Color(0xFF00008B),
                            unfocusedLabelColor = Color.DarkGray,
                            focusedBorderColor = Color(0xFF00008B),
                            unfocusedBorderColor = Color.DarkGray
                        )
                    )

                    OutlinedTextField(
                        value = contrasena.value,
                        onValueChange = { nuevaContrasena -> contrasena.value = nuevaContrasena },
                        visualTransformation = PasswordVisualTransformation(),
                        label = {
                            Text(text = "Contrasena")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedLabelColor = Color(0xFF00008B),
                            unfocusedLabelColor = Color.DarkGray,
                            focusedBorderColor = Color(0xFF00008B),
                            unfocusedBorderColor = Color.DarkGray
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            mensaje.value = "Haz pulsado iniciar sesion"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00008B),
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "Iniciar sesion")
                    }

                    if (mensaje.value.isNotEmpty()) {
                        Text(text = mensaje.value, color = Color(0xFF00008B), fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            recuperacion.value = "Presionaste recuperacion de contrasena"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00008B),
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "Olvide mi contrasena")
                    }

                    if (recuperacion.value.isNotEmpty()) {
                        Text(text = recuperacion.value, color = Color(0xFF00008B), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun loginScreenPreview(){
    loginScreen()
}