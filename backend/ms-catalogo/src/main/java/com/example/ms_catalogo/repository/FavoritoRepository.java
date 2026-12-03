package com.example.ms_catalogo.repository;

import com.example.ms_catalogo.model.Favorito;
import com.example.ms_catalogo.model.FavoritoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FavoritoRepository extends JpaRepository<Favorito, FavoritoId> {

    List<Favorito> findByUsuarioNumRut(Integer usuarioNumRut);

    // Al borrar un producto se retira tambien de los favoritos
    @Modifying
    @Query("DELETE FROM Favorito f WHERE f.producto.idProducto = :idProducto")
    int eliminarPorProducto(@Param("idProducto") Integer idProducto);
}
