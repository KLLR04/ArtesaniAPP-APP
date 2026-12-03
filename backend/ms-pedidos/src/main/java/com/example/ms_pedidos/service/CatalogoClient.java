
package com.example.ms_pedidos.service;

import com.example.ms_pedidos.dto.ProductoCatalogoResponse;
import com.example.ms_pedidos.dto.LineaStock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CatalogoClient {

    private final RestClient catalogoRestClient;
    private final String internalApiKey;

    public CatalogoClient(RestClient catalogoRestClient,
            @Value("${app.internal.api-key:}") String internalApiKey) {
        this.catalogoRestClient = catalogoRestClient;
        this.internalApiKey = internalApiKey;
    }

    public ProductoCatalogoResponse obtenerProducto(
            Integer productoId) {

        if (productoId == null || productoId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El ID del producto no es valido"
            );
        }

        try {
            ProductoCatalogoResponse producto =
                    catalogoRestClient.get()
                            .uri("/api/productos/{id}", productoId)
                            .retrieve()
                            .onStatus(
                                    status -> status.value() == 404,
                                    (request, response) -> {
                                        throw new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Producto no encontrado"
                                        );
                                    }
                            )
                            .body(ProductoCatalogoResponse.class);

            if (producto == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "El catalogo devolvio una respuesta vacia"
                );
            }

            return producto;

        } catch (ResponseStatusException e) {
            throw e;

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "No fue posible consultar MS_CATALOGO",
                    e
            );
        }
    }

    public void descontarStock(String operacionId, List<LineaStock> productos) {
        enviarStock(operacionId, productos, false);
    }

    public void anularStock(String operacionId) {
        enviarStock(operacionId, null, true);
    }

    private void enviarStock(String operacionId, List<LineaStock> productos, boolean anular) {
        if (internalApiKey.isBlank()) throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY, "No se ha configurado la credencial interna del catalogo");
        // Repetir la misma operación es seguro: catálogo recuerda si ya la aplicó o anuló.
        for (int intento = 0; intento < 2; intento++) {
            try {
                var peticion = catalogoRestClient.post()
                        .uri("/api/productos/stock/{id}/{accion}", operacionId, anular ? "anular" : "descontar")
                        .header("X-Internal-Api-Key", internalApiKey);
                if (!anular) peticion.contentType(MediaType.APPLICATION_JSON).body(productos);
                peticion.retrieve().toBodilessEntity();
                return;
            } catch (ResourceAccessException error) {
                if (intento == 0) continue;
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No fue posible confirmar el stock con catalogo", error);
            } catch (RestClientResponseException error) {
                HttpStatus estado = error.getStatusCode().value() == 409 ? HttpStatus.CONFLICT : HttpStatus.BAD_GATEWAY;
                throw new ResponseStatusException(estado,
                        estado == HttpStatus.CONFLICT ? "El stock cambio. Revisa el carrito y vuelve a intentarlo" : "El catalogo no pudo procesar el stock", error);
            }
        }
    }
}
