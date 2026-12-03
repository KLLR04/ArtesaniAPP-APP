package com.example.ms_pedidos.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "PEDIDO")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    private Integer idPedido;

    @Column(name = "fecha_pedido", nullable = false)
    private LocalDate fechaPedido;

    @Column(name = "estado", length = 1, nullable = false)
    private String estado;

    @Column(
            name = "total_a_pagar",
            precision = 10,
            scale = 0,
            nullable = false
    )
    private BigDecimal totalAPagar;

    @Column(name = "USUARIO_num_rut", nullable = false)
    private Integer usuarioNumRut;

    public Pedido() {
    }

    public Integer getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(Integer idPedido) {
        this.idPedido = idPedido;
    }

    public LocalDate getFechaPedido() {
        return fechaPedido;
    }

    public void setFechaPedido(LocalDate fechaPedido) {
        this.fechaPedido = fechaPedido;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getTotalAPagar() {
        return totalAPagar;
    }

    public void setTotalAPagar(BigDecimal totalAPagar) {
        this.totalAPagar = totalAPagar;
    }

    public Integer getUsuarioNumRut() {
        return usuarioNumRut;
    }

    public void setUsuarioNumRut(Integer usuarioNumRut) {
        this.usuarioNumRut = usuarioNumRut;
    }
}
