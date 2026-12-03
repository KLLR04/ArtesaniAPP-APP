package com.example.artesaniapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import com.example.artesaniapp.viewmodel.QrViewModel
import com.example.artesaniapp.qr.LectorQrActivity
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.ConnectionResult
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions

@Composable
fun QrScreen(
    qrViewModel: QrViewModel = viewModel(),
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val isInspectionMode = LocalInspectionMode.current
    val cicloVida = LocalLifecycleOwner.current
    var escaneando by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf("") }
    val lectorLocal = rememberLauncherForActivityResult(ScanContract()) { resultado ->
        escaneando = false
        if (resultado.contents != null) {
            aviso = ""
            qrViewModel.guardarQR(resultado.contents)
        } else {
            aviso = "Escaneo cancelado. Puedes volver a intentarlo y permitir el acceso a la cámara."
        }
    }
    fun abrirLectorLocal() {
        if (!cicloVida.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return
        escaneando = true
        val configuracion = ScanOptions()
            .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            .setCaptureActivity(LectorQrActivity::class.java)
            .setPrompt("Enfoca un código QR")
            .setOrientationLocked(true)
            .setBeepEnabled(false)
        lectorLocal.launch(configuracion)
    }

    val contenidoQR by qrViewModel.contenidoQR
        .collectAsStateWithLifecycle()

    val opciones = remember {
        GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    }

    val scanner = remember(context, opciones, isInspectionMode) {
        if (!isInspectionMode) {
            GmsBarcodeScanning.getClient(context, opciones)
        } else {
            null
        }
    }

    Scaffold(containerColor = Color.White, contentColor = Color.Black) { innerPadding ->
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Lector de Código QR",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF722F37)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            enabled = !escaneando,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00008B),
                contentColor = Color.White
            ),
            onClick = {
                aviso = ""
                val disponible = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context)
                if (disponible != ConnectionResult.SUCCESS) {
                    abrirLectorLocal()
                } else {
                escaneando = true
                scanner?.startScan()
                    ?.addOnSuccessListener { barcode ->
                        val contenido = barcode.rawValue.orEmpty()
                        qrViewModel.guardarQR(contenido)
                    }
                    ?.addOnCanceledListener {
                        // Escaneo cancelado
                    }
                    ?.addOnFailureListener {
                        abrirLectorLocal()
                    }
                    ?.addOnCompleteListener { escaneando = false }
                }
            }
        ) {
            Text(if (escaneando) "Abriendo lector…" else "Escanear QR")
        }
        if (aviso.isNotEmpty()) Text(aviso, color = Color(0xFFB3261E))

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Contenido del QR:",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = contenidoQR.ifEmpty {
                "Todavía no se ha escaneado ningún código"
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        TextButton(
            onClick = onBack,
            colors = ButtonDefaults.textButtonColors(
                contentColor = Color(0xFF00008B)
            )
        ) {
            Text("Volver al inicio")
        }
    }
    }
}

@Preview(showBackground = true)
@Composable
fun QrScreenPreview() {
    com.example.artesaniapp.ui.theme.ArtesaniAPPTheme {
        QrScreen()
    }
}
