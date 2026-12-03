package com.example.ms_catalogo;

import com.example.ms_catalogo.dto.DescuentoStockRequest;
import com.example.ms_catalogo.model.Categoria;
import com.example.ms_catalogo.model.Producto;
import com.example.ms_catalogo.repository.CategoriaRepository;
import com.example.ms_catalogo.repository.OperacionStockRepository;
import com.example.ms_catalogo.repository.ProductoRepository;
import com.example.ms_catalogo.service.StockCompraService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:compras_catalogo;MODE=MySQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false",
        "jwt.secret=0123456789012345678901234567890123456789012345678901234567890123",
        "app.internal.api-key=clave-interna-prueba"
})
@AutoConfigureMockMvc
class StockCompraIntegrationTest {

    @Autowired StockCompraService stock;
    @Autowired ProductoRepository productos;
    @Autowired CategoriaRepository categorias;
    @Autowired OperacionStockRepository operaciones;
    @Autowired MockMvc mvc;
    private Producto primero;
    private Producto segundo;

    @BeforeEach
    void preparar() {
        operaciones.deleteAll();
        productos.deleteAll();
        categorias.deleteAll();
        Categoria categoria = new Categoria();
        categoria.setNombre("Artesanía");
        categoria.setDescripcion("Categoría de prueba");
        categoria = categorias.saveAndFlush(categoria);
        primero = producto("Primero", 10, categoria);
        segundo = producto("Segundo", 5, categoria);
    }

