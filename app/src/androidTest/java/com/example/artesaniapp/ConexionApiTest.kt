package com.example.artesaniapp

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.artesaniapp.api.ClienteApi
import com.example.artesaniapp.model.ArticuloTienda
import com.example.artesaniapp.repository.TiendaApiRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

// ==========================================
// Prueba la conexion real app <-> backend.
// REQUIERE el backend encendido (Eureka, microservicios y API Gateway en el puerto 8080)
// con las cuentas iniciales (admin@artesaniapp.cl y ale@artesaniapp.cl).
// ==========================================
@RunWith(AndroidJUnit4::class)
class ConexionApiTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    // Android 17+: permiso para conectarse al backend en la red local
    @Before fun permisoRedLocal() {
        if (android.os.Build.VERSION.SDK_INT >= 37) InstrumentationRegistry.getInstrumentation().uiAutomation
            .grantRuntimePermission(context.packageName, android.Manifest.permission.ACCESS_LOCAL_NETWORK)
    }

    @Test fun flujoCompletoContraElBackend() = runBlocking {
        val repo = TiendaApiRepository(context)

        // ----- Cliente: catalogo, carrito, compra e historial -----
        val cliente = repo.ingresar("ale@artesaniapp.cl", "123456")
        assertFalse(cliente.administrador)
        assertTrue("El catalogo debe traer los articulos iniciales", repo.catalogo.value.size >= 4)
        repo.vaciar()
        val producto = repo.catalogo.value.first()
        repo.agregar(producto.id)
        repo.cambiarCantidad(producto.id, +1)
        assertEquals(2, repo.carrito.value.single().cantidad)
        assertEquals(producto.nombre, repo.carrito.value.single().producto.nombre)
        val pedidoId = repo.confirmarCompra()
        assertTrue(pedidoId > 0)
        assertTrue(repo.carrito.value.isEmpty())
        val pedido = repo.buscarPedido(pedidoId)
        assertNotNull(pedido)
        assertEquals(producto.precio * 2, pedido!!.total)
        assertTrue(repo.pedidos.value.any { it.id == pedidoId })
        repo.cerrarSesion()

        // ----- Administrador: articulo con imagen subida al backend -----
        val admin = repo.ingresar("admin@artesaniapp.cl", "Admin2026!")
        assertTrue(admin.administrador)
        val png = File(context.cacheDir, "prueba-conexion.png")
        png.outputStream().use {
            Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
                .compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        val id = repo.guardar(ArticuloTienda(nombre = "Prueba conexión", categoria = "Pruebas", precio = 1234,
            descripcion = "Creado desde ConexionApiTest"), Uri.fromFile(png))
        val creado = repo.articulos.value.single { it.id == id }
        assertEquals("Pruebas", creado.categoria)
        assertTrue("La imagen debe quedar en el backend", creado.imagenArchivo.startsWith(ClienteApi.urlBase))
        val conexion = URL(creado.imagenArchivo).openConnection() as HttpURLConnection
        assertEquals(200, conexion.responseCode)
        conexion.disconnect()
        repo.eliminarArticulo(id)
        assertTrue(repo.articulos.value.none { it.id == id })

        // ----- Administrador: bloqueo de clientes -----
        repo.recargarUsuarios()
        assertTrue(repo.usuarios.value.any { it.correo == "ale@artesaniapp.cl" })
        repo.bloquear("ale@artesaniapp.cl", true)
        val otra = TiendaApiRepository(context)
        val rechazo = runCatching { otra.ingresar("ale@artesaniapp.cl", "123456") }.exceptionOrNull()
        ClienteApi.token = null
        repo.ingresar("admin@artesaniapp.cl", "Admin2026!")
        repo.bloquear("ale@artesaniapp.cl", false)
        assertNotNull("Una cuenta bloqueada no debe poder ingresar", rechazo)
        assertTrue(rechazo!!.message!!.contains("bloqueada"))
        repo.cerrarSesion()

        // ----- Registro con RUT -----
        val rutLibre = "15.123.456-9"
        val registro = runCatching { repo.registrar(rutLibre, "Prueba", "prueba.conexion@test.cl", "123456") }
        if (registro.isFailure) {
            // Si ya existe de una ejecucion anterior, el backend lo informa con un mensaje claro
            assertTrue(registro.exceptionOrNull()!!.message!!.contains("registrad") ||
                registro.exceptionOrNull()!!.message!!.contains("Ya existe"))
        } else {
            assertFalse(registro.getOrThrow().administrador)
        }
        repo.cerrarSesion()
    }
}
