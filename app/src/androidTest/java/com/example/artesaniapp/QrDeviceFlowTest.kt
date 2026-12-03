package com.example.artesaniapp


import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Ejecutar con un dispositivo Google y el QR de prueba delante de la cámara.
@RunWith(AndroidJUnit4::class)
class QrDeviceFlowTest {
    @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun leeQrMedianteLaCamara() {
        esperarLogin(composeRule)
        composeRule.onNode(hasText("Correo Electronico") and hasSetTextAction()).performTextInput("ale@artesaniapp.cl")
        composeRule.onNode(hasText("Contrasena") and hasSetTextAction()).performTextInput("123456")
        Espresso.closeSoftKeyboard()
        composeRule.onNode(hasText("Iniciar sesion") and hasClickAction()).performScrollTo().performClick()
        esperarInicio(composeRule)
        composeRule.onNodeWithContentDescription("Abrir lector QR").performClick()
        composeRule.onNodeWithText("Escanear QR").performClick()
        composeRule.waitUntil(timeoutMillis = 120000) {
            try {
                composeRule.onAllNodesWithText("artesaniapp://producto/1").fetchSemanticsNodes().isNotEmpty()
            } catch (_: IllegalStateException) {
                false // La pantalla de cámara no usa Compose; esperamos su resultado.
            }
        }
        composeRule.onNodeWithText("artesaniapp://producto/1").assertIsDisplayed()
        val carpeta = File(composeRule.activity.getExternalFilesDir(null), "evidencias").apply { mkdirs() }
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        FileOutputStream(File(carpeta, "qr.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }
}
