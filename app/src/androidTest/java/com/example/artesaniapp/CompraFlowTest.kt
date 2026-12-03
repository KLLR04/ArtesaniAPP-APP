package com.example.artesaniapp

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.artesaniapp.database.AppDatabase
import com.example.artesaniapp.model.CarritoItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class CompraFlowTest {
    @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val db get() = AppDatabase.getDatabase(context)
    private var original: org.json.JSONObject? = null

    @Before
    fun preparar() = runBlocking {
        esperarLogin(composeRule)
        original = RespaldoCrudTest.guardar(db)
        db.administracionDao().vaciarCarrito("ale@artesaniapp.cl")
    }

    @After
    fun restaurar() = runBlocking {
        original?.let { RespaldoCrudTest.restaurar(db, it) }
        Unit
    }

    private fun entrar() {
        esperarLogin(composeRule)
        composeRule.onNode(hasText("Correo Electronico") and hasSetTextAction()).performTextInput("ale@artesaniapp.cl")
        composeRule.onNode(hasText("Contrasena") and hasSetTextAction()).performTextInput("123456")
        Espresso.closeSoftKeyboard()
        composeRule.onNode(hasText("Iniciar sesion") and hasClickAction()).performScrollTo().performClick()
        esperarInicio(composeRule)
    }

    private fun agregar(nombre: String) {
        composeRule.onNode(hasText(nombre) and hasClickAction()).performScrollTo().performClick()
        composeRule.onNodeWithText("Añadir al carrito").performScrollTo().performClick()
        composeRule.onNodeWithText("Producto añadido al carrito").assertIsDisplayed()
    }

    private fun captura(nombre: String) {
        composeRule.waitForIdle()
        val carpeta = File(context.getExternalFilesDir(null), "evidencias").apply { mkdirs() }
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        FileOutputStream(File(carpeta, "$nombre.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }

    @Test
    fun compraSimuladaCantidadesPersistenciaEHistorial() {
        entrar()
        captura("home")
        agregar("Figura de madera")
        composeRule.onNodeWithContentDescription("Carrito").performClick()
        composeRule.onNodeWithText("Cantidad: 1").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Sumar Figura de madera").performClick()
        composeRule.onNodeWithText("Cantidad: 2").assertIsDisplayed()
        composeRule.onNodeWithText("Total: 16000 CLP").performScrollTo().assertIsDisplayed()
        composeRule.activityRule.scenario.recreate()
        composeRule.onNodeWithText("Cantidad: 2").assertExists()
        captura("carrito")
        composeRule.onNodeWithContentDescription("Restar Figura de madera").performScrollTo().performClick()
        composeRule.onNodeWithText("Cantidad: 1").assertExists()
        composeRule.onNodeWithText("Confirmar compra").performScrollTo().performClick()
        composeRule.waitUntil(10000) { composeRule.onAllNodesWithText("¡Pedido confirmado!").fetchSemanticsNodes().isNotEmpty() }
        composeRule.onNodeWithText("¡Pedido confirmado!").assertIsDisplayed()
        composeRule.onNodeWithText("Total del pedido: 8000 CLP").assertIsDisplayed()
        captura("pedido")
        composeRule.onNodeWithContentDescription("Carrito").performClick()
        composeRule.onNodeWithText("Tu carrito está vacío").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Información").performClick()
        composeRule.onNodeWithText("Compras recientes").performScrollTo().assertIsDisplayed()
        val ultimoId = runBlocking { db.tiendaDao().observarPedidos().first().first().id }
        composeRule.onNodeWithText("Pedido #$ultimoId").performScrollTo().performClick()
        composeRule.onNodeWithText("Total del pedido: 8000 CLP").assertIsDisplayed()
    }

    @Test
    fun eliminaProductosYVaciaCarrito() {
        entrar()
        agregar("Figura de madera")
        composeRule.onNodeWithContentDescription("Inicio").performClick()
        agregar("Aves de madera")
        composeRule.onNodeWithContentDescription("Carrito").performClick()
        composeRule.onNodeWithContentDescription("Eliminar Figura de madera").performClick()
        composeRule.onNodeWithText("Figura de madera").assertDoesNotExist()
        composeRule.onNodeWithText("Aves de madera").assertIsDisplayed()
        composeRule.onNodeWithText("Vaciar carrito").performScrollTo().performClick()
        composeRule.onNodeWithText("Tu carrito está vacío").assertIsDisplayed()
    }

    @Test
    fun buscaFiltraYLimpiaResultadosYRecuperacionEsSimulada() {
        composeRule.onNodeWithText("Olvide mi contrasena").performScrollTo().performClick()
        composeRule.onNodeWithText("Continuar").performClick()
        composeRule.onNodeWithText("Ingresa un correo válido").assertIsDisplayed()
        composeRule.onNode(hasText("Correo de recuperación") and hasSetTextAction()).performTextInput("ale@artesaniapp.cl")
        Espresso.closeSoftKeyboard()
        composeRule.onNodeWithText("Continuar").performClick()
        composeRule.onNodeWithText("Contacta con la tienda", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Volver al login").performClick()
        entrar()
        composeRule.onNode(hasSetTextAction()).performTextReplacement("Aves")
        composeRule.onNodeWithContentDescription("Buscar productos").performClick()
        composeRule.onNode(hasText("Aves de madera") and hasClickAction()).performScrollTo().assertIsDisplayed()
        composeRule.onNode(hasText("Figura de madera") and hasClickAction()).assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Limpiar búsqueda").performClick()
        composeRule.onNode(hasText("Figura de madera") and hasClickAction()).performScrollTo().assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).performTextReplacement("zzzzzz")
        composeRule.onNodeWithContentDescription("Buscar productos").performClick()
        composeRule.onNodeWithText("No encontramos artesanías con esa búsqueda.").performScrollTo().assertIsDisplayed()
    }
}
