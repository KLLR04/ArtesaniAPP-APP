package com.example.ms_catalogo.model;

import java.io.Serializable;
import java.util.Objects;

// Clave compuesta de FAVORITO: (USUARIO_num_rut, PRODUCTO_id_producto)
public class FavoritoId implements Serializable {

    private Integer usuarioNumRut;
    private Integer producto;

    public FavoritoId() {
    }

    public FavoritoId(Integer usuarioNumRut, Integer producto) {
        this.usuarioNumRut = usuarioNumRut;
        this.producto = producto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FavoritoId otro)) return false;
        return Objects.equals(usuarioNumRut, otro.usuarioNumRut)
                && Objects.equals(producto, otro.producto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuarioNumRut, producto);
    }
}