    private Producto producto(String nombre, int unidades, Categoria categoria) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion("Producto de prueba");
        producto.setPrecio(new BigDecimal("8000"));
        producto.setStock(unidades);
        producto.setDisponibilidad("S");
        producto.setCategoria(categoria);
        return productos.saveAndFlush(producto);
    }
    private String id() { return UUID.randomUUID().toString(); }
    private DescuentoStockRequest linea(Producto producto, int unidades) {
        return new DescuentoStockRequest(producto.getIdProducto(), unidades);
    }
    private int existencias(Producto producto) { return productos.findById(producto.getIdProducto()).orElseThrow().getStock(); }
    private void conflicto(Runnable accion) {
        ResponseStatusException error = assertThrows(ResponseStatusException.class, accion::run);
        assertEquals(409, error.getStatusCode().value());
    }

    @Test void descuentaTodoElLoteUnaSolaVez() {
        String id = id();
        stock.descontar(id, List.of(linea(primero, 2), linea(segundo, 3)));
        stock.descontar(id, List.of(linea(segundo, 3), linea(primero, 2)));
        assertEquals(8, existencias(primero));
        assertEquals(2, existencias(segundo));
        assertEquals(1, operaciones.count());
    }

    @Test void rechazaReutilizarLaOperacionConCantidadesDiferentes() {
        String id = id();
        stock.descontar(id, List.of(linea(primero, 2)));
        conflicto(() -> stock.descontar(id, List.of(linea(primero, 4))));
        assertEquals(8, existencias(primero));
    }

    @Test void revierteElLoteEnteroSiFallaUnProducto() {
        String id = id();
        conflicto(() -> stock.descontar(id, List.of(linea(primero, 2), linea(segundo, 6))));
        assertEquals(10, existencias(primero));
        assertEquals(5, existencias(segundo));
        assertFalse(operaciones.existsById(id));
    }

    @Test void anulacionDevuelveSoloUnaVezLoDescontado() {
        String id = id();
        stock.descontar(id, List.of(linea(primero, 2), linea(segundo, 3)));
        stock.anular(id);
        stock.anular(id);
        assertEquals(10, existencias(primero));
        assertEquals(5, existencias(segundo));
        conflicto(() -> stock.descontar(id, List.of(linea(primero, 2), linea(segundo, 3))));
    }

    @Test void anularAntesImpideQueUnaPeticionTardiaDescuenteStock() {
        String id = id();
        stock.anular(id);
        conflicto(() -> stock.descontar(id, List.of(linea(primero, 2))));
        stock.anular(id);
        assertEquals(10, existencias(primero));
    }

    @Test void devolverNoRecreaUnProductoEliminadoDelCatalogo() {
        String id = id();
        stock.descontar(id, List.of(linea(primero, 2)));
        productos.deleteById(primero.getIdProducto());
        stock.anular(id);
        assertFalse(productos.existsById(primero.getIdProducto()));
        assertEquals("C", operaciones.findById(id).orElseThrow().getEstado());
    }

    @Test void validaCantidadesYAcumulaLineasDelMismoProducto() {
        ResponseStatusException invalida = assertThrows(ResponseStatusException.class,
                () -> stock.descontar(id(), List.of(linea(primero, 0))));
        assertEquals(400, invalida.getStatusCode().value());
        stock.descontar(id(), List.of(linea(primero, 2), linea(primero, 3)));
        assertEquals(5, existencias(primero));
    }

    @Test void solicitudesConcurrentesDeLaMismaOperacionNoDuplicanElDescuento() throws Exception {
        String id = id();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch inicio = new CountDownLatch(1);
        try {
            Future<?> uno = pool.submit(() -> { esperar(inicio); stock.descontar(id, List.of(linea(primero, 2))); });
            Future<?> dos = pool.submit(() -> { esperar(inicio); stock.descontar(id, List.of(linea(primero, 2))); });
            inicio.countDown();
            uno.get(15, TimeUnit.SECONDS);
            dos.get(15, TimeUnit.SECONDS);
            assertEquals(8, existencias(primero));
            assertEquals(1, operaciones.count());
        } finally { pool.shutdownNow(); }
    }

    @Test void unaAnulacionConcurrenteDejaElStockInicial() throws Exception {
        String id = id();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch inicio = new CountDownLatch(1);
        try {
            Future<?> uno = pool.submit(() -> {
                esperar(inicio);
                try { stock.descontar(id, List.of(linea(primero, 2))); }
                catch (ResponseStatusException error) { assertEquals(409, error.getStatusCode().value()); }
            });
            Future<?> dos = pool.submit(() -> { esperar(inicio); stock.anular(id); });
            inicio.countDown();
            uno.get(15, TimeUnit.SECONDS);
            dos.get(15, TimeUnit.SECONDS);
            assertEquals(10, existencias(primero));
            assertEquals("C", operaciones.findById(id).orElseThrow().getEstado());
        } finally { pool.shutdownNow(); }
    }

    @Test void dosComprasConcurrentesNoPuedenAgotarMasStockDelDisponible() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch inicio = new CountDownLatch(1);
        try {
            Runnable compra = () -> {
                esperar(inicio);
                try { stock.descontar(id(), List.of(linea(primero, 8))); }
                catch (ResponseStatusException error) { assertEquals(409, error.getStatusCode().value()); }
            };
            Future<?> uno = pool.submit(compra);
            Future<?> dos = pool.submit(compra);
            inicio.countDown();
            uno.get(15, TimeUnit.SECONDS);
            dos.get(15, TimeUnit.SECONDS);
            assertEquals(2, existencias(primero));
            assertEquals(1, operaciones.count());
        } finally { pool.shutdownNow(); }
    }

    private void esperar(CountDownLatch inicio) {
        try { inicio.await(); } catch (InterruptedException error) { Thread.currentThread().interrupt(); throw new IllegalStateException(error); }
    }

    @Test void endpointInternoExigeLaClaveYPermiteLaOperacionValida() throws Exception {
        String ruta = "/api/productos/stock/" + id() + "/descontar";
        String cuerpo = "[{\"productoId\":" + primero.getIdProducto() + ",\"cantidad\":2}]";
        mvc.perform(post(ruta).servletPath(ruta).contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isUnauthorized());
        mvc.perform(post(ruta).servletPath(ruta).header("X-Internal-Api-Key", "incorrecta")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isUnauthorized());
        mvc.perform(post(ruta).servletPath(ruta).with(user("admin").roles("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isUnauthorized());
        mvc.perform(post(ruta).servletPath(ruta).header("X-Internal-Api-Key", "clave-interna-prueba")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isNoContent());
        assertEquals(8, existencias(primero));
        String anular = ruta.replace("/descontar", "/anular");
        mvc.perform(post(anular).servletPath(anular)).andExpect(status().isUnauthorized());
        mvc.perform(post(anular).servletPath(anular).header("X-Internal-Api-Key", "incorrecta")).andExpect(status().isUnauthorized());
        mvc.perform(post(anular).servletPath(anular).header("X-Internal-Api-Key", "clave-interna-prueba")).andExpect(status().isNoContent());
        assertEquals(10, existencias(primero));
    }
}
