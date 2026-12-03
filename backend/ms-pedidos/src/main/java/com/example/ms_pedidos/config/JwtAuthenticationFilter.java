package com.example.ms_pedidos.config;

import com.example.ms_pedidos.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        if (authorization != null
                && authorization.startsWith("Bearer ")) {

            String token = authorization.substring(7);

            if (jwtService.validarToken(token)) {

                String email = jwtService.obtenerEmail(token);
                String rol = jwtService.obtenerRol(token);
                Integer numRut = jwtService.obtenerNumRut(token);

                if (email != null
                        && !email.isBlank()
                        && rol != null
                        && !rol.isBlank()
                        && numRut != null
                        && numRut > 0) {

                    String autoridad = "ROLE_" + rol.toUpperCase();

                    UsuarioAutenticado usuarioAutenticado =
                            new UsuarioAutenticado(
                                    email,
                                    numRut
                            );

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    usuarioAutenticado,
                                    null,
                                    List.of(
                                            new SimpleGrantedAuthority(autoridad)
                                    )
                            );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
