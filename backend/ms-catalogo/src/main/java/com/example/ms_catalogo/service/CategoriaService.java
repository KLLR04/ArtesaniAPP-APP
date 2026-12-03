package com.example.ms_catalogo.service;

import com.example.ms_catalogo.model.Categoria;
import com.example.ms_catalogo.repository.CategoriaRepository;
import com.example.ms_catalogo.repository.ProductoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    private final ProductoRepository productoRepository;

    public CategoriaService(
            CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    public Categoria obtenerCategoria(Integer id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Categoria no encontrada"
                ));
    }

    public Categoria crearCategoria(Categoria categoria) {
        categoria.setIdCategoria(null);
        validar(categoria);
        if (categoriaRepository.findFirstByNombreIgnoreCase(categoria.getNombre()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una categoria con ese nombre"
            );
        }
        return categoriaRepository.save(categoria);
    }

    // Misma regla que la app: nombre de 1 a 60 caracteres; descripcion opcional
    private void validar(Categoria categoria) {
        String nombre = categoria.getNombre() == null ? "" : categoria.getNombre().trim();
        if (nombre.isEmpty() || nombre.length() > 60) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingresa una categoria de hasta 60 caracteres"
            );
        }
        categoria.setNombre(nombre);
        if (categoria.getDescripcion() == null || categoria.getDescripcion().isBlank()) {
            categoria.setDescripcion(nombre);
        }
    }

    public Categoria actualizarCategoria(Integer id, Categoria datos) {
        Categoria categoria = obtenerCategoria(id);
        validar(datos);

        categoria.setNombre(datos.getNombre());
        categoria.setDescripcion(datos.getDescripcion());

        return categoriaRepository.save(categoria);
    }

    public void eliminarCategoria(Integer id) {
        Categoria categoria = obtenerCategoria(id);
        if (productoRepository.existsByCategoria_IdCategoria(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar una categoria que tiene productos"
            );
        }
        categoriaRepository.delete(categoria);
    }
}
