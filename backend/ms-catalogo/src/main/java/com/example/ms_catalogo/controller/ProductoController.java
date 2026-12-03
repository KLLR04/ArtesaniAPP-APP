package com.example.ms_catalogo.controller;

import com.example.ms_catalogo.model.Producto;
import com.example.ms_catalogo.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Catalogo de articulos. Consultas publicas; cambios solo ADMINISTRADOR")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Listar productos o buscarlos por nombre, descripcion o categoria")
    public ResponseEntity<List<Producto>> listarProductos(
            @Parameter(description = "Texto a buscar (opcional)")
            @RequestParam(name = "buscar", required = false) String buscar) {
        return ResponseEntity.ok(productoService.buscarProductos(buscar));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un producto por su ID")
    public ResponseEntity<Producto> obtenerProducto(@PathVariable Integer id) {
        return ResponseEntity.ok(productoService.obtenerProducto(id));
    }

    @GetMapping("/categoria/{idCategoria}")
    @Operation(summary = "Listar productos de una categoria")
    public ResponseEntity<List<Producto>> listarPorCategoria(
            @PathVariable Integer idCategoria) {
        return ResponseEntity.ok(
                productoService.listarPorCategoria(idCategoria)
        );
    }

    @PostMapping
    @Operation(summary = "Crear producto (ADMINISTRADOR)",
            description = "La categoria se puede indicar por id {\"idCategoria\":1} o por nombre {\"nombre\":\"Madera\"}; "
                    + "si el nombre no existe se crea. Stock y disponibilidad son opcionales.")
    public ResponseEntity<Producto> crearProducto(@RequestBody Producto producto) {
        Producto nuevoProducto = productoService.crearProducto(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoProducto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto (ADMINISTRADOR)")
    public ResponseEntity<Producto> actualizarProducto(
            @PathVariable Integer id,
            @RequestBody Producto producto) {
        return ResponseEntity.ok(
                productoService.actualizarProducto(id, producto)
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto (ADMINISTRADOR)",
            description = "Tambien lo retira de los favoritos. Los pedidos anteriores conservan su resumen.")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Integer id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // IMAGEN DEL PRODUCTO
    // ==========================================

    @PostMapping(value = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir o reemplazar la imagen del producto (ADMINISTRADOR)",
            description = "Acepta JPG, PNG o WEBP. Actualiza imagenUrl del producto.")
    public ResponseEntity<Producto> subirImagen(
            @PathVariable Integer id,
            @RequestParam("archivo") MultipartFile archivo) {
        return ResponseEntity.ok(productoService.guardarImagen(id, archivo));
    }

    @GetMapping("/{id}/imagen")
    @Operation(summary = "Descargar la imagen subida del producto")
    public ResponseEntity<Resource> obtenerImagen(@PathVariable Integer id) {
        Resource imagen = productoService.obtenerImagen(id);
        MediaType tipo = MediaTypeFactory.getMediaType(imagen)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok().contentType(tipo).body(imagen);
    }
}
