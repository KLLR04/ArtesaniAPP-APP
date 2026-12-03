package com.example.ms_pedidos.config;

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
            JwtAuthenticationFilter jwtFilter) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                    .sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .exceptionHandling(ex -> ex
                    .authenticationEntryPoint(
                            (request, response, exception) ->
                                    response.sendError(
                                            HttpStatus.UNAUTHORIZED.value(),
                                            "No autenticado"
                                    )
                    )
                    .accessDeniedHandler(
                            (request, response, exception) ->
                                    response.sendError(
                                            HttpStatus.FORBIDDEN.value(),
                                            "Acceso denegado"
                                    )
                    )
            )
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/error").permitAll()

                    // Documentacion Swagger
                    .requestMatchers(
                            "/swagger-ui.html",
                            "/swagger-ui/**",
                            "/v3/api-docs",
                            "/v3/api-docs/**"
                    ).permitAll()

                    // Administracion de pedidos
                    .requestMatchers("/api/pedidos/admin", "/api/pedidos/admin/**")
                            .hasRole("ADMINISTRADOR")
                    .requestMatchers(HttpMethod.PATCH, "/api/pedidos/*/estado")
                            .hasRole("ADMINISTRADOR")

                    // Igual que la app: solo los clientes compran
                    .requestMatchers("/api/carritos", "/api/carritos/**")
                            .hasRole("CLIENTE")
                    .requestMatchers(HttpMethod.POST, "/api/pedidos")
                            .hasRole("CLIENTE")

                    // Historial propio
                    .requestMatchers(
                            "/api/pedidos",
                            "/api/pedidos/**"
                    ).authenticated()

                    .anyRequest().denyAll()
            )
            .addFilterBefore(
                    jwtFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
