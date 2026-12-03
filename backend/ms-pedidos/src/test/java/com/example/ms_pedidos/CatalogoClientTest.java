package com.example.ms_pedidos;

import com.example.ms_pedidos.dto.LineaStock;
import com.example.ms_pedidos.service.CatalogoClient;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class CatalogoClientTest {
    @Test void reintentoConservaIdentificadorYLoteYEnviaClaveInterna() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://catalogo");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        String url = "http://catalogo/api/productos/stock/abc/descontar";
        server.expect(requestTo(url)).andExpect(method(HttpMethod.POST)).andExpect(header("X-Internal-Api-Key", "clave-de-prueba"))
                .andExpect(content().json("[{\"productoId\":1,\"cantidad\":2}]"))
                .andRespond(withException(new IOException("Respuesta perdida")));
        server.expect(requestTo(url)).andExpect(content().json("[{\"productoId\":1,\"cantidad\":2}]"))
                .andRespond(withNoContent());
        new CatalogoClient(builder.build(), "clave-de-prueba").descontarStock("abc", List.of(new LineaStock(1, 2)));
        server.verify();
    }
    @Test void compensacionUsaLaMismaOperacionYNoIncluyeUnLoteNuevo() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://catalogo");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("http://catalogo/api/productos/stock/abc/anular")).andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Internal-Api-Key", "clave-de-prueba")).andExpect(content().string(""))
                .andRespond(withNoContent());
        new CatalogoClient(builder.build(), "clave-de-prueba").anularStock("abc");
        server.verify();
    }
    @Test void credencialVaciaImpideLlamarAlCatalogo() {
        CatalogoClient client = new CatalogoClient(RestClient.builder().build(), "");
        assertThrows(ResponseStatusException.class, () -> client.anularStock("abc"));
    }
}
