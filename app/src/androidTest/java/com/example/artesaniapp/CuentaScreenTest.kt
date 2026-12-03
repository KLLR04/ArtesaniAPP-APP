package com.example.artesaniapp

import android.content.Context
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

class CuentaScreenTest {
    @get:Rule val pantalla = createAndroidComposeRule<MainActivity>()
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val db get() = AppDatabase.getDatabase(context)
    private var original: JSONObject? = null
    @Before fun preparar() {
        esperarLogin(pantalla)
        original = runBlocking { RespaldoCrudTest.guardar(db) }
        runBlocking { db.administracionDao().vaciarCarrito("ale@artesaniapp.cl") }
    }
    @After fun restaurar() { original?.let { runBlocking { RespaldoCrudTest.restaurar(db, it) } } }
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
    @Test fun cuentaMuestraCorreoAvatarYComprasPropiasConImagen() {
        campo("Correo Electronico", "ale@artesaniapp.cl")
        campo("Contrasena", "123456")
        pulsar("Iniciar sesion")
        esperarInicio(pantalla)
        pulsar("Figura de madera")
        pulsar("Añadir al carrito")
        esperar("Producto añadido al carrito")
        pantalla.onNodeWithContentDescription("Carrito").performClick()
        pulsar("Confirmar compra")
        esperar("¡Pedido confirmado!")
        val id = runBlocking { db.openHelper.writableDatabase.query("SELECT MAX(id) FROM pedidos").use { it.moveToFirst(); it.getLong(0) } }
        pantalla.onNodeWithContentDescription("Información").performClick()
        pantalla.onNodeWithText("Ale").assertIsDisplayed()
        pantalla.onNodeWithText("ale@artesaniapp.cl").assertIsDisplayed()
        pantalla.onNodeWithContentDescription("Imagen de la cuenta").assertIsDisplayed()
        pantalla.onNodeWithContentDescription("Artículo del pedido #$id", useUnmergedTree = true).assertExists()
        pantalla.onNodeWithText("Explora nuestro catálogo", substring = true).assertDoesNotExist()
        pantalla.activityRule.scenario.recreate()
        pantalla.onNodeWithText("ale@artesaniapp.cl").assertIsDisplayed()
        val dir = File(context.getExternalFilesDir(null), "evidencias").apply { mkdirs() }
        val imagen = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        File(dir, "mi-cuenta.png").outputStream().use { imagen.compress(Bitmap.CompressFormat.PNG, 100, it) }
        imagen.recycle()
        pulsar("Pedido #$id")
        pantalla.onNodeWithText("Total del pedido: 8000 CLP").assertIsDisplayed()
        pantalla.onNodeWithContentDescription("Información").performClick()
        pulsar("Cerrar sesión")
        esperarLogin(pantalla)
        pulsar("Crear cuenta")
        campo("Nombre", "Otra cuenta")
        campo("Correo", "otra@correo.cl")
        campo("Contraseña nueva", "cliente123")
        campo("Confirmar contraseña", "cliente123")
        pulsar("Crear mi cuenta")
        esperarInicio(pantalla)
        pantalla.onNodeWithContentDescription("Información").performClick()
        pantalla.onNodeWithText("otra@correo.cl").assertIsDisplayed()
        pantalla.onNodeWithText("Todavía no tienes compras realizadas").assertIsDisplayed()
        pantalla.onNodeWithText("Pedido #$id").assertDoesNotExist()
    }
}
