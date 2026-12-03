package com.example.artesaniapp.api

import com.example.artesaniapp.BuildConfig
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

// Error de la API con el mensaje que envia el backend y su codigo HTTP
class ErrorDeApi(mensaje: String, val codigo: Int) : Exception(mensaje)

// ==========================================
// Cliente HTTP unico de la app.
// Agrega el token JWT de la sesion a cada peticion.
// ==========================================
object ClienteApi {

    val urlBase: String = BuildConfig.API_URL.trimEnd('/') + "/"

    // Token de la sesion activa (null = sin sesion)
    @Volatile var token: String? = null

    private val gson = Gson()

    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor { cadena ->
            val actual = token
            val peticion = if (actual.isNullOrBlank()) cadena.request()
            else cadena.request().newBuilder().header("Authorization", "Bearer $actual").build()
            cadena.proceed(peticion)
        }
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        })
        .build()

    val api: ArtesaniApi = Retrofit.Builder()
        .baseUrl(urlBase)
        .client(http)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(ArtesaniApi::class.java)

    // Convierte una ruta del backend ("/api/productos/5/imagen?...") en una URL completa
    fun urlCompleta(ruta: String): String = urlBase.trimEnd('/') + "/" + ruta.trimStart('/')

    // Ejecuta una llamada y traduce los errores a mensajes para la pantalla
    suspend fun <T> llamar(bloque: suspend ArtesaniApi.() -> T): T = try {
        api.bloque()
    } catch (error: HttpException) {
        throw ErrorDeApi(mensajeDe(error), error.code())
    } catch (error: IOException) {
        throw ErrorDeApi("No se pudo conectar con el servidor ($urlBase). Revisa que el backend esté encendido.", 0)
    }

    private fun mensajeDe(error: HttpException): String {
        val cuerpo = try { error.response()?.errorBody()?.string() } catch (_: Exception) { null }
        val mensaje = try { gson.fromJson(cuerpo, ErrorApi::class.java)?.message } catch (_: Exception) { null }
        if (!mensaje.isNullOrBlank() && mensaje != "No message available") return mensaje
        return when (error.code()) {
            401 -> "Tu sesión expiró. Vuelve a iniciar sesión."
            403 -> "No tienes permiso para realizar esta acción."
            404 -> "No se encontró lo solicitado."
            409 -> "La operación no se pudo completar por un conflicto. Inténtalo de nuevo."
            in 500..599 -> "El servidor tuvo un problema. Inténtalo de nuevo."
            else -> "No se pudo completar la operación (${error.code()})."
        }
    }
}
