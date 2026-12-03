package com.example.artesaniapp.view

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.artesaniapp.R
import com.example.artesaniapp.data.CatalogoProductos
import com.example.artesaniapp.model.ArticuloTienda
import com.example.artesaniapp.model.UsuarioTienda
import com.example.artesaniapp.ui.theme.BordeSuave

private val vinoAdmin = Color(0xFF722F37)
private val azulAdmin = Color(0xFF00008B)

@Composable
fun CampoAdministracion(etiqueta: String, texto: String, cambio: (String) -> Unit, numerico: Boolean = false) {
    OutlinedTextField(value = texto, onValueChange = cambio, label = { Text(etiqueta) }, modifier = Modifier.fillMaxWidth(),
        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = if (numerico) KeyboardType.Number else KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
            focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
            focusedLabelColor = Color(0xFF00008B), unfocusedLabelColor = Color.DarkGray,
            focusedBorderColor = Color(0xFF00008B), unfocusedBorderColor = Color.DarkGray))
}

@Composable
fun MarcoAdministracion(titulo: String, ocupado: Boolean, onArticulos: () -> Unit, onUsuarios: () -> Unit,
    onSalir: () -> Unit, contenido: @Composable () -> Unit) {
    val usuariosActiva = titulo.contains("Usuario", ignoreCase = true)
    Scaffold(containerColor = Color.White, contentColor = Color.Black, topBar = {
        Surface(color = vinoAdmin, contentColor = Color.White) {
            Column(Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White).padding(5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(painterResource(R.drawable.logo), "ArtesaniApp",
                            contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("Administración", fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onSalir, enabled = !ocupado) { Text("Cerrar sesión", color = Color.White) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PestanaAdmin("Artículos", !usuariosActiva, Modifier.weight(1f), !ocupado) { if (usuariosActiva) onArticulos() }
                    PestanaAdmin("Usuarios", usuariosActiva, Modifier.weight(1f), !ocupado) { if (!usuariosActiva) onUsuarios() }
                }
            }
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(titulo, color = vinoAdmin, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            contenido()
        }
    }
}

@Composable
private fun PestanaAdmin(texto: String, activa: Boolean, modifier: Modifier = Modifier, habilitada: Boolean = true, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = habilitada,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (activa) Color.White else Color.White.copy(alpha = 0.18f),
        contentColor = if (activa) vinoAdmin else Color.White
    ) {
        Text(texto, modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
            textAlign = TextAlign.Center, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun ChipCategoria(texto: String) {
    Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFF3E6E8), contentColor = vinoAdmin) {
        Text(texto, modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
            fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

private fun precioCLP(p: Int): String = "$" + "%,d".format(p).replace(",", ".")

@Composable
fun CatalogoAdministracion(articulos: List<ArticuloTienda>, ocupado: Boolean, mensaje: String, error: String,
    onCrear: () -> Unit, onEditar: (Int) -> Unit, onEliminar: (Int) -> Unit) {
    var borrarId by rememberSaveable { mutableStateOf<Int?>(null) }
    Button(onClick = onCrear, enabled = !ocupado, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp), colors = coloresBotonTienda()) {
        Icon(Icons.Filled.Add, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Crear artículo")
    }
    AvisosAdministracion(mensaje, error)
    if (articulos.isEmpty()) Text("No hay artículos. Crea el primero para mostrarlo en la tienda.")
    articulos.forEach { articulo ->
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White, contentColor = Color.Black),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.dp, BordeSuave, RoundedCornerShape(12.dp))
                            .padding(6.dp)
                    ) {
                        ImagenProducto(CatalogoProductos.buscarPorId(articulo.imagenBase)?.imagen ?: R.drawable.figura_madera,
                            articulo.imagenArchivo, articulo.nombre, Modifier.fillMaxSize(), ContentScale.Fit)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(articulo.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        if (articulo.categoria.isNotBlank()) ChipCategoria(articulo.categoria)
                        Text(precioCLP(articulo.precio), color = azulAdmin, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                }
                if (articulo.descripcion.isNotBlank()) Text(articulo.descripcion)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { onEditar(articulo.id) }, enabled = !ocupado, modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEAEAFF), contentColor = azulAdmin)) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp)); Text("Editar")
                    }
                    Button(onClick = { borrarId = articulo.id }, enabled = !ocupado, modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF7E9EB), contentColor = vinoAdmin)) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp)); Text("Borrar")
                    }
                }
            }
        }
    }
    val articulo = articulos.find { it.id == borrarId }
    if (articulo != null) AlertDialog(onDismissRequest = { borrarId = null }, title = { Text("¿Borrar ${articulo.nombre}?") },
        text = { Text("Se retirará de la tienda y de los carritos. Los pedidos anteriores conservarán su detalle.") },
        confirmButton = { TextButton(onClick = { borrarId = null; onEliminar(articulo.id) }) { Text("Sí, borrar") } },
        dismissButton = { TextButton(onClick = { borrarId = null }) { Text("Cancelar") } })
}

