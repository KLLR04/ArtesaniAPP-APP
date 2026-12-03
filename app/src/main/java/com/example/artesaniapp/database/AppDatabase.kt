package com.example.artesaniapp.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.artesaniapp.dao.TiendaDao
import com.example.artesaniapp.model.CarritoItem
import com.example.artesaniapp.model.PedidoLocal
import com.example.artesaniapp.model.*
import com.example.artesaniapp.dao.AdministracionDao
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [CarritoItem::class, PedidoLocal::class, UsuarioTienda::class,
    ArticuloTienda::class, ConfiguracionTienda::class, CarritoCuenta::class, PedidoCuenta::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tiendaDao(): TiendaDao
    abstract fun administracionDao(): AdministracionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private fun crearTablasAdministracion(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS usuarios_tienda (correo TEXT NOT NULL PRIMARY KEY, nombre TEXT NOT NULL, claveProtegida TEXT NOT NULL, administrador INTEGER NOT NULL, bloqueado INTEGER NOT NULL)")
            db.execSQL("CREATE TABLE IF NOT EXISTS articulos_tienda (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT NOT NULL, categoria TEXT NOT NULL, precio INTEGER NOT NULL, descripcion TEXT NOT NULL, imagenArchivo TEXT NOT NULL, imagenBase INTEGER NOT NULL)")
            db.execSQL("CREATE TABLE IF NOT EXISTS configuracion_tienda (clave TEXT NOT NULL PRIMARY KEY, valor TEXT NOT NULL)")
            db.execSQL("CREATE TABLE IF NOT EXISTS carritos_cuenta (correo TEXT NOT NULL, productoId INTEGER NOT NULL, cantidad INTEGER NOT NULL, PRIMARY KEY(correo, productoId))")
            db.execSQL("CREATE TABLE IF NOT EXISTS pedidos_cuenta (pedidoId INTEGER NOT NULL PRIMARY KEY, correo TEXT NOT NULL)")
            db.execSQL("INSERT OR IGNORE INTO carritos_cuenta SELECT 'ale@artesaniapp.cl', productoId, cantidad FROM carrito")
            db.execSQL("INSERT OR IGNORE INTO pedidos_cuenta SELECT id, 'ale@artesaniapp.cl' FROM pedidos")
        }
        val MIGRATION_1_3 = object : Migration(1, 3) {
            override fun migrate(db: SupportSQLiteDatabase) = crearTablasAdministracion(db)
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) = crearTablasAdministracion(db)
        }
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pedidos ADD COLUMN nombreArticulo TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE pedidos ADD COLUMN imagenArchivo TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE pedidos ADD COLUMN imagenBase INTEGER NOT NULL DEFAULT 0")
                db.query("SELECT id, resumen FROM pedidos").use { pedidos ->
                    while (pedidos.moveToNext()) {
                        val nombre = pedidos.getString(1).substringBefore('\n').substringAfter("× ", "").substringBeforeLast(":", "").trim()
                        var archivo = ""
                        var base = com.example.artesaniapp.data.CatalogoProductos.productos.find { it.nombre == nombre }?.id ?: 0
                        db.query("SELECT imagenArchivo, imagenBase FROM articulos_tienda WHERE nombre = ? LIMIT 1", arrayOf(nombre)).use { articulo ->
                            if (articulo.moveToFirst()) { archivo = articulo.getString(0); base = articulo.getInt(1) }
                        }
                        db.execSQL("UPDATE pedidos SET nombreArticulo = ?, imagenArchivo = ?, imagenBase = ? WHERE id = ?",
                            arrayOf(nombre, archivo, base, pedidos.getLong(0)))
                    }
                }
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "artesaniapp_tienda"
                ).addMigrations(MIGRATION_1_3, MIGRATION_2_3, MIGRATION_3_4).build().also { INSTANCE = it }
            }
        }
    }
}
