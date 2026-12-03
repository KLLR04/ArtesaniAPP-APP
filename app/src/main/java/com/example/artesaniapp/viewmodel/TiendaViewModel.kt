package com.example.artesaniapp.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.artesaniapp.model.ArticuloTienda
import com.example.artesaniapp.model.UsuarioTienda
import com.example.artesaniapp.repository.TiendaApiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// ==========================================
// Estado de la tienda. Los datos vienen del backend (API Gateway);
// Room ya no se usa como fuente de datos.
// ==========================================
class TiendaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TiendaApiRepository(application)
    private var vigilarSesion: Job? = null

    var usuario by mutableStateOf<UsuarioTienda?>(null)
        private set
    // La app ya no necesita preparar una base local
    var listo by mutableStateOf(true)
        private set

    val catalogo = repository.catalogo
    val articulos = repository.articulos
    val usuarios = repository.usuarios
    val carrito = repository.carrito
    val pedidos = repository.pedidos

    var ocupado by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf("")
        private set
    var error by mutableStateOf("")
        private set

    private fun activarSesion(cuenta: UsuarioTienda) {
        usuario = cuenta
        vigilarSesion?.cancel()
        // Igual que antes: si el administrador bloquea la cuenta, la sesion activa se cierra
        vigilarSesion = viewModelScope.launch {
            while (isActive) {
                delay(15_000)
                if (!repository.cuentaSigueHabilitada()) {
                    repository.cerrarSesion()
                    usuario = null
                    error = "Tu cuenta está bloqueada. Contacta con la tienda."
                    break
                }
            }
        }
    }

    fun ingresar(correo: String, clave: String, onListo: (Boolean) -> Unit) = ejecutar {
        val cuenta = repository.ingresar(correo, clave)
        activarSesion(cuenta)
        onListo(cuenta.administrador)
    }

    fun registrar(rut: String, nombre: String, correo: String, clave: String, onListo: () -> Unit) = ejecutar {
        activarSesion(repository.registrar(rut, nombre, correo, clave))
        onListo()
    }

    fun cerrarSesion() {
        vigilarSesion?.cancel()
        repository.cerrarSesion()
        usuario = null
        limpiarAvisos()
    }

    // Vuelve a pedir los datos al servidor (al abrir una pantalla)
    fun recargar() {
        val cuenta = usuario ?: return
        viewModelScope.launch {
            try {
                repository.recargarCatalogo()
                if (cuenta.administrador) repository.recargarUsuarios()
                else { repository.recargarCarrito(); repository.recargarPedidos() }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                // Si falla, se mantienen los datos que ya se mostraban
            }
        }
    }

    fun guardarArticulo(articulo: ArticuloTienda, imagen: Uri?, onListo: () -> Unit) = ejecutar {
        repository.guardar(articulo, imagen)
        onListo()
    }

    fun eliminarArticulo(id: Int) = ejecutar {
        repository.eliminarArticulo(id)
        mensaje = "Artículo eliminado"
    }

    fun bloquearUsuario(correo: String, bloquear: Boolean) = ejecutar {
        repository.bloquear(correo, bloquear)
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
