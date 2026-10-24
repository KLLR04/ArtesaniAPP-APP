package com.example.artesaniapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.artesaniapp.ui.theme.ArtesaniAPPTheme

class MainActivity : ComponentActivity() { // Define nuestra actividad principal usando la base que proporciona Android
    //Estructura: CLASS "NOMBRE" : "CLASE_HEREDA"
    //La herencia aprovecha las capacidades de otra
    override fun onCreate(savedInstanceState: Bundle?) { // Aquí escribimos qué hacer cuando Android crea nuestra actividad.
        super.onCreate(savedInstanceState)// Primero realiza la preparación básica que necesita la actividad.
        //Osea, prepara la aplicacion con la funcion de creacion de actividad.
        //Siguiendo el ciclo de vida de la actividad.
        enableEdgeToEdge()
        //Aprovecha bordes de pantalla.
        setContent {
            //Esto sera el contenido dentro de la pantalla {}
            ArtesaniAPPTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Ale & Leo",
                        modifier = Modifier.padding(innerPadding)
                        //Deja alrededor del saludo los espacios calculados por Scaffold.
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hola a $name!, Esta es su aplicacion",
        modifier = modifier
    )
}