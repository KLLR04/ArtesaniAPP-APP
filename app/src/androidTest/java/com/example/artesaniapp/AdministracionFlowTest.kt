package com.example.artesaniapp

import android.app.Activity
import android.app.Instrumentation.ActivityResult
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import com.example.artesaniapp.database.AppDatabase
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.*
import java.io.File

class AdministracionFlowTest {
    @get:Rule val pantalla = createAndroidComposeRule<MainActivity>()
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val db get() = AppDatabase.getDatabase(context)
    private var original: JSONObject? = null
    private var imagenesOriginales = emptySet<String>()
    private val instrumentacion get() = InstrumentationRegistry.getInstrumentation()

    @Before fun preparar() {
        esperarLogin(pantalla)
        original = runBlocking { RespaldoCrudTest.guardar(db) }
        imagenesOriginales = File(context.filesDir, "imagenes_articulos").listFiles()?.map { it.name }?.toSet().orEmpty()
    }
    @After fun restaurar() {
        original?.let { runBlocking { RespaldoCrudTest.restaurar(db, it) } }
        File(context.filesDir, "imagenes_articulos").listFiles()?.filter { it.name !in imagenesOriginales }?.forEach { it.delete() }
    }
    private fun campo(nombre: String, valor: String) {
        pantalla.onNode(hasText(nombre) and hasSetTextAction()).performScrollTo().performTextReplacement(valor)
        Espresso.closeSoftKeyboard()
    }
    private fun pulsar(texto: String) {
        val nodo = pantalla.onNode(hasText(texto) and hasClickAction())
        try { nodo.assertIsDisplayed() } catch (_: AssertionError) { nodo.performScrollTo() }
        nodo.performClick()
    }
    private fun esperar(texto: String) {
        pantalla.waitUntil(15000) { pantalla.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    }
    private fun entrar(admin: Boolean, esperarIngreso: Boolean = true) {
        esperarLogin(pantalla)
        campo("Correo Electronico", if (admin) "admin@artesaniapp.cl" else "ale@artesaniapp.cl")
        campo("Contrasena", if (admin) "Admin2026!" else "123456")
        pulsar("Iniciar sesion")
        if (esperarIngreso) {
            if (admin) esperar("Artículos de la tienda") else esperarInicio(pantalla)
        }
    }
    private fun salirCliente() {
        pantalla.onNodeWithContentDescription("Información").performClick()
        pulsar("Cerrar sesión")
        esperarLogin(pantalla)
    }
    private fun elegirImagen(boton: String) {
        val filtro = IntentFilter(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            addDataType("*/*")
        }
        val resultado = Intent().setData(ImagenPruebaProvider.URI).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val monitor = instrumentacion.addMonitor(filtro, ActivityResult(Activity.RESULT_OK, resultado), true)
        try {
            pulsar(boton)
            pantalla.waitUntil(5000) { monitor.hits > 0 }
            pantalla.onNodeWithContentDescription("Vista previa del artículo").assertExists()
        } finally { instrumentacion.removeMonitor(monitor) }
    }
    private fun captura(nombre: String) {
        pantalla.waitForIdle()
        val dir = File(context.getExternalFilesDir(null), "evidencias").apply { mkdirs() }
        val imagen = instrumentacion.uiAutomation.takeScreenshot()
        File(dir, "$nombre.png").outputStream().use { imagen.compress(Bitmap.CompressFormat.PNG, 100, it) }
        imagen.recycle()
    }

    @Test fun administradorCreaLeeEditaYBorraImagenPropiaYClienteSoloCompra() {
        entrar(admin = true)
        pantalla.onNodeWithContentDescription("Carrito").assertDoesNotExist()
        pantalla.onNodeWithContentDescription("Abrir lector QR").assertDoesNotExist()
        pulsar("Crear artículo")
        campo("Nombre del artículo", "Collar de prueba")
        campo("Categoría del artículo", "Categoría elegida por mí")
        campo("Precio CLP", "12000")
        elegirImagen("Elegir imagen")
        pulsar("Guardar artículo")
        esperar("Artículos de la tienda")
        pantalla.onNodeWithText("Collar de prueba").performScrollTo().assertIsDisplayed()
        captura("crud-catalogo-admin")
        pantalla.activityRule.scenario.recreate()
        pulsar("Editar Collar de prueba")
        campo("Nombre del artículo", "Collar actualizado")
        campo("Precio CLP", "15000")
        campo("Categoría del artículo", "Joyas únicas")
        elegirImagen("Cambiar imagen")
        pulsar("Guardar artículo")
        esperar("Artículos de la tienda")
        pantalla.onNodeWithText("Collar actualizado").performScrollTo().assertIsDisplayed()
        pulsar("Cerrar sesión")
        entrar(admin = false)
        pantalla.onNodeWithText("Crear artículo").assertDoesNotExist()
        pantalla.onNodeWithText("Usuarios").assertDoesNotExist()
        pulsar("Collar actualizado")
        pantalla.onNodeWithText("15000 CLP").assertIsDisplayed()
        pantalla.onNodeWithText("Joyas únicas").assertIsDisplayed()
        captura("crud-articulo-cliente")
        pulsar("Añadir al carrito")
        esperar("Producto añadido al carrito")
        salirCliente()
        entrar(admin = true)
        pulsar("Editar Collar actualizado")
        pulsar("Volver al catálogo")
        val id = runBlocking { db.administracionDao().leerArticulos().first { it.nombre == "Collar actualizado" }.id }
        val articulo = runBlocking { db.administracionDao().buscarArticulo(id)!! }
        // La lista expone un botón Borrar por tarjeta: se localiza dentro de la tarjeta del artículo creado.
        pantalla.onAllNodesWithText("Borrar").onLast().performScrollTo().performClick()
        pulsar("Sí, borrar")
        esperar("Artículo eliminado")
        Assert.assertNull(runBlocking { db.administracionDao().buscarArticulo(id) })
        Assert.assertFalse(File(context.filesDir, "imagenes_articulos/${articulo.imagenArchivo}").exists())
        pulsar("Cerrar sesión")
        entrar(admin = false)
        pantalla.onNodeWithText("Collar actualizado").assertDoesNotExist()
        pantalla.onNodeWithContentDescription("Carrito").performClick()
        pantalla.onNodeWithText("Collar actualizado").assertDoesNotExist()
    }

    @Test fun bloqueoYDesbloqueoImpidenYRestauranElAcceso() {
        entrar(admin = true)
        pulsar("Usuarios")
        campo("Buscar usuario", "ale@artesaniapp.cl")
        pulsar("Bloquear usuario")
        pulsar("Confirmar")
        esperar("Usuario bloqueado")
        captura("crud-bloqueo-usuarios")
        pulsar("Cerrar sesión")
        entrar(admin = false, esperarIngreso = false)
        esperar("Tu cuenta está bloqueada. Contacta con la tienda.")
        pantalla.onNodeWithContentDescription("Carrito").assertDoesNotExist()
        entrar(admin = true)
        pulsar("Usuarios")
        campo("Buscar usuario", "ale@artesaniapp.cl")
        pulsar("Desbloquear usuario")
        pulsar("Confirmar")
        esperar("Usuario habilitado")
        pulsar("Cerrar sesión")
        entrar(admin = false)
        pantalla.onNodeWithContentDescription("Carrito").assertIsDisplayed()
    }

    @Test fun registroSoloCreaClientesYBloqueoCierraUnaSesionActiva() {
        pulsar("Crear cuenta")
        campo("Nombre", "Cliente nuevo")
        campo("Correo", "nuevo@correo.cl")
        campo("Contraseña nueva", "cliente123")
        campo("Confirmar contraseña", "cliente123")
        pulsar("Crear mi cuenta")
        esperarInicio(pantalla)
        Assert.assertFalse(runBlocking { db.administracionDao().buscarUsuario("nuevo@correo.cl")!!.administrador })
        pantalla.onNodeWithText("Crear artículo").assertDoesNotExist()
        runBlocking { db.administracionDao().bloquearUsuario("nuevo@correo.cl", true) }
        esperarLogin(pantalla)
        pantalla.onNodeWithContentDescription("Carrito").assertDoesNotExist()
        pantalla.onNodeWithText("Artículos de la tienda").assertDoesNotExist()
    }
}
