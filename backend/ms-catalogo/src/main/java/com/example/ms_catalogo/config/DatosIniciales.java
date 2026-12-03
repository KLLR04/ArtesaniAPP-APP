package com.example.ms_catalogo.config;

import com.example.ms_catalogo.model.Categoria;
import com.example.ms_catalogo.model.Producto;
import com.example.ms_catalogo.repository.CategoriaRepository;
import com.example.ms_catalogo.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

// ==========================================
// CATALOGO INICIAL: los mismos 4 articulos que trae la app.
// Solo se cargan si la base de datos esta vacia.
// imagenUrl guarda el nombre del recurso drawable de la app.
// ==========================================
@Component
@ConditionalOnProperty(name = "app.datos-iniciales", havingValue = "true", matchIfMissing = true)
public class DatosIniciales implements CommandLineRunner {

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;

    public DatosIniciales(CategoriaRepository categorias, ProductoRepository productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (productos.count() > 0) return;
        Categoria madera = categoria("Madera", "Artesanias talladas en madera");
        Categoria piedra = categoria("Piedra", "Artesanias en piedra y marmol");
        Categoria greda = categoria("Greda", "Artesanias de greda y ceramica");
        producto("Figura de madera", "Figura decorativa de madera.", 8000, madera, "figura_madera");
        producto("Aves de madera", "Figuras de aves de madera para decorar.", 8000, madera, "aves_madera");
        producto("Mortero de mármol", "Mortero de mármol para moler ingredientes.", 8000, piedra, "mortero_marmol");
        producto("Vasija de greda", "Vasija de greda pintada a mano, artesanía chilena tradicional.", 12000, greda, "vasija_greda");
    }

    private Categoria categoria(String nombre, String descripcion) {
        return categorias.findFirstByNombreIgnoreCase(nombre).orElseGet(() -> {
            Categoria categoria = new Categoria();
            categoria.setNombre(nombre);
            categoria.setDescripcion(descripcion);
            return categorias.save(categoria);
        });
    }

    private void producto(String nombre, String descripcion, int precio, Categoria categoria, String imagen) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(BigDecimal.valueOf(precio));
        producto.setStock(100);
        producto.setDisponibilidad("S");
        producto.setCategoria(categoria);
        producto.setImagenUrl(imagen);
        productos.save(producto);
    }
}
