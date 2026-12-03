package com.example.ms_catalogo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtFilter,
            InternalApiKeyFilter internalApiKeyFilter
    ) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())

            .exceptionHandling(ex -> ex

                    .authenticationEntryPoint(
                            (request, response, authException) ->
                                    response.sendError(
                                            HttpStatus.UNAUTHORIZED.value(),
                                            "No autenticado"
                                    )
                    )

                    .accessDeniedHandler(
                            (request, response, accessDeniedException) ->
                                    response.sendError(
                                            HttpStatus.FORBIDDEN.value(),
                                            "Acceso denegado"
                                    )
                    )
            )

            .authorizeHttpRequests(auth -> auth

                    // ==========================================
                    // RUTA DE ERROR
                    // ==========================================

                    .requestMatchers("/error").permitAll()

                    // ==========================================
                    // DOCUMENTACION SWAGGER
                    // ==========================================
                    .requestMatchers(
                            "/swagger-ui.html",
                            "/swagger-ui/**",
                            "/v3/api-docs",
                            "/v3/api-docs/**"
                    ).permitAll()

                    // ==========================================
                    // FAVORITOS DEL USUARIO AUTENTICADO
                    // ==========================================
                    .requestMatchers(
                            "/api/favoritos",
                            "/api/favoritos/**"
                    ).authenticated()

                    // ==========================================
                    // OPERACION EXCLUSIVA ENTRE MICROSERVICIOS
                    // ==========================================

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/productos/*/descontar-stock",
                            "/api/productos/stock/*/descontar",
                            "/api/productos/stock/*/anular"
                    ).hasRole("SERVICIO_INTERNO")

                    // ==========================================
                    // CONSULTAS PUBLICAS
                    // ==========================================

                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/categorias",
                            "/api/categorias/**",
                            "/api/productos",
                            "/api/productos/**"
                    ).permitAll()

                    // ==========================================
                    // OPERACIONES ADMINISTRATIVAS
                    // ==========================================

                    .requestMatchers(
                            "/api/categorias",
                            "/api/categorias/**",
                            "/api/productos",
                            "/api/productos/**"
                    ).hasRole("ADMINISTRADOR")

                    // ==========================================
                    // OTRAS PETICIONES
                    // ==========================================

                    .anyRequest().authenticated()
            )

            // ==========================================
            // FILTROS DE AUTENTICACION
            // ==========================================

            .addFilterBefore(
                    jwtFilter,
                    UsernamePasswordAuthenticationFilter.class
            )

            .addFilterBefore(
                    internalApiKeyFilter,
                    JwtAuthenticationFilter.class
            );

        return http.build();
    }
}
