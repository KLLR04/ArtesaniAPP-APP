package com.example.ms_pedidos.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "DETALLE_PEDIDO")
@IdClass(DetallePedidoId.class)
public class DetallePedido {

    @Id
    @Column(name = "PRODUCTO_id_producto", nullable = false)
    private Integer productoId;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PEDIDO_id_pedido", nullable = false)
    private Pedido pedido;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    // Copia del nombre e imagen al momento de comprar: el historial
    // se conserva aunque el articulo se edite o elimine del catalogo
    @Column(name = "nombre_producto", length = 100)
    private String nombreProducto;

    @Column(name = "imagen_url", length = 255)
    private String imagenUrl;

    @Column(
            name = "precio_unitario",
            precision = 10,
            scale = 0,
            nullable = false
    )
    private BigDecimal precioUnitario;

    @Column(
            name = "subtotal",
            precision = 10,
            scale = 0,
            nullable = false
    )
    private BigDecimal subtotal;

    public DetallePedido() {
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public Integer getProductoId() {
        return productoId;
    }

    public void setProductoId(Integer productoId) {
        this.productoId = productoId;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
