package com.example.artesaniapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.artesaniapp.navigation.AppNavigation
import com.example.artesaniapp.ui.theme.ArtesaniAPPTheme

class MainActivity : ComponentActivity() { // Define nuestra actividad principal usando la base que proporciona Android

    // Android 17 (API 37) exige este permiso para conectarse al backend en la red local.
    // Sin el, las conexiones a 10.0.2.2 o a la IP del PC se bloquean en silencio.
    private val permisoRedLocal = Manifest.permission.ACCESS_LOCAL_NETWORK
    private val solicitudRedLocal = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private fun pedirPermisoRedLocal() {
        if (Build.VERSION.SDK_INT >= 37 &&
            checkSelfPermission(permisoRedLocal) != PackageManager.PERMISSION_GRANTED) {
            solicitudRedLocal.launch(permisoRedLocal)
        }
    }
    //Estructura: CLASS "NOMBRE" : "CLASE_HEREDA"
    //La herencia aprovecha las capacidades de otra
    override fun onCreate(savedInstanceState: Bundle?) { // Aquí escribimos qué hacer cuando Android crea nuestra actividad.
        super.onCreate(savedInstanceState)// Primero realiza la preparación básica que necesita la actividad.
        //Osea, prepara la aplicacion con la funcion de creacion de actividad.
        //Siguiendo el ciclo de vida de la actividad.
        enableEdgeToEdge()
        pedirPermisoRedLocal()
        //Aprovecha bordes de pantalla.
        setContent {
            //Esto sera el contenido dentro de la pantalla {}
            ArtesaniAPPTheme {
                AppNavigation()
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
