package com.example.artesaniapp.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.artesaniapp.database.AppDatabase
import com.example.artesaniapp.repository.TiendaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import com.example.artesaniapp.repository.AdministracionRepository
import com.example.artesaniapp.data.CatalogoProductos
import com.example.artesaniapp.model.UsuarioTienda
import com.example.artesaniapp.model.ArticuloTienda
import android.net.Uri
import kotlinx.coroutines.Job

class TiendaViewModel(application: Application) : AndroidViewModel(application) {
    private val administracion = AdministracionRepository(AppDatabase.getDatabase(application), application)
    private val repository = TiendaRepository(AppDatabase.getDatabase(application), administracion)
    private var observarSesion: Job? = null
    var usuario by mutableStateOf<UsuarioTienda?>(null)
        private set
    var listo by mutableStateOf(false)
        private set
    val catalogo = repository.catalogo.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CatalogoProductos.productos)
    val articulos = administracion.articulos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val usuarios = administracion.usuarios.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val carrito = repository.carrito.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val pedidos = repository.pedidos.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    var ocupado by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf("")
        private set
    var error by mutableStateOf("")
        private set

    init { ejecutar { administracion.preparar(); listo = true } }

    private fun activarSesion(cuenta: UsuarioTienda) {
        usuario = cuenta
        repository.cuenta.value = cuenta.correo
        observarSesion?.cancel()
        observarSesion = viewModelScope.launch {
            administracion.usuario.collect { actual ->
                if (actual?.correo == cuenta.correo) {
                    if (actual.bloqueado) {
                        administracion.cerrarSesion()
                        repository.cuenta.value = ""
                        usuario = null
                        error = "Tu cuenta está bloqueada. Contacta con la tienda."
                    } else usuario = actual
                }
            }
        }
    }
    fun ingresar(correo: String, clave: String, onListo: (Boolean) -> Unit) = ejecutar {
        check(listo) { "Espera mientras se prepara la tienda" }
        val cuenta = administracion.ingresar(correo, clave)
        activarSesion(cuenta)
        onListo(cuenta.administrador)
    }
    fun registrar(nombre: String, correo: String, clave: String, onListo: () -> Unit) = ejecutar {
        activarSesion(administracion.registrar(nombre, correo, clave))
        onListo()
    }
    fun cerrarSesion() {
        observarSesion?.cancel()
        administracion.cerrarSesion()
        repository.cuenta.value = ""
        usuario = null
        limpiarAvisos()
    }
    fun guardarArticulo(articulo: ArticuloTienda, imagen: Uri?, onListo: () -> Unit) = ejecutar {
        administracion.guardar(articulo, imagen)
        onListo()
    }
    fun eliminarArticulo(id: Int) = ejecutar {
        administracion.eliminar(id)
        mensaje = "Artículo eliminado"
    }
    fun bloquearUsuario(correo: String, bloquear: Boolean) = ejecutar {
        administracion.bloquear(correo, bloquear)
        mensaje = if (bloquear) "Usuario bloqueado" else "Usuario habilitado"
    }

    fun limpiarAvisos() {
        mensaje = ""
        error = ""
    }

    private fun ejecutar(accion: suspend () -> Unit) {
        if (ocupado) return
        ocupado = true
        limpiarAvisos()
        viewModelScope.launch {
            try {
                accion()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                error = exception.message ?: "No se pudo guardar el cambio. Inténtalo de nuevo."
            } finally {
                ocupado = false
            }
        }
    }

    fun agregar(id: Int) = ejecutar {
        repository.agregar(id)
        mensaje = "Producto añadido al carrito"
    }

    fun cambiarCantidad(id: Int, cambio: Int) = ejecutar {
        repository.cambiarCantidad(id, cambio)
    }

    fun eliminar(id: Int) = ejecutar { repository.eliminar(id) }
    fun vaciar() = ejecutar { repository.vaciar() }

    fun confirmarCompra(onConfirmado: (Long) -> Unit) = ejecutar {
        val id = repository.confirmarCompra()
        onConfirmado(id)
    }

    suspend fun buscarPedido(id: Long) = repository.buscarPedido(id)
}
