package com.example.artesaniapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.artesaniapp.data.CatalogoProductos
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationFlowTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun entrarAHome() {
        esperarLogin(composeRule)
        composeRule.onNode(hasText("Correo Electronico") and hasSetTextAction())
            .performTextInput("ale@artesaniapp.cl")
        composeRule.onNode(hasText("Contrasena") and hasSetTextAction())
            .performTextInput("123456")
        Espresso.closeSoftKeyboard()
        composeRule.onNode(hasText("Iniciar sesion") and hasClickAction()).performClick()
        esperarInicio(composeRule)
        composeRule.onNodeWithContentDescription("Abrir lector QR").assertIsDisplayed()
    }

    @Test
    fun loginRechazaCamposVacios() {
        esperarLogin(composeRule)
        composeRule.onNode(hasText("Iniciar sesion") and hasClickAction()).performClick()
        composeRule.onNodeWithText("Completa tu correo y contraseña").assertIsDisplayed()

        composeRule.onNode(hasText("Correo Electronico") and hasSetTextAction())
            .performTextInput("ale@artesaniapp.cl")
        Espresso.closeSoftKeyboard()
        composeRule.onNode(hasText("Iniciar sesion") and hasClickAction()).performClick()
        composeRule.onNodeWithText("Completa tu correo y contraseña").assertIsDisplayed()
    }

    @Test
    fun loginHomeQrYRegresoConBotonYAtras() {
        entrarAHome()
        composeRule.onNodeWithContentDescription("Abrir lector QR").performClick()
        composeRule.onNodeWithText("Lector de Código QR").assertIsDisplayed()
        composeRule.onNodeWithText("Volver al inicio").performClick()
        composeRule.onNodeWithContentDescription("Abrir lector QR").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Abrir lector QR").performClick()
        composeRule.onNodeWithText("Lector de Código QR").assertIsDisplayed()
        Espresso.pressBack()
        composeRule.onNodeWithContentDescription("Abrir lector QR").assertIsDisplayed()
        Espresso.pressBack()
        composeRule.onNode(hasText("Correo Electronico") and hasSetTextAction())
            .assertTextContains("ale@artesaniapp.cl")
        composeRule.onNode(hasText("Iniciar sesion") and hasClickAction()).assertIsDisplayed()
    }

    @Test
    fun conservaPantallaQrAlRecrearActividad() {
        entrarAHome()
        composeRule.onNodeWithContentDescription("Abrir lector QR").performClick()
        composeRule.onNodeWithText("Lector de Código QR").assertIsDisplayed()
        composeRule.activityRule.scenario.recreate()
        composeRule.onNodeWithText("Lector de Código QR").assertIsDisplayed()
        composeRule.onNodeWithText("Volver al inicio").performClick()
        composeRule.onNodeWithContentDescription("Abrir lector QR").assertIsDisplayed()
    }

    @Test
    fun cadaTarjetaMuestraSuProductoYPermiteVolver() {
        entrarAHome()

        CatalogoProductos.productos.forEach { producto ->
            composeRule.onNode(hasText(producto.nombre) and hasClickAction())
                .performScrollTo()
                .performClick()
            composeRule.onNodeWithText(producto.nombre).assertIsDisplayed()
            composeRule.onNodeWithContentDescription(producto.nombre).assertIsDisplayed()
            composeRule.onNodeWithText("${producto.precio} CLP").assertIsDisplayed()
            composeRule.onNodeWithText(producto.descripcion).assertIsDisplayed()
            composeRule.onNodeWithText("Añadir al carrito").assertIsDisplayed()

            if (producto.id == 3) {
                composeRule.activityRule.scenario.recreate()
                composeRule.onNodeWithText(producto.nombre).assertIsDisplayed()
                composeRule.onNodeWithText(producto.descripcion).assertIsDisplayed()
            }

            Espresso.pressBack()
            composeRule.onNodeWithText("Añadir al carrito").assertDoesNotExist()
            composeRule.onNodeWithContentDescription("Abrir lector QR").assertIsDisplayed()
        }
    }

    @Test
    fun detalleComparteBarrasYPermiteNavegarAInicioYQr() {
        entrarAHome()
        val producto = CatalogoProductos.productos.first()

        fun abrirDetalle() {
            composeRule.onNode(hasText(producto.nombre) and hasClickAction())
                .performScrollTo()
                .performClick()
            composeRule.onNodeWithText("Añadir al carrito").assertIsDisplayed()
        }

        abrirDetalle()
        composeRule.onNodeWithText("Buscar artesanías").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Inicio").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Carrito").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Información").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Inicio").performClick()
        composeRule.onNodeWithText("Añadir al carrito").assertDoesNotExist()

        abrirDetalle()
        composeRule.onNodeWithContentDescription("Abrir lector QR").performClick()
        composeRule.onNodeWithText("Lector de Código QR").assertIsDisplayed()
        Espresso.pressBack()
        composeRule.onNodeWithText("Añadir al carrito").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Abrir lector QR").performClick()
        composeRule.onNodeWithText("Lector de Código QR").assertIsDisplayed()
        composeRule.onNodeWithText("Volver al inicio").performClick()
        composeRule.onNodeWithText("Añadir al carrito").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Inicio").assertIsDisplayed()
    }
}
