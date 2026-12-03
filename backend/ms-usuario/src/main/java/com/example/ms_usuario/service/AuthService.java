
package com.example.ms_usuario.service;

import com.example.ms_usuario.dto.LoginRequestDTO;
import com.example.ms_usuario.dto.LoginResponseDTO;
import com.example.ms_usuario.model.Usuario;
import com.example.ms_usuario.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponseDTO login(LoginRequestDTO datos) {

        if (datos == null
                || datos.email() == null
                || datos.email().isBlank()
                || datos.password() == null
                || datos.password().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe ingresar correo y contraseña"
            );
        }

        Usuario usuario = usuarioRepository
                .findByEmail(UsuarioService.normalizarEmail(datos.email()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Credenciales incorrectas"
                ));

        if (!passwordEncoder.matches(
                datos.password(),
                usuario.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales incorrectas"
            );
        }

        // Igual que la app: una cuenta bloqueada no puede iniciar sesion
        if (usuario.isBloqueado()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Tu cuenta está bloqueada. Contacta con la tienda."
            );
        }

        String rol = usuario.getTipoUsuario().getDescripcion();

        String token = jwtService.generarToken(
        usuario.getEmail(),
        rol,
        usuario.getNumRut()
        );

        return new LoginResponseDTO(
                token,
                "Bearer",
                usuario.getNumRut(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                rol,
                usuario.esAdministrador()
        );
    }
}
