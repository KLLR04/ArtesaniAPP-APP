package com.example.ms_catalogo;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Flujo de la app: el admin crea un articulo con categoria libre y el cliente lo marca como favorito
@SpringBootTest
@AutoConfigureMockMvc
class CatalogoAppTest {

    private static final String SECRETO = "0123456789012345678901234567890123456789012345678901234567890123";

    @Autowired MockMvc mvc;

    private String token(String email, String rol, int rut) {
        return "Bearer " + Jwts.builder()
                .subject(email).claim("rol", rol).claim("numRut", rut)
                .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

    @Test
    void articuloConCategoriaLibreYFavoritos() throws Exception {
        String admin = token("admin@artesaniapp.cl", "Administrador", 11111111);
        String cliente = token("ale@artesaniapp.cl", "Cliente", 22222222);

        // Como la app: sin stock ni disponibilidad y con la categoria escrita como texto
        String cuerpo = "{\"nombre\":\"Cuenco de greda\",\"precio\":15000,\"categoria\":{\"nombre\":\"Greda Fina\"}}";
        mvc.perform(post("/api/productos").header("Authorization", cliente)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isForbidden());
        String creado = mvc.perform(post("/api/productos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoria.nombre").value("Greda Fina"))
                .andExpect(jsonPath("$.disponibilidad").value("S"))
                .andExpect(jsonPath("$.stock").value(100))
                .andExpect(jsonPath("$.descripcion").value(""))
                .andReturn().getResponse().getContentAsString();
        int id = Integer.parseInt(creado.replaceAll(".*\"idProducto\":(\\d+).*", "$1"));

        // Busqueda publica
        mvc.perform(get("/api/productos").param("buscar", "greda fina"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Favoritos
        mvc.perform(get("/api/favoritos")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/favoritos/" + id).header("Authorization", cliente))
                .andExpect(status().isOk());
        mvc.perform(post("/api/favoritos/" + id).header("Authorization", cliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/favoritos").header("Authorization", admin))
                .andExpect(jsonPath("$", hasSize(0)));

        // Al borrar el articulo desaparece de los favoritos
        mvc.perform(delete("/api/productos/" + id).header("Authorization", admin))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/favoritos").header("Authorization", cliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Swagger publico
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }
}
