package com.example.ms_catalogo.service;

import com.example.ms_catalogo.model.Categoria;
import com.example.ms_catalogo.model.Producto;
import com.example.ms_catalogo.repository.CategoriaRepository;
import com.example.ms_catalogo.repository.FavoritoRepository;
import com.example.ms_catalogo.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class ProductoService {

    // Limites que aplica la app al guardar un articulo
    private static final BigDecimal PRECIO_MAXIMO = new BigDecimal("10000000");
    private static final Map<String, String> EXTENSIONES = Map.of(
            MediaType.IMAGE_JPEG_VALUE, ".jpg",
            MediaType.IMAGE_PNG_VALUE, ".png",
            "image/webp", ".webp"
    );
    private static final String PREFIJO_IMAGEN = "/api/productos/";
    private static final String SUFIJO_IMAGEN = "/imagen";

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final FavoritoRepository favoritoRepository;
    private final Path directorioImagenes;
    private final int stockPorDefecto;

    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository,
            FavoritoRepository favoritoRepository,
            @Value("${catalogo.imagenes.directorio:imagenes-productos}") String directorioImagenes,
            @Value("${catalogo.stock-por-defecto:100}") int stockPorDefecto) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.favoritoRepository = favoritoRepository;
        this.directorioImagenes = Path.of(directorioImagenes).toAbsolutePath().normalize();
        this.stockPorDefecto = stockPorDefecto;
    }

    // ==========================================
    // LISTAR / BUSCAR PRODUCTOS
    // ==========================================
    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    // Busca por nombre, descripcion o nombre de categoria (barra de busqueda de la app)
    public List<Producto> buscarProductos(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarProductos();
        }
        return productoRepository.buscar(texto.trim());
    }

    // ==========================================
    // OBTENER PRODUCTO POR ID
    // ==========================================
    public Producto obtenerProducto(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado"
                ));
    }

    // ==========================================
    // LISTAR PRODUCTOS POR CATEGORIA
    // ==========================================
    public List<Producto> listarPorCategoria(Integer idCategoria) {
        return productoRepository.findByCategoria_IdCategoria(idCategoria);
    }

    // ==========================================
    // CREAR PRODUCTO
    // ==========================================
    @Transactional
    public Producto crearProducto(Producto producto) {
        validarYCompletar(producto);
        Categoria categoria = obtenerCategoriaValida(producto);
        producto.setIdProducto(null);
        producto.setCategoria(categoria);
        return productoRepository.save(producto);
    }

    // ==========================================
    // ACTUALIZAR PRODUCTO
    // ==========================================
    @Transactional
    public Producto actualizarProducto(Integer id, Producto datos) {
        Producto producto = obtenerProducto(id);
        // Si la app no envia stock, disponibilidad o imagen se conservan los actuales
        if (datos.getStock() == null) datos.setStock(producto.getStock());
        if (datos.getDisponibilidad() == null) datos.setDisponibilidad(producto.getDisponibilidad());
        if (datos.getImagenUrl() == null) datos.setImagenUrl(producto.getImagenUrl());
        validarYCompletar(datos);
        Categoria categoria = obtenerCategoriaValida(datos);
        producto.setNombre(datos.getNombre());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setStock(datos.getStock());
        producto.setDisponibilidad(datos.getDisponibilidad());
        producto.setImagenUrl(datos.getImagenUrl());
        producto.setCategoria(categoria);
        return productoRepository.save(producto);
    }

    // ==========================================
    // ELIMINAR PRODUCTO
    // (se retira tambien de los favoritos; los carritos de
    //  ms-pedidos descartan solos los productos que ya no existen)
    // ==========================================
    @Transactional
    public void eliminarProducto(Integer id) {
        Producto producto = obtenerProducto(id);
        String imagen = producto.getImagenUrl();
        favoritoRepository.eliminarPorProducto(id);
        productoRepository.delete(producto);
        borrarImagenLocal(imagen);
    }

    // ==========================================
    // IMAGEN DEL PRODUCTO
    // ==========================================
    @Transactional
    public Producto guardarImagen(Integer id, MultipartFile archivo) {
        Producto producto = obtenerProducto(id);
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una imagen para el articulo");
        }
        String extension = EXTENSIONES.get(
                archivo.getContentType() == null ? "" : archivo.getContentType().toLowerCase(Locale.ROOT));
        if (extension == null) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "La imagen debe ser JPG, PNG o WEBP");
        }
        String nombreArchivo = id + "-" + UUID.randomUUID() + extension;
        try (InputStream contenido = archivo.getInputStream()) {
            Files.createDirectories(directorioImagenes);
            Files.copy(contenido, directorioImagenes.resolve(nombreArchivo), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException error) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar la imagen", error);
        }
        String anterior = producto.getImagenUrl();
        producto.setImagenUrl(PREFIJO_IMAGEN + id + SUFIJO_IMAGEN + "?archivo=" + nombreArchivo);
        Producto guardado = productoRepository.save(producto);
        borrarImagenLocal(anterior);
        return guardado;
    }

    public Resource obtenerImagen(Integer id) {
        Producto producto = obtenerProducto(id);
        String nombreArchivo = archivoLocal(producto.getImagenUrl());
        if (nombreArchivo == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El producto no tiene una imagen subida");
        }
        try {
            Path ruta = directorioImagenes.resolve(nombreArchivo).normalize();
            Resource recurso = new UrlResource(ruta.toUri());
            if (!ruta.startsWith(directorioImagenes) || !recurso.exists()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada");
            }
            return recurso;
        } catch (MalformedURLException error) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada");
        }
    }

    // Solo las imagenes subidas a este servicio tienen archivo local
    private String archivoLocal(String imagenUrl) {
        if (imagenUrl == null || !imagenUrl.startsWith(PREFIJO_IMAGEN)) return null;
        int posicion = imagenUrl.indexOf("?archivo=");
        if (posicion < 0) return null;
        String nombre = imagenUrl.substring(posicion + "?archivo=".length());
        return nombre.matches("[0-9]+-[0-9a-f\\-]{36}\\.(jpg|png|webp)") ? nombre : null;
    }

    private void borrarImagenLocal(String imagenUrl) {
        String nombre = archivoLocal(imagenUrl);
        if (nombre == null) return;
        try {
            Files.deleteIfExists(directorioImagenes.resolve(nombre));
        } catch (IOException ignorada) {
            // Si no se puede borrar, solo queda un archivo huerfano
        }
    }

    // ==========================================
    // DESCONTAR STOCK
    // ==========================================
    @Transactional
    public void descontarStock(Integer productoId, Integer cantidad) {
        if (productoId == null || productoId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El ID del producto no es valido"
            );
        }
        if (cantidad == null || cantidad <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La cantidad debe ser mayor que cero"
            );
        }
        int filasActualizadas = productoRepository.descontarStock(
                productoId,
                cantidad
        );
        if (filasActualizadas == 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No fue posible descontar el stock. Verifique la disponibilidad y las unidades disponibles"
            );
        }
    }

    // ==========================================
    // VALIDACIONES (mismas reglas que la app)
    // ==========================================
    private void validarYCompletar(Producto producto) {
        String nombre = producto.getNombre() == null ? "" : producto.getNombre().trim();
        if (nombre.length() < 2 || nombre.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre debe tener entre 2 y 100 caracteres");
        }
        producto.setNombre(nombre);
        if (producto.getPrecio() == null
                || producto.getPrecio().compareTo(BigDecimal.ONE) < 0
                || producto.getPrecio().compareTo(PRECIO_MAXIMO) > 0
                || producto.getPrecio().stripTrailingZeros().scale() > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa un precio entero entre 1 y 10000000 CLP");
        }
        // La descripcion es opcional en la app
        String descripcion = producto.getDescripcion() == null ? "" : producto.getDescripcion().trim();
        if (descripcion.length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La descripcion admite hasta 500 caracteres");
        }
        producto.setDescripcion(descripcion);
        // La app no maneja stock ni disponibilidad: se usan valores por defecto
        if (producto.getStock() == null) producto.setStock(stockPorDefecto);
        if (producto.getStock() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El stock no puede ser negativo");
        }
        String disponibilidad = producto.getDisponibilidad() == null
                ? "S" : producto.getDisponibilidad().trim().toUpperCase(Locale.ROOT);
        if (!disponibilidad.equals("S") && !disponibilidad.equals("N")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La disponibilidad debe ser S o N");
        }
        producto.setDisponibilidad(disponibilidad);
        if (producto.getImagenUrl() != null && producto.getImagenUrl().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La ruta de la imagen es demasiado larga");
        }
    }

    // ==========================================
    // VALIDAR CATEGORIA
    // Se acepta por id ({"categoria":{"idCategoria":1}}) o por nombre
    // ({"categoria":{"nombre":"Madera"}}), como la categoria libre de la app.
    // Si el nombre no existe se crea la categoria.
    // ==========================================
    private Categoria obtenerCategoriaValida(Producto producto) {
        Categoria datos = producto.getCategoria();
        if (datos == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar una categoria");
        }
        if (datos.getIdCategoria() != null) {
            return categoriaRepository.findById(datos.getIdCategoria())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Categoria no encontrada"
                    ));
        }
        String nombre = datos.getNombre() == null ? "" : datos.getNombre().trim();
        if (nombre.isEmpty() || nombre.length() > 60) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa una categoria de hasta 60 caracteres");
        }
        return categoriaRepository.findFirstByNombreIgnoreCase(nombre)
                .orElseGet(() -> {
                    Categoria nueva = new Categoria();
                    nueva.setNombre(nombre);
                    nueva.setDescripcion(
                            datos.getDescripcion() == null || datos.getDescripcion().isBlank()
                                    ? nombre : datos.getDescripcion().trim());
                    return categoriaRepository.save(nueva);
                });
    }
}
