package com.example.ms_usuario.dto;

// Registro de clientes. La app pide nombre, correo y contraseña;
// el RUT es obligatorio porque es la clave del usuario en el MER.
// apellido e idDireccion son opcionales.
public record UsuarioRegistroDTO(
        Integer numRut,
        String dvRut,
        String nombre,
        String apellido,
        String email,
        String password,
        Integer idDireccion
) {
}
