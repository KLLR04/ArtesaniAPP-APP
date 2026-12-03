package com.example.artesaniapp

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.artesaniapp.database.AppDatabase
import com.example.artesaniapp.model.ArticuloTienda
import com.example.artesaniapp.repository.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AdministracionDatabaseTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private suspend fun rechaza(accion: suspend () -> Unit) {
        try { accion(); fail("La operación debía rechazarse") } catch (_: IllegalArgumentException) { }
    }

    @Test fun crudConImagenRealCategoriaLibreYBorradoDeCarritos() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        var archivo = ""
        try {
            val admin = AdministracionRepository(db, context)
            admin.preparar()
            admin.ingresar("admin@artesaniapp.cl", "Admin2026!")
            val id = admin.guardar(ArticuloTienda(nombre = "Collar artesanal", categoria = "Mi categoría libre", precio = 12500), ImagenPruebaProvider.URI)
            val articulo = db.administracionDao().buscarArticulo(id)!!
            archivo = articulo.imagenArchivo
            assertEquals("Mi categoría libre", articulo.categoria)
            assertTrue((ImagenesArticulos(context).archivo(archivo)?.length() ?: 0L) > 0)
            admin.guardar(articulo.copy(nombre = "Collar renovado", precio = 14000), null)
            assertEquals(archivo, db.administracionDao().buscarArticulo(id)?.imagenArchivo)
            assertEquals(14000, db.administracionDao().buscarArticulo(id)?.precio)
            val cliente = AdministracionRepository(db, context)
            cliente.ingresar("ale@artesaniapp.cl", "123456")
            val tienda = TiendaRepository(db, cliente).apply { cuenta.value = "ale@artesaniapp.cl" }
            tienda.agregar(id)
            val pedido = tienda.confirmarCompra()
            assertTrue(db.tiendaDao().buscarPedido(pedido)!!.resumen.contains("Collar renovado"))
            tienda.agregar(id)
            admin.eliminar(id)
            assertNull(db.administracionDao().buscarArticulo(id))
            assertTrue(db.administracionDao().leerCarrito("ale@artesaniapp.cl").isEmpty())
            assertNotNull(ImagenesArticulos(context).archivo(archivo))
            assertTrue(db.tiendaDao().buscarPedido(pedido)!!.resumen.contains("Collar renovado"))
            db.administracionDao().leerArticulos().forEach { admin.eliminar(it.id) }
            admin.preparar()
            assertTrue(db.administracionDao().leerArticulos().isEmpty())
        } finally { ImagenesArticulos(context).borrar(archivo); db.close() }
    }

    @Test fun validaRolesBloqueoPersistenteYRegistroSinEscalarPermisos() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val admin = AdministracionRepository(db, context)
            admin.preparar()
            val cliente = AdministracionRepository(db, context)
            val cuenta = cliente.registrar("Ana", " ANA@CORREO.CL ", "clave123")
            assertFalse(cuenta.administrador)
            assertEquals("ana@correo.cl", cuenta.correo)
            assertNotEquals("clave123", cuenta.claveProtegida)
            rechaza { cliente.exigirAdministrador() }
            rechaza { cliente.guardar(ArticuloTienda(nombre = "Intruso", categoria = "Otra", precio = 100), ImagenPruebaProvider.URI) }
            rechaza { cliente.eliminar(1) }
            rechaza { cliente.bloquear("ale@artesaniapp.cl", true) }
            admin.ingresar("admin@artesaniapp.cl", "Admin2026!")
            rechaza { admin.exigirCliente() }
            rechaza { admin.bloquear("admin@artesaniapp.cl", true) }
            admin.bloquear("ana@correo.cl", true)
            assertTrue(cliente.usuario.first { it?.bloqueado == true }!!.bloqueado)
            rechaza { cliente.exigirCliente() }
            rechaza { cliente.ingresar("ana@correo.cl", "clave123") }
            val nuevaSesion = AdministracionRepository(db, context)
            rechaza { nuevaSesion.ingresar("ana@correo.cl", "clave123") }
            admin.bloquear("ana@correo.cl", false)
            assertFalse(nuevaSesion.ingresar("ana@correo.cl", "clave123").bloqueado)
            rechaza { admin.guardar(ArticuloTienda(nombre = "Artículo", categoria = "", precio = 1000), ImagenPruebaProvider.URI) }
            rechaza { admin.guardar(ArticuloTienda(nombre = "Artículo", categoria = "Nueva", precio = -1), ImagenPruebaProvider.URI) }
            rechaza { admin.guardar(ArticuloTienda(nombre = "Artículo", categoria = "Nueva", precio = 1000), null) }
        } finally { db.close() }
    }

    @Test fun conservaDatosAlMigrarDesdeVersionUnoYVersionDos() = runBlocking {
        for (version in listOf(1, 2)) {
            val nombre = "migracion_crud_${version}_${System.nanoTime()}"
            val file = context.getDatabasePath(nombre)
            file.parentFile?.mkdirs()
            SQLiteDatabase.openOrCreateDatabase(file, null).use { vieja ->
                vieja.execSQL("CREATE TABLE carrito (productoId INTEGER NOT NULL PRIMARY KEY, cantidad INTEGER NOT NULL)")
                vieja.execSQL("CREATE TABLE pedidos (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, fecha INTEGER NOT NULL, total INTEGER NOT NULL, resumen TEXT NOT NULL, unidades INTEGER NOT NULL)")
                vieja.execSQL("INSERT INTO carrito VALUES (1, 2)")
                vieja.execSQL("INSERT INTO pedidos VALUES (1, 1000, 8000, '1 × Figura de madera: 8000 CLP', 1)")
                vieja.version = version
            }
            val db = Room.databaseBuilder(context, AppDatabase::class.java, nombre)
                .addMigrations(AppDatabase.MIGRATION_1_3, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4).build()
            try {
                assertEquals(8000, db.tiendaDao().buscarPedido(1)?.total)
                assertEquals("Figura de madera", db.tiendaDao().buscarPedido(1)?.nombreArticulo)
                assertEquals(1, db.tiendaDao().buscarPedido(1)?.imagenBase)
                assertEquals(2, db.administracionDao().leerCarrito("ale@artesaniapp.cl").single().cantidad)
                assertEquals("ale@artesaniapp.cl", db.administracionDao().cuentaDelPedido(1))
            } finally { db.close(); context.deleteDatabase(nombre) }
        }
    }

    @Test fun historialConservaNombreYFotoAunqueElAdministradorCambieOBorreElArticulo() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        var primera = ""
        var segunda = ""
        try {
            val admin = AdministracionRepository(db, context)
            admin.preparar()
            admin.ingresar("admin@artesaniapp.cl", "Admin2026!")
            val id = admin.guardar(ArticuloTienda(nombre = "Jarrón comprado", categoria = "Cerámica", precio = 10000), ImagenPruebaProvider.URI)
            val original = db.administracionDao().buscarArticulo(id)!!
            primera = original.imagenArchivo
            val cliente = AdministracionRepository(db, context)
            cliente.ingresar("ale@artesaniapp.cl", "123456")
            val tienda = TiendaRepository(db, cliente).apply { cuenta.value = "ale@artesaniapp.cl" }
            tienda.agregar(id)
            val pedidoId = tienda.confirmarCompra()
            admin.guardar(original.copy(nombre = "Jarrón modificado"), ImagenPruebaProvider.URI)
            segunda = db.administracionDao().buscarArticulo(id)!!.imagenArchivo
            assertNotEquals(primera, segunda)
            admin.eliminar(id)
            val pedido = db.tiendaDao().buscarPedido(pedidoId)!!
            assertEquals("Jarrón comprado", pedido.nombreArticulo)
            assertEquals(primera, pedido.imagenArchivo)
            assertNotNull(ImagenesArticulos(context).archivo(primera))
            assertNull(ImagenesArticulos(context).archivo(segunda))
        } finally {
            ImagenesArticulos(context).borrar(primera)
            ImagenesArticulos(context).borrar(segunda)
            db.close()
        }
    }
}
