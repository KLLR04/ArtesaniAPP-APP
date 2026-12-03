package com.example.ms_usuario.controller;

import com.example.ms_usuario.dto.BloqueoUsuarioDTO;
import com.example.ms_usuario.dto.UsuarioActualizarDTO;
import com.example.ms_usuario.dto.UsuarioRegistroDTO;
import com.example.ms_usuario.dto.UsuarioResponseDTO;
import com.example.ms_usuario.model.Usuario;
import com.example.ms_usuario.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Registro, mi cuenta y administracion de usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // ==========================================
    // REGISTRO (publico)
    // ==========================================
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un cliente",
            description = "Obligatorios: numRut, dvRut, nombre, email, password. Opcionales: apellido, idDireccion.")
    public UsuarioResponseDTO registrar(
            @RequestBody UsuarioRegistroDTO datos) {
        return convertirDTO(usuarioService.registrar(datos));
    }

    // ==========================================
    // MI CUENTA (usuario autenticado)
    // ==========================================
    @GetMapping("/me")
    @Operation(summary = "Ver mi cuenta",
            description = "Responde 403 si la cuenta fue bloqueada, para que la app cierre la sesion.")
    public UsuarioResponseDTO miCuenta(
            @AuthenticationPrincipal String email) {
        return convertirDTO(usuarioService.buscarPorEmail(email));
    }

    @PutMapping("/me")
    @Operation(summary = "Actualizar mi cuenta (nombre, apellido, correo, contraseña o direccion)")
    public UsuarioResponseDTO actualizarMiCuenta(
            @AuthenticationPrincipal String email,
            @RequestBody UsuarioActualizarDTO datos) {
        Usuario usuario = usuarioService.buscarPorEmail(email);
        return convertirDTO(usuarioService.actualizar(usuario.getNumRut(), datos));
    }

    // ==========================================
    // ADMINISTRACION (ADMINISTRADOR)
    // ==========================================
    @GetMapping
    @Operation(summary = "Listar o buscar usuarios (ADMINISTRADOR)")
    public List<UsuarioResponseDTO> listar(
            @Parameter(description = "Texto a buscar en nombre, apellido o correo (opcional)")
            @RequestParam(name = "buscar", required = false) String buscar) {
        return usuarioService.buscar(buscar)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    @GetMapping("/{rut}")
    @Operation(summary = "Buscar usuario por RUT (ADMINISTRADOR)")
    public UsuarioResponseDTO buscarPorRut(
            @PathVariable Integer rut) {
        return convertirDTO(usuarioService.buscarPorRut(rut));
    }

    @PutMapping("/{rut}")
    @Operation(summary = "Actualizar un usuario (ADMINISTRADOR)")
    public UsuarioResponseDTO actualizar(
            @PathVariable Integer rut,
            @RequestBody UsuarioActualizarDTO datos) {
        return convertirDTO(usuarioService.actualizar(rut, datos));
    }

    @PatchMapping("/{rut}/bloqueo")
    @Operation(summary = "Bloquear o habilitar un cliente (ADMINISTRADOR)",
            description = "Body: {\"bloqueado\": true} o {\"bloqueado\": false}. No se pueden bloquear administradores.")
    public UsuarioResponseDTO cambiarBloqueo(
            @PathVariable Integer rut,
            @RequestBody BloqueoUsuarioDTO datos) {
        return convertirDTO(usuarioService.cambiarBloqueo(rut, datos == null ? null : datos.bloqueado()));
    }

    @DeleteMapping("/{rut}")
    @Operation(summary = "Eliminar un usuario (ADMINISTRADOR)")
    public ResponseEntity<Void> eliminar(@PathVariable Integer rut) {
        usuarioService.eliminar(rut);
        return ResponseEntity.noContent().build();
    }

    private UsuarioResponseDTO convertirDTO(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getNumRut(),
                usuario.getDvRut(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                usuario.getTipoUsuario().getIdTipoUsuario(),
                usuario.getTipoUsuario().getDescripcion(),
                usuario.esAdministrador(),
                usuario.isBloqueado(),
                usuario.getDireccion() == null ? null : usuario.getDireccion().getIdDireccion()
        );
    }
}
