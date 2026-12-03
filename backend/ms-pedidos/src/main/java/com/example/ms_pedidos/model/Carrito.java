package com.example.ms_pedidos.model;

import jakarta.persistence.*;

@Entity
@Table(name = "CARRITO")
public class Carrito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_carrito")
    private Integer idCarrito;

    @Column(name = "USUARIO_num_rut", nullable = false)
    private Integer usuarioNumRut;

    public Carrito() {
    }

    public Integer getIdCarrito() {
        return idCarrito;
    }

    public void setIdCarrito(Integer idCarrito) {
        this.idCarrito = idCarrito;
    }

    public Integer getUsuarioNumRut() {
        return usuarioNumRut;
    }

    public void setUsuarioNumRut(Integer usuarioNumRut) {
        this.usuarioNumRut = usuarioNumRut;
    }
}
