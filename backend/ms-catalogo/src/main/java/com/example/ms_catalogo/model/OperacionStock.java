package com.example.ms_catalogo.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;

import java.util.HashMap;
import java.util.Map;

// El recibo permite reconocer reintentos y devolver únicamente el stock descontado.
@Entity
@Table(name = "OPERACION_STOCK")
public class OperacionStock {

    @Id
    @Column(name = "operacion_id", length = 36, nullable = false)
    private String operacionId;

    @Column(name = "estado", length = 1, nullable = false)
    private String estado;

    @ElementCollection
    @CollectionTable(name = "OPERACION_STOCK_DETALLE", joinColumns = @JoinColumn(name = "operacion_id"))
    @MapKeyColumn(name = "producto_id")
    @Column(name = "cantidad", nullable = false)
    private Map<Integer, Integer> cantidades = new HashMap<>();

    public String getOperacionId() { return operacionId; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Map<Integer, Integer> getCantidades() { return cantidades; }
}
