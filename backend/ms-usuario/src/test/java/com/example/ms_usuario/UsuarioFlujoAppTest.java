package com.example.ms_usuario;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Reproduce el flujo de la app: cuentas iniciales, registro, bloqueo y "Mi cuenta"
@SpringBootTest
@AutoConfigureMockMvc
class UsuarioFlujoAppTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private JsonNode login(String email, String clave) throws Exception {
        String cuerpo = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + clave + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(cuerpo);
    }

    @Test
    void cuentasInicialesRegistroYBloqueo() throws Exception {
        JsonNode admin = login("admin@artesaniapp.cl", "Admin2026!");
        assertTrue(admin.get("administrador").asBoolean());
        JsonNode ale = login("ALE@artesaniapp.cl ", "123456");
        assertFalse(ale.get("administrador").asBoolean());
        String tokenAdmin = "Bearer " + admin.get("token").asText();
        String tokenAle = "Bearer " + ale.get("token").asText();

        // Registro con los datos minimos (sin apellido ni direccion); RUT con DV invalido se rechaza
        mvc.perform(post("/api/usuarios/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numRut\":12345678,\"dvRut\":\"1\",\"nombre\":\"Leo\",\"email\":\"leo@test.cl\",\"password\":\"123456\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/usuarios/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numRut\":12345678,\"dvRut\":\"5\",\"nombre\":\"Leo\",\"email\":\"leo@test.cl\",\"password\":\"123456\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("Cliente"))
                .andExpect(jsonPath("$.bloqueado").value(false));

        // Mi cuenta
        mvc.perform(get("/api/usuarios/me").header("Authorization", tokenAle))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ale@artesaniapp.cl"));

        // Un cliente no puede administrar usuarios
        mvc.perform(get("/api/usuarios").header("Authorization", tokenAle))
                .andExpect(status().isForbidden());

        // El administrador busca y bloquea
        mvc.perform(get("/api/usuarios").param("buscar", "ale").header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("ale@artesaniapp.cl"));
        mvc.perform(patch("/api/usuarios/22222222/bloqueo").header("Authorization", tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"bloqueado\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bloqueado").value(true));
        mvc.perform(patch("/api/usuarios/11111111/bloqueo").header("Authorization", tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"bloqueado\":true}"))
                .andExpect(status().isBadRequest());

        // La sesion activa pierde acceso y el login se rechaza
        mvc.perform(get("/api/usuarios/me").header("Authorization", tokenAle))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ale@artesaniapp.cl\",\"password\":\"123456\"}"))
                .andExpect(status().isForbidden());

        // Se vuelve a habilitar
        mvc.perform(patch("/api/usuarios/22222222/bloqueo").header("Authorization", tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"bloqueado\":false}"))
                .andExpect(status().isOk());
        login("ale@artesaniapp.cl", "123456");

        // Swagger publico
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }
}
