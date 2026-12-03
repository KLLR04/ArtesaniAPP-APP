package com.example.artesaniapp.view

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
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
import java.net.HttpURLConnection
import java.net.URL

// Imagenes descargadas del backend (la URL cambia si el admin sube otra imagen)
private val imagenesDescargadas = object : LruCache<String, Bitmap>(16 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap) = value.byteCount
}

private fun decodificar(bytes: ByteArray): Bitmap? {
    val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, medidas)
    if (medidas.outWidth <= 0 || medidas.outHeight <= 0) return null
    var escala = 1
    while (maxOf(medidas.outWidth, medidas.outHeight) / escala > 1024) escala *= 2
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = escala })
}

private fun descargar(url: String): Bitmap? {
    imagenesDescargadas.get(url)?.let { return it }
    val conexion = URL(url).openConnection() as HttpURLConnection
    return try {
        conexion.connectTimeout = 8000
        conexion.readTimeout = 15000
        if (conexion.responseCode != 200) return null
        val bitmap = conexion.inputStream.use { decodificar(it.readBytes()) }
        bitmap?.also { imagenesDescargadas.put(url, it) }
    } finally {
        conexion.disconnect()
    }
}

@Composable
fun ImagenProducto(recurso: Int, archivo: String, descripcion: String, modifier: Modifier,
    escala: ContentScale = ContentScale.Crop) {
    val context = LocalContext.current
    val imagen by produceState<ImageBitmap?>(null, archivo) {
        value = withContext(Dispatchers.IO) {
            try {
                if (archivo.isEmpty()) return@withContext null
                // Imagen subida al backend
                if (archivo.startsWith("http://") || archivo.startsWith("https://")) {
                    return@withContext descargar(archivo)?.asImageBitmap()
                }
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
