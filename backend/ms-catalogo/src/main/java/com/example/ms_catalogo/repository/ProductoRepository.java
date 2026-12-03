package com.example.ms_catalogo.repository;

import com.example.ms_catalogo.model.Producto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    // ==========================================
    // LISTAR PRODUCTOS POR CATEGORIA
    // ==========================================

    List<Producto> findByCategoria_IdCategoria(Integer idCategoria);

    boolean existsByCategoria_IdCategoria(Integer idCategoria);

    // ==========================================
    // BUSCAR POR NOMBRE, DESCRIPCION O CATEGORIA
    // ==========================================

    @Query("""
            SELECT p FROM Producto p
            WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
               OR LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :texto, '%'))
               OR LOWER(p.categoria.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
            """)
    List<Producto> buscar(@Param("texto") String texto);

    // ==========================================
    // DESCONTAR STOCK DE FORMA ATOMICA
    // ==========================================

    @Modifying
    @Query("""
            UPDATE Producto p
            SET p.stock = p.stock - :cantidad
            WHERE p.idProducto = :productoId
              AND p.stock >= :cantidad
              AND p.disponibilidad = 'S'
            """)
    int descontarStock(
            @Param("productoId") Integer productoId,
            @Param("cantidad") Integer cantidad
    );

    @Modifying
    @Query("UPDATE Producto p SET p.stock = p.stock + :cantidad WHERE p.idProducto = :productoId")
    int reponerStock(@Param("productoId") Integer productoId, @Param("cantidad") Integer cantidad);
}
