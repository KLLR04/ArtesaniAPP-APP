
package com.example.ms_usuario.model;

import jakarta.persistence.*;

@Entity
@Table(name = "USUARIO")
public class Usuario {

    @Id
    @Column(name = "num_rut")
    private Integer numRut;

    @Column(name = "dv_rut", length = 1, nullable = false)
    private String dvRut;

    // La app admite nombres de 2 a 80 caracteres
    @Column(name = "nombre", length = 80, nullable = false)
    private String nombre;

    @Column(name = "apellido", length = 30, nullable = false)
    private String apellido;

    @Column(name = "email", length = 100, nullable = false)
    private String email;

    @Column(name = "password", length = 100, nullable = false)
    private String password;

    @ManyToOne
    @JoinColumn(name = "TIPO_USUARIO_id_tipo_usuario", nullable = false)
    private TipoUsuario tipoUsuario;

    @ManyToOne
    // La app registra sin direccion, por eso es opcional
    @JoinColumn(name = "DIRECCION_id_direccion")
    private Direccion direccion;

    // El administrador puede bloquear y habilitar clientes desde la app
    @Column(name = "bloqueado", nullable = false)
    private boolean bloqueado;

    public boolean isBloqueado() {
        return bloqueado;
    }

    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    public boolean esAdministrador() {
        return tipoUsuario != null
                && "ADMINISTRADOR".equalsIgnoreCase(tipoUsuario.getDescripcion());
    }

    public Usuario() {
    }

    public Integer getNumRut() {
        return numRut;
    }

    public void setNumRut(Integer numRut) {
        this.numRut = numRut;
    }

    public String getDvRut() {
        return dvRut;
    }

    public void setDvRut(String dvRut) {
        this.dvRut = dvRut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public TipoUsuario getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(TipoUsuario tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public void setDireccion(Direccion direccion) {
        this.direccion = direccion;
    }
}
