package com.example.ms_catalogo.model;

import jakarta.persistence.*;

// ==========================================
// FAVORITO (MER): productos marcados por un usuario.
// El usuario vive en ms-usuario, por eso aqui solo se guarda su RUT.
// ==========================================
@Entity
@Table(name = "FAVORITO")
@IdClass(FavoritoId.class)
public class Favorito {

    @Id
    @Column(name = "USUARIO_num_rut", nullable = false)
    private Integer usuarioNumRut;

    @Id
    @ManyToOne
    @JoinColumn(name = "PRODUCTO_id_producto", nullable = false)
    private Producto producto;

    public Favorito() {
    }

    public Favorito(Integer usuarioNumRut, Producto producto) {
        this.usuarioNumRut = usuarioNumRut;
        this.producto = producto;
    }

    public Integer getUsuarioNumRut() {
        return usuarioNumRut;
    }

    public void setUsuarioNumRut(Integer usuarioNumRut) {
        this.usuarioNumRut = usuarioNumRut;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }
}
