package com.example.ms_pedidos.model;

import java.io.Serializable;
import java.util.Objects;

public class DetallePedidoId implements Serializable {

    private Integer productoId;
    private Integer pedido;

    public DetallePedidoId() {
    }

    public DetallePedidoId(Integer productoId, Integer pedido) {
        this.productoId = productoId;
        this.pedido = pedido;
    }

    public Integer getProductoId() {
        return productoId;
    }

    public void setProductoId(Integer productoId) {
        this.productoId = productoId;
    }

    public Integer getPedido() {
        return pedido;
    }

    public void setPedido(Integer pedido) {
        this.pedido = pedido;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof DetallePedidoId)) {
            return false;
        }

        DetallePedidoId otro = (DetallePedidoId) obj;

        return Objects.equals(productoId, otro.productoId)
                && Objects.equals(pedido, otro.pedido);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productoId, pedido);
    }
}
