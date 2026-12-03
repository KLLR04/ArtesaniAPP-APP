package com.example.artesaniapp.view

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.example.artesaniapp.repository.ImagenesArticulos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ImagenProducto(recurso: Int, archivo: String, descripcion: String, modifier: Modifier,
    escala: ContentScale = ContentScale.Crop) {
    val context = LocalContext.current
    val imagen by produceState<ImageBitmap?>(null, archivo) {
        value = withContext(Dispatchers.IO) {
            try {
                if (archivo.isEmpty()) return@withContext null
                val uri = if (archivo.startsWith("content://")) Uri.parse(archivo) else null
                val fichero = if (uri == null) ImagenesArticulos(context).archivo(archivo) else null
                val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                if (uri != null) context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, medidas) }
                else if (fichero != null) BitmapFactory.decodeFile(fichero.path, medidas)
                if (medidas.outWidth <= 0 || medidas.outHeight <= 0) return@withContext null
                var escala = 1
                while (maxOf(medidas.outWidth, medidas.outHeight) / escala > 1024) escala *= 2
                val opciones = BitmapFactory.Options().apply { inSampleSize = escala }
                val bitmap = if (uri != null) context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
                    else fichero?.let { BitmapFactory.decodeFile(it.path, opciones) }
                bitmap?.asImageBitmap()
            } catch (_: Exception) { null }
        }
    }
    if (imagen != null) Image(bitmap = imagen!!, contentDescription = descripcion, modifier = modifier, contentScale = escala)
    else Image(painterResource(recurso), contentDescription = descripcion, modifier = modifier, contentScale = escala)
}
