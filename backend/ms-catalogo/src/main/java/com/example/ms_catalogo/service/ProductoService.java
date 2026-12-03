package com.example.ms_catalogo.service;

import com.example.ms_catalogo.model.Categoria;
import com.example.ms_catalogo.model.Producto;
import com.example.ms_catalogo.repository.CategoriaRepository;
import com.example.ms_catalogo.repository.ProductoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository) {

        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    // ==========================================
    // LISTAR PRODUCTOS
    // ==========================================

    public List<Producto> listarProductos() {
        return productoRepository.findAll();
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

    public Producto crearProducto(Producto producto) {

        Categoria categoria = obtenerCategoriaValida(producto);

        producto.setIdProducto(null);
        producto.setCategoria(categoria);

        return productoRepository.save(producto);
    }

    // ==========================================
    // ACTUALIZAR PRODUCTO
    // ==========================================

    public Producto actualizarProducto(Integer id, Producto datos) {

        Producto producto = obtenerProducto(id);
        Categoria categoria = obtenerCategoriaValida(datos);

        producto.setNombre(datos.getNombre());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setStock(datos.getStock());
        producto.setDisponibilidad(datos.getDisponibilidad());
        producto.setCategoria(categoria);

        return productoRepository.save(producto);
    }

    // ==========================================
    // ELIMINAR PRODUCTO
    // ==========================================

    public void eliminarProducto(Integer id) {
        Producto producto = obtenerProducto(id);
        productoRepository.delete(producto);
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
    // VALIDAR CATEGORIA
    // ==========================================

    private Categoria obtenerCategoriaValida(Producto producto) {

        if (producto.getCategoria() == null
                || producto.getCategoria().getIdCategoria() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe indicar una categoria"
            );
        }

        Integer idCategoria = producto.getCategoria().getIdCategoria();

        return categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Categoria no encontrada"
                ));
    }
}
