package com.example.ms_pedidos;

import com.example.ms_pedidos.dto.*;
import com.example.ms_pedidos.model.*;
import com.example.ms_pedidos.repository.*;
import com.example.ms_pedidos.service.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:compras;MODE=MySQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000",
    "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false",
    "eureka.client.enabled=false", "spring.cloud.discovery.enabled=false",
    "compras.recuperacion.inicio-ms=86400000"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class CompraServiceTest {
    @Autowired PedidoService compras;
    @Autowired CarritoRepository carritos;
    @Autowired DetalleCarritoRepository lineas;
    @Autowired PedidoRepository pedidos;
    @Autowired DetallePedidoRepository detalles;
    @Autowired CompraStockPendienteRepository pendientes;
    @Autowired CompraStockService stock;
    @Autowired RecuperacionCompras recuperacion;
    @Autowired PlatformTransactionManager transacciones;
    @Autowired JdbcTemplate jdbc;
    @MockBean CatalogoClient catalogo;
    private Integer carritoId;

    @BeforeEach void preparar() {
        pendientes.deleteAll(); detalles.deleteAll(); pedidos.deleteAll(); lineas.deleteAll(); carritos.deleteAll();
        reset(catalogo);
        when(catalogo.obtenerProducto(1)).thenReturn(new ProductoCatalogoResponse(1, "Figura", "Madera", new BigDecimal("8000"), 10, "S", null));
        when(catalogo.obtenerProducto(2)).thenReturn(new ProductoCatalogoResponse(2, "Mortero", "Piedra", new BigDecimal("15000"), 10, "S", null));
        Carrito carrito = new Carrito(); carrito.setUsuarioNumRut(12345678); carrito = carritos.saveAndFlush(carrito);
        carritoId = carrito.getIdCarrito();
        for (int id : List.of(1, 2)) {
            DetalleCarrito linea = new DetalleCarrito(); linea.setCarrito(carrito); linea.setProductoId(id); linea.setCantidad(id == 1 ? 2 : 1);
            lineas.saveAndFlush(linea);
        }
    }

    @Test void compraEnviaLoteCompletoYConfirmaPedidoConCarritoVacio() {
        PedidoResponse respuesta = compras.crearPedido(12345678);
        assertEquals(new BigDecimal("31000"), respuesta.totalAPagar());
        // El historial conserva el nombre del articulo y el resumen como en la app
        assertEquals(3, respuesta.unidades());
        assertEquals("Figura x2, Mortero x1", respuesta.resumen());
        assertEquals("Figura", compras.obtenerMisPedidos(12345678).get(0).productos().get(0).nombre());
        assertEquals(1, pedidos.count()); assertTrue(lineas.findByCarrito_IdCarrito(carritoId).isEmpty());
        assertEquals(0, pendientes.count());
        verify(catalogo).descontarStock(anyString(), eq(List.of(new LineaStock(1, 2), new LineaStock(2, 1))));
        verify(catalogo, never()).anularStock(anyString());
    }

    @Test void rechazoDelCatalogoReviertePedidoYConservaCarrito() {
        doThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Sin stock")).when(catalogo).descontarStock(anyString(), anyList());
        assertThrows(ResponseStatusException.class, () -> compras.crearPedido(12345678));
        assertEquals(0, pedidos.count()); assertEquals(2, lineas.findByCarrito_IdCarrito(carritoId).size());
        assertEquals(0, pendientes.count()); verify(catalogo).anularStock(anyString());
    }

    @Test void falloLocalDespuesDelDescuentoCompensaUnaSolaOperacion() {
        TransactionTemplate tx = new TransactionTemplate(transacciones);
        assertThrows(IllegalStateException.class, () -> tx.execute(estado -> {
            compras.crearPedido(12345678);
            throw new IllegalStateException("Fallo local antes del commit");
        }));
        assertEquals(0, pedidos.count()); assertEquals(2, lineas.findByCarrito_IdCarrito(carritoId).size());
        assertEquals(0, pendientes.count()); verify(catalogo).descontarStock(anyString(), anyList());
        verify(catalogo).anularStock(anyString());
    }

    @Test void caidaDelCatalogoDejaPendienteDurableYLaRecuperacionReintenta() {
        doThrow(new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Respuesta perdida")).when(catalogo).descontarStock(anyString(), anyList());
        doThrow(new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Fuera de servicio")).when(catalogo).anularStock(anyString());
        assertThrows(ResponseStatusException.class, () -> compras.crearPedido(12345678));
        assertEquals(1, pendientes.count()); assertEquals(0, pedidos.count());
        String id = pendientes.findAll().get(0).getOperacionId();
        doNothing().when(catalogo).anularStock(id);
        jdbc.update("UPDATE compra_stock_pendiente SET creada_en = ?", Timestamp.from(Instant.now().minusSeconds(120)));
        recuperacion.recuperar(); recuperacion.recuperar();
        assertEquals(0, pendientes.count()); assertEquals(2, lineas.findByCarrito_IdCarrito(carritoId).size());
        verify(catalogo, times(2)).anularStock(id);
    }

    @Test void recuperacionNoDevuelveStockDeUnPedidoConfirmado() {
        PedidoResponse compra = compras.crearPedido(12345678);
        CompraStockPendiente registro = new CompraStockPendiente(java.util.UUID.randomUUID().toString(), compra.idPedido());
        pendientes.saveAndFlush(registro);
        stock.compensar(registro.getOperacionId());
        assertEquals(1, pedidos.count()); assertEquals(0, pendientes.count());
        verify(catalogo, never()).anularStock(anyString());
    }

    @Test void dosComprasConcurrentesDelMismoCarritoSoloCreanUnPedido() throws Exception {
        CountDownLatch primera = new CountDownLatch(1);
        CountDownLatch continuar = new CountDownLatch(1);
        doAnswer(invocacion -> { primera.countDown(); assertTrue(continuar.await(5, TimeUnit.SECONDS)); return null; })
                .when(catalogo).descontarStock(anyString(), anyList());
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<Boolean> comprar = () -> { try { compras.crearPedido(12345678); return true; } catch (ResponseStatusException error) { return false; } };
            Future<Boolean> una = executor.submit(comprar);
            assertTrue(primera.await(5, TimeUnit.SECONDS));
            Future<Boolean> otra = executor.submit(comprar);
            continuar.countDown();
            assertEquals(1, (una.get(10, TimeUnit.SECONDS) ? 1 : 0) + (otra.get(10, TimeUnit.SECONDS) ? 1 : 0));
            assertEquals(1, pedidos.count()); verify(catalogo, times(1)).descontarStock(anyString(), anyList());
        } finally { continuar.countDown(); executor.shutdownNow(); }
    }
}
