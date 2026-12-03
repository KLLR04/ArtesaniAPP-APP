package com.example.artesaniapp

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.room.withTransaction
import com.example.artesaniapp.database.AppDatabase
import org.json.JSONArray
import org.json.JSONObject

fun esperarLogin(regla: ComposeContentTestRule) {
    regla.waitUntil(15000) {
        regla.onAllNodes(hasText("Iniciar sesion") and hasClickAction()).fetchSemanticsNodes().any {
            !it.config.contains(SemanticsProperties.Disabled)
        }
    }
}
fun esperarInicio(regla: ComposeContentTestRule) {
    regla.waitUntil(15000) { regla.onAllNodesWithContentDescription("Abrir lector QR").fetchSemanticsNodes().isNotEmpty() }
}
object RespaldoCrudTest {
    private val tablas = listOf("carrito", "pedidos", "usuarios_tienda", "articulos_tienda", "configuracion_tienda", "carritos_cuenta", "pedidos_cuenta")
    suspend fun guardar(db: AppDatabase): JSONObject = db.withTransaction {
        val datos = JSONObject()
        tablas.forEach { tabla ->
            val filas = JSONArray()
            db.openHelper.writableDatabase.query("SELECT * FROM $tabla").use { cursor ->
                while (cursor.moveToNext()) {
                    val fila = JSONObject()
                    cursor.columnNames.forEachIndexed { i, nombre -> fila.put(nombre,
                        if (cursor.getType(i) == android.database.Cursor.FIELD_TYPE_INTEGER) cursor.getLong(i) else cursor.getString(i)) }
                    filas.put(fila)
                }
            }
            datos.put(tabla, filas)
        }
        datos
    }
    suspend fun restaurar(db: AppDatabase, datos: JSONObject) = db.withTransaction {
        tablas.forEach { tabla ->
            db.openHelper.writableDatabase.execSQL("DELETE FROM $tabla")
            val filas = datos.getJSONArray(tabla)
            for (i in 0 until filas.length()) {
                val fila = filas.getJSONObject(i)
                val valores = ContentValues()
                fila.keys().forEach { nombre ->
                    when (val valor = fila.get(nombre)) {
                        is Number -> valores.put(nombre, valor.toLong())
                        else -> valores.put(nombre, valor.toString())
                    }
                }
                db.openHelper.writableDatabase.insert(tabla, SQLiteDatabase.CONFLICT_ABORT, valores)
            }
        }
    }
}
