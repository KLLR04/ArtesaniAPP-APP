package com.example.artesaniapp.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class ImagenesArticulos(private val context: Context) {
    private val carpeta get() = File(context.filesDir, "imagenes_articulos").apply { mkdirs() }

    fun archivo(nombre: String): File? {
        if (!nombre.matches(Regex("[a-f0-9-]+\\.jpg"))) return null
        return File(carpeta, nombre).takeIf { it.isFile }
    }

    suspend fun importar(uri: Uri): String = withContext(Dispatchers.IO) {
        val temporal = File.createTempFile("importar_", ".tmp", carpeta)
        val nombre = "${UUID.randomUUID()}.jpg"
        val destino = File(carpeta, nombre)
        try {
            val entrada = requireNotNull(context.contentResolver.openInputStream(uri)) { "No se pudo abrir la imagen" }
            entrada.use { input -> temporal.outputStream().use { output ->
                val buffer = ByteArray(8192)
                var total = 0L
                while (true) {
                    val leidos = input.read(buffer)
                    if (leidos < 0) break
                    total += leidos
                    require(total <= 12 * 1024 * 1024) { "Elige una imagen de hasta 12 MB" }
                    output.write(buffer, 0, leidos)
                }
            } }
            val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(temporal.path, medidas)
            require(medidas.outWidth > 0 && medidas.outHeight > 0) { "El archivo no es una imagen compatible" }
            var escala = 1
            while (maxOf(medidas.outWidth, medidas.outHeight) / escala > 1600) escala *= 2
            val opciones = BitmapFactory.Options().apply { inSampleSize = escala }
            val bitmap = requireNotNull(BitmapFactory.decodeFile(temporal.path, opciones)) { "No se pudo leer la imagen" }
            try { destino.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)) } }
            finally { bitmap.recycle() }
            nombre
        } catch (error: Exception) {
            destino.delete()
            throw error
        } finally { temporal.delete() }
    }

    suspend fun borrar(nombre: String) = withContext(Dispatchers.IO) { archivo(nombre)?.delete(); Unit }
}
