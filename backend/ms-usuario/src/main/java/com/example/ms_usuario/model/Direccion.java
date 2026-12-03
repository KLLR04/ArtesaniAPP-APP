
package com.example.ms_usuario.model;

import jakarta.persistence.*;

@Entity
@Table(name = "DIRECCION")
public class Direccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_direccion")
    private Integer idDireccion;

    @Column(name = "nombre_direccion", length = 100, nullable = false)
    private String nombreDireccion;

    @Column(name = "enumeracion", length = 10, nullable = false)
    private String enumeracion;

    @ManyToOne
    @JoinColumn(name = "COMUNA_id_comuna", nullable = false)
    private Comuna comuna;

    public Direccion() {
    }

    public Integer getIdDireccion() {
        return idDireccion;
    }

    public void setIdDireccion(Integer idDireccion) {
        this.idDireccion = idDireccion;
    }

    public String getNombreDireccion() {
        return nombreDireccion;
    }

    public void setNombreDireccion(String nombreDireccion) {
        this.nombreDireccion = nombreDireccion;
    }

    public String getEnumeracion() {
        return enumeracion;
    }

    public void setEnumeracion(String enumeracion) {
        this.enumeracion = enumeracion;
    }

    public Comuna getComuna() {
        return comuna;
    }

    public void setComuna(Comuna comuna) {
        this.comuna = comuna;
    }
}
