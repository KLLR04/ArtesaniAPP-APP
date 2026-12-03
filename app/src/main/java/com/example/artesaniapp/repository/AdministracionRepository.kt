package com.example.artesaniapp.repository

import android.content.Context
import android.net.Uri
import android.util.Patterns
import androidx.room.withTransaction
import com.example.artesaniapp.database.AppDatabase
import com.example.artesaniapp.data.CatalogoProductos
import com.example.artesaniapp.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

@OptIn(ExperimentalCoroutinesApi::class)
class AdministracionRepository(private val database: AppDatabase, context: Context) {
    private val dao = database.administracionDao()
    private val imagenes = ImagenesArticulos(context.applicationContext)
    private val sesion = MutableStateFlow<String?>(null)
    val correoSesion: String? get() = sesion.value
    val usuario = sesion.flatMapLatest { correo -> if (correo == null) flowOf(null) else dao.observarUsuario(correo) }
    val usuarios = usuario.flatMapLatest { actual ->
        if (actual?.administrador == true && !actual.bloqueado) dao.observarUsuarios() else flowOf(emptyList())
    }
    val articulos = dao.observarArticulos()

    private fun derivar(texto: String, sal: ByteArray): ByteArray {
        val spec = PBEKeySpec(texto.toCharArray(), sal, 60000, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded }
        finally { spec.clearPassword() }
    }
    private fun proteger(texto: String): String {
        val sal = ByteArray(16).also { SecureRandom().nextBytes(it) }
        fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }
        return hex(sal) + ":" + hex(derivar(texto, sal))
    }
    private fun coincide(texto: String, guardado: String): Boolean {
        val partes = guardado.split(':')
        if (partes.size != 2) return false
        fun bytes(hex: String) = hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        return MessageDigest.isEqual(derivar(texto, bytes(partes[0])), bytes(partes[1]))
    }
    private fun correo(texto: String) = texto.trim().lowercase(Locale.ROOT)

    suspend fun preparar() = withContext(Dispatchers.IO) {
        database.withTransaction {
            if (!dao.inicializado()) {
                CatalogoProductos.productos.forEach { producto ->
                    dao.crearArticulo(ArticuloTienda(producto.id, producto.nombre,
                        producto.categoria, producto.precio,
                        producto.descripcion, imagenBase = producto.id))
                }
                dao.guardarConfiguracion(ConfiguracionTienda("inicializado", "si"))
            }
        }
        if (dao.buscarUsuario("admin@artesaniapp.cl") == null)
            dao.crearUsuario(UsuarioTienda("admin@artesaniapp.cl", "Administrador", proteger("Admin2026!"), administrador = true))
        if (dao.buscarUsuario("ale@artesaniapp.cl") == null)
            dao.crearUsuario(UsuarioTienda("ale@artesaniapp.cl", "Ale", proteger("123456")))
    }

    suspend fun ingresar(email: String, clave: String): UsuarioTienda = withContext(Dispatchers.IO) {
        val usuario = dao.buscarUsuario(correo(email))
        require(usuario != null && coincide(clave, usuario.claveProtegida)) { "Correo o contraseña incorrectos" }
        require(!usuario.bloqueado) { "Tu cuenta está bloqueada. Contacta con la tienda." }
        sesion.value = usuario.correo
        usuario
    }
    suspend fun registrar(nombre: String, email: String, clave: String): UsuarioTienda = withContext(Dispatchers.IO) {
        require(nombre.trim().length in 2..80) { "Ingresa un nombre de 2 a 80 caracteres" }
        require(Patterns.EMAIL_ADDRESS.matcher(correo(email)).matches()) { "Ingresa un correo válido" }
        require(clave.length in 6..100) { "La contraseña debe tener entre 6 y 100 caracteres" }
        val usuario = UsuarioTienda(correo(email), nombre.trim(), proteger(clave))
        require(dao.crearUsuario(usuario) != -1L) { "Ya existe una cuenta con ese correo" }
        sesion.value = usuario.correo
        usuario
    }
    fun cerrarSesion() { sesion.value = null }

    suspend fun exigirAdministrador(): UsuarioTienda {
        val usuario = sesion.value?.let { dao.buscarUsuario(it) }
        require(usuario != null && usuario.administrador && !usuario.bloqueado) { "Acceso exclusivo del administrador" }
        return usuario
    }
    suspend fun exigirCliente(): UsuarioTienda {
        val usuario = sesion.value?.let { dao.buscarUsuario(it) }
        require(usuario != null && !usuario.administrador && !usuario.bloqueado) { "Inicia sesión con una cuenta de cliente habilitada" }
        return usuario
    }

    suspend fun bloquear(email: String, bloquear: Boolean) = database.withTransaction {
        exigirAdministrador()
        val usuario = requireNotNull(dao.buscarUsuario(email)) { "No se encontró el usuario" }
        require(!usuario.administrador) { "No puedes bloquear una cuenta administradora" }
        dao.bloquearUsuario(email, bloquear)
    }

    suspend fun guardar(articulo: ArticuloTienda, imagenElegida: Uri?): Int {
        exigirAdministrador()
        require(articulo.nombre.trim().length in 2..100) { "El nombre debe tener entre 2 y 100 caracteres" }
        require(articulo.categoria.trim().length in 1..60) { "Ingresa una categoría de hasta 60 caracteres" }
        require(articulo.precio in 1..10000000) { "Ingresa un precio entre 1 y 10000000 CLP" }
        val anterior = if (articulo.id == 0) null else requireNotNull(dao.buscarArticulo(articulo.id)) { "El artículo ya no existe" }
        require(articulo.id != 0 || imagenElegida != null) { "Selecciona una imagen para el artículo" }
        val archivoNuevo = imagenElegida?.let { imagenes.importar(it) }
        val cambio = articulo.copy(nombre = articulo.nombre.trim(), categoria = articulo.categoria.trim(),
            descripcion = articulo.descripcion.trim(), imagenArchivo = archivoNuevo ?: anterior?.imagenArchivo.orEmpty())
        val id = try {
            database.withTransaction {
                exigirAdministrador()
                if (cambio.id == 0) dao.crearArticulo(cambio).toInt()
                else {
                    requireNotNull(dao.buscarArticulo(cambio.id)) { "El artículo ya no existe" }
                    dao.actualizarArticulo(cambio)
                    cambio.id
                }
            }
        } catch (error: Exception) { archivoNuevo?.let { imagenes.borrar(it) }; throw error }
        if (archivoNuevo != null && anterior != null && database.tiendaDao().pedidosConImagen(anterior.imagenArchivo) == 0)
            imagenes.borrar(anterior.imagenArchivo)
        return id
    }
    suspend fun eliminar(id: Int) {
        val archivo = database.withTransaction {
            exigirAdministrador()
            val articulo = requireNotNull(dao.buscarArticulo(id)) { "El artículo ya no existe" }
            dao.quitarArticuloDeCarritos(id)
            database.tiendaDao().eliminarItem(id)
            dao.borrarArticulo(id)
            articulo.imagenArchivo
        }
        if (database.tiendaDao().pedidosConImagen(archivo) == 0) imagenes.borrar(archivo)
    }
}