@Composable
fun FormularioArticulo(articulo: ArticuloTienda?, ocupado: Boolean, error: String,
    onGuardar: (ArticuloTienda, Uri?) -> Unit, onCancelar: () -> Unit) {
    var nombre by rememberSaveable(articulo?.id) { mutableStateOf(articulo?.nombre ?: "") }
    var categoria by rememberSaveable(articulo?.id) { mutableStateOf(articulo?.categoria ?: "") }
    var precio by rememberSaveable(articulo?.id) { mutableStateOf(articulo?.precio?.toString() ?: "") }
    var descripcion by rememberSaveable(articulo?.id) { mutableStateOf(articulo?.descripcion ?: "") }
    var imagenElegida by rememberSaveable(articulo?.id) { mutableStateOf<String?>(null) }
    var errorLocal by remember { mutableStateOf("") }
    val context = LocalContext.current
    val selector = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            catch (_: SecurityException) { }
            imagenElegida = uri.toString()
            errorLocal = ""
        }
    }
    if (imagenElegida != null || articulo != null) Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, BordeSuave, RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        ImagenProducto(
            CatalogoProductos.buscarPorId(articulo?.imagenBase ?: 1)?.imagen ?: R.drawable.figura_madera,
            imagenElegida ?: articulo?.imagenArchivo.orEmpty(), "Vista previa del artículo",
            Modifier.fillMaxSize(), ContentScale.Fit)
    }
    Button(onClick = { selector.launch(arrayOf("image/*")) }, enabled = !ocupado, colors = coloresBotonTienda()) {
        Text(if (imagenElegida == null && articulo == null) "Elegir imagen" else "Cambiar imagen")
    }
    CampoAdministracion("Nombre del artículo", nombre, { nombre = it })
    CampoAdministracion("Categoría del artículo", categoria, { categoria = it })
    CampoAdministracion("Precio CLP", precio, { precio = it }, numerico = true)
    CampoAdministracion("Descripción (opcional)", descripcion, { descripcion = it })
    Button(onClick = {
        val valor = precio.toIntOrNull()
        errorLocal = if (valor == null) "Ingresa el precio en pesos, sin puntos ni decimales" else ""
        if (valor != null) onGuardar(ArticuloTienda(articulo?.id ?: 0, nombre, categoria, valor, descripcion,
            articulo?.imagenArchivo.orEmpty(), articulo?.imagenBase ?: 1), imagenElegida?.let(Uri::parse))
    }, enabled = !ocupado, modifier = Modifier.fillMaxWidth(), colors = coloresBotonTienda()) {
        Text(if (ocupado) "Guardando…" else "Guardar artículo")
    }
    AvisosAdministracion("", errorLocal.ifEmpty { error })
    TextButton(onClick = onCancelar, enabled = !ocupado) { Text("Volver al catálogo", color = vinoAdmin) }
}

@Composable
fun UsuariosAdministracion(usuarios: List<UsuarioTienda>, ocupado: Boolean, mensaje: String, error: String,
    onBloquear: (String, Boolean) -> Unit) {
    var consulta by rememberSaveable { mutableStateOf("") }
    var cambiarCorreo by rememberSaveable { mutableStateOf<String?>(null) }
    CampoAdministracion("Buscar usuario", consulta, { consulta = it })
    AvisosAdministracion(mensaje, error)
    val clientes = usuarios.filter { !it.administrador && (it.nombre.contains(consulta, true) || it.correo.contains(consulta, true)) }
    if (clientes.isEmpty()) Text("No hay usuarios que coincidan con la búsqueda")
    clientes.forEach { usuario ->
        OutlinedCard(Modifier.fillMaxWidth(), colors = CardDefaults.outlinedCardColors(containerColor = Color.White, contentColor = Color.Black)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(usuario.nombre, fontWeight = FontWeight.Bold)
                Text(usuario.correo)
                Text(if (usuario.bloqueado) "Bloqueado" else "Habilitado")
                Button(onClick = { cambiarCorreo = usuario.correo }, enabled = !ocupado, colors = coloresBotonTienda()) {
                    Text(if (usuario.bloqueado) "Desbloquear usuario" else "Bloquear usuario")
                }
            }
        }
    }
    val usuario = usuarios.find { it.correo == cambiarCorreo }
    if (usuario != null) AlertDialog(onDismissRequest = { cambiarCorreo = null },
        title = { Text(if (usuario.bloqueado) "¿Habilitar a ${usuario.nombre}?" else "¿Bloquear a ${usuario.nombre}?") },
        text = { Text(if (usuario.bloqueado) "Podrá volver a entrar a la aplicación." else "No podrá iniciar sesión ni seguir usando su cuenta mientras esté bloqueado.") },
        confirmButton = { TextButton(onClick = { cambiarCorreo = null; onBloquear(usuario.correo, !usuario.bloqueado) }) { Text("Confirmar") } },
        dismissButton = { TextButton(onClick = { cambiarCorreo = null }) { Text("Cancelar") } })
}

@Composable
fun AvisosAdministracion(mensaje: String, error: String) {
    if (mensaje.isNotEmpty()) Text(mensaje, color = Color(0xFF00008B))
    if (error.isNotEmpty()) Text(error, color = Color(0xFFB3261E))
}
