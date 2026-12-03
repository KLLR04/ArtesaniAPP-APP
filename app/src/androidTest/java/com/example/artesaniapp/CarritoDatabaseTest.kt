package com.example.artesaniapp

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.artesaniapp.database.AppDatabase
import com.example.artesaniapp.model.CarritoItem
import com.example.artesaniapp.repository.TiendaRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CarritoDatabaseTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun sumaCantidadesYGuardaPedidoSinDuplicarCompra() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val repository = TiendaRepository(db)
            val tareas = List(4) { launch { repository.agregar(1) } }
            tareas.forEach { it.join() }
            repository.agregar(2)
            assertEquals(4, db.tiendaDao().buscarItem(1)?.cantidad)
            repository.cambiarCantidad(1, -1)
            val id = repository.confirmarCompra()
            val pedido = db.tiendaDao().buscarPedido(id)!!
            assertEquals(32000, pedido.total)
            assertEquals(4, pedido.unidades)
            assertTrue(pedido.resumen.contains("3 × Figura de madera"))
            assertTrue(db.tiendaDao().leerCarrito().isEmpty())
            try {
                repository.confirmarCompra()
                fail("No debe permitir comprar un carrito vacío")
            } catch (_: IllegalStateException) { }
            assertEquals(1, db.tiendaDao().observarPedidos().first().size)
        } finally { db.close() }
    }

    @Test
    fun conservaCarritoYPedidosAlCerrarYAbrirLaBase() = runBlocking {
        val nombre = "prueba_persistencia_${System.nanoTime()}"
        var db = Room.databaseBuilder(context, AppDatabase::class.java, nombre).build()
        try {
            TiendaRepository(db).agregar(3)
            db.close()
            db = Room.databaseBuilder(context, AppDatabase::class.java, nombre).build()
            assertEquals(3, db.tiendaDao().leerCarrito().single().productoId)
            val id = TiendaRepository(db).confirmarCompra()
            db.close()
            db = Room.databaseBuilder(context, AppDatabase::class.java, nombre).build()
            assertEquals(8000, db.tiendaDao().buscarPedido(id)?.total)
            assertTrue(db.tiendaDao().leerCarrito().isEmpty())
        } finally {
            db.close()
            context.deleteDatabase(nombre)
        }
    }

    @Test
    fun rechazaCantidadesInvalidasYNoBorraCarritoSiFallaLaCompra() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val repository = TiendaRepository(db)
            repository.agregar(1)
            try {
                repository.cambiarCantidad(1, -1)
                fail("No debe guardar cantidad cero")
            } catch (_: IllegalArgumentException) { }
            assertEquals(1, db.tiendaDao().buscarItem(1)?.cantidad)
            db.tiendaDao().guardarItem(CarritoItem(999, 1))
            try {
                repository.confirmarCompra()
                fail("No debe confirmar un producto inexistente")
            } catch (_: IllegalArgumentException) { }
            assertEquals(2, db.tiendaDao().leerCarrito().size)
            assertTrue(db.tiendaDao().observarPedidos().first().isEmpty())
        } finally { db.close() }
    }
}
