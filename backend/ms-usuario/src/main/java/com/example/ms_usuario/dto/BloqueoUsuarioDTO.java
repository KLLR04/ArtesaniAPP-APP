package com.example.ms_usuario.dto;

// true = bloquear la cuenta, false = volver a habilitarla
public record BloqueoUsuarioDTO(
        Boolean bloqueado
) {
}
