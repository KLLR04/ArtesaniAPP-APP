
package com.example.ms_pedidos.service;

import com.example.ms_pedidos.dto.DetallePedidoResponse;
import com.example.ms_pedidos.dto.PedidoResponse;
import com.example.ms_pedidos.dto.ProductoCatalogoResponse;
import com.example.ms_pedidos.dto.LineaStock;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.ms_pedidos.model.Carrito;
import com.example.ms_pedidos.model.DetalleCarrito;
import com.example.ms_pedidos.model.DetallePedido;
import com.example.ms_pedidos.model.Pedido;

import com.example.ms_pedidos.repository.CarritoRepository;
import com.example.ms_pedidos.repository.DetalleCarritoRepository;
import com.example.ms_pedidos.repository.PedidoRepository;
import com.example.ms_pedidos.repository.DetallePedidoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class PedidoService {
    private static final Logger log = LoggerFactory.getLogger(PedidoService.class);

    private final CarritoRepository carritoRepository;
    private final DetalleCarritoRepository detalleCarritoRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final CatalogoClient catalogoClient;
    private final CompraStockService compraStockService;

    public PedidoService(
            CarritoRepository carritoRepository,
            DetalleCarritoRepository detalleCarritoRepository,
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detallePedidoRepository,
            CatalogoClient catalogoClient,
            CompraStockService compraStockService) {

        this.carritoRepository = carritoRepository;
        this.detalleCarritoRepository = detalleCarritoRepository;
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.catalogoClient = catalogoClient;
        this.compraStockService = compraStockService;
    }

    // ==========================================
    // CREAR PEDIDO DESDE EL CARRITO
    // ==========================================

    @Transactional(timeout = 30)
    public PedidoResponse crearPedido(Integer numRut) {

        if (numRut == null || numRut <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario no identificado"
            );
        }

        Carrito carrito = carritoRepository
                .findByUsuarioNumRut(numRut)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El usuario no tiene un carrito"
                ));

        List<DetalleCarrito> productosCarrito =
                detalleCarritoRepository.findByCarrito_IdCarrito(
                        carrito.getIdCarrito()
                );

        if (productosCarrito.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede crear un pedido con el carrito vacio"
            );
        }

        BigDecimal total = BigDecimal.ZERO;

        List<DetallePedidoResponse> productosPedido =
                new ArrayList<>();

        // ==========================================
        // VALIDAR PRODUCTOS Y CALCULAR TOTALES
        // ==========================================

        for (DetalleCarrito detalle : productosCarrito) {

            Integer productoId = detalle.getProductoId();
            Integer cantidad = detalle.getCantidad();

            if (cantidad == null || cantidad <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El carrito contiene una cantidad invalida"
                );
            }

            ProductoCatalogoResponse producto;
            try {
                producto = catalogoClient.obtenerProducto(productoId);
            } catch (ResponseStatusException error) {
                if (error.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Un articulo del carrito ya no existe. Revisa el carrito y vuelve a intentarlo"
                    );
                }
                throw error;
            }

            if (!"S".equalsIgnoreCase(
                    producto.disponibilidad())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Uno de los productos no esta disponible"
                );
            }

            if (producto.stock() == null
                    || producto.stock() < cantidad) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Stock insuficiente para el producto " + productoId
                );
            }

            if (producto.precio() == null
                    || producto.precio().signum() < 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El producto tiene un precio invalido"
                );
            }

            BigDecimal subtotal = producto.precio()
                    .multiply(BigDecimal.valueOf(cantidad));

            total = total.add(subtotal);

            productosPedido.add(
                    new DetallePedidoResponse(
                            productoId,
                            recortar(producto.nombre(), 100),
                            recortar(producto.imagenUrl(), 255),
                            cantidad,
                            producto.precio(),
                            subtotal
                    )
            );
        }

        // ==========================================
        // VALIDAR LIMITE DE LOS CAMPOS DECIMAL(10,0)
        // ==========================================

        BigDecimal maximo = new BigDecimal("9999999999");

        if (total.compareTo(maximo) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El total del pedido supera el monto permitido"
            );
        }

        for (DetallePedidoResponse producto : productosPedido) {

            if (producto.precioUnitario().scale() > 0
                    || producto.subtotal().scale() > 0
                    || producto.precioUnitario().compareTo(maximo) > 0
                    || producto.subtotal().compareTo(maximo) > 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Uno de los precios supera el formato permitido"
                );
            }
        }

        // ==========================================
        // GUARDAR PEDIDO
        // ==========================================

        Pedido pedido = new Pedido();
        pedido.setUsuarioNumRut(numRut);
        pedido.setFechaPedido(LocalDate.now());
        pedido.setEstado("P");
        pedido.setTotalAPagar(total);

        pedido = pedidoRepository.saveAndFlush(pedido);

        // ==========================================
        // GUARDAR DETALLES DEL PEDIDO
        // ==========================================

        for (DetallePedidoResponse producto : productosPedido) {

            DetallePedido detallePedido = new DetallePedido();

            detallePedido.setPedido(pedido);
            detallePedido.setProductoId(producto.productoId());
            detallePedido.setCantidad(producto.cantidad());
            detallePedido.setPrecioUnitario(
                    producto.precioUnitario()
            );
            detallePedido.setSubtotal(producto.subtotal());
            detallePedido.setNombreProducto(producto.nombre());
            detallePedido.setImagenUrl(producto.imagenUrl());

            detallePedidoRepository.save(detallePedido);
        }

        // ==========================================
        // VACIAR EL CARRITO
        // ==========================================

        detalleCarritoRepository.deleteAll(productosCarrito);
        detalleCarritoRepository.flush();
        detallePedidoRepository.flush();

        String operacionId = compraStockService.registrar(pedido.getIdPedido());
        compraStockService.bloquear(operacionId);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int estado) {
                if (estado != STATUS_COMMITTED) {
                    try { compraStockService.compensar(operacionId); }
                    catch (RuntimeException error) {
                        // La fila pendiente permanece para reintentar al recuperarse catálogo.
                        log.warn("La devolucion de stock de la operacion {} queda pendiente de recuperacion", operacionId);
                    }
                }
            }
        });
        catalogoClient.descontarStock(operacionId, productosPedido.stream()
                .map(producto -> new LineaStock(producto.productoId(), producto.cantidad())).toList());
        compraStockService.completar(operacionId);

        // ==========================================
        // DEVOLVER EL PEDIDO CREADO
        // ==========================================

        return construirRespuesta(pedido, productosPedido);
    }

    // ==========================================
    // ADMINISTRACION: LISTAR TODOS LOS PEDIDOS
    // ==========================================

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos(String estado) {
        List<Pedido> pedidos = estado == null || estado.isBlank()
                ? pedidoRepository.findAll()
                : pedidoRepository.findByEstado(validarEstado(estado));
        return pedidos.stream()
                .sorted(Comparator.comparing(Pedido::getIdPedido).reversed())
                .map(this::construirRespuestaPedido)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtenerPedidoAdmin(Integer idPedido) {
        return construirRespuestaPedido(buscarPedido(idPedido));
    }

    // ==========================================
    // ADMINISTRACION: CAMBIAR ESTADO
    // P = Pendiente, E = Enviado, R = Recibido
    // ==========================================

    @Transactional
    public PedidoResponse cambiarEstado(Integer idPedido, String estado) {
        Pedido pedido = buscarPedido(idPedido);
        pedido.setEstado(validarEstado(estado));
        return construirRespuestaPedido(pedidoRepository.save(pedido));
    }

    private Pedido buscarPedido(Integer idPedido) {
        if (idPedido == null || idPedido <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El ID del pedido no es valido"
            );
        }
        return pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido no encontrado"
                ));
    }

    private String validarEstado(String estado) {
        String valor = estado == null ? "" : estado.trim().toUpperCase(Locale.ROOT);
        if (!List.of("P", "E", "R").contains(valor)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estado invalido. Use P (Pendiente), E (Enviado) o R (Recibido)"
            );
        }
        return valor;
    }

    private static String recortar(String texto, int maximo) {
        if (texto == null) return null;
        return texto.length() <= maximo ? texto : texto.substring(0, maximo);
    }

    // ==========================================
    // CONSULTAR HISTORIAL DE PEDIDOS
    // ==========================================

    @Transactional(readOnly = true)
    public List<PedidoResponse> obtenerMisPedidos(Integer numRut) {

        if (numRut == null || numRut <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario no identificado"
            );
        }

        List<Pedido> pedidos = pedidoRepository
                .findByUsuarioNumRut(numRut);

        return pedidos.stream()
                .sorted(
                        Comparator.comparing(
                                Pedido::getIdPedido
                        ).reversed()
                )
                .map(this::construirRespuestaPedido)
                .toList();
    }

    // ==========================================
    // CONSULTAR UN PEDIDO POR SU ID
    // ==========================================

    @Transactional(readOnly = true)
    public PedidoResponse obtenerPedidoPorId(
            Integer numRut,
            Integer idPedido) {

        if (numRut == null || numRut <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario no identificado"
            );
        }

        if (idPedido == null || idPedido <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El ID del pedido no es valido"
            );
        }

        Pedido pedido = pedidoRepository
                .findById(idPedido)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido no encontrado"
                ));

        // Evitar que un usuario consulte pedidos ajenos.
        if (!numRut.equals(pedido.getUsuarioNumRut())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Pedido no encontrado"
            );
        }

        return construirRespuestaPedido(pedido);
    }

    // ==========================================
    // CONSTRUIR RESPUESTA DE UN PEDIDO
    // ==========================================

    private PedidoResponse construirRespuestaPedido(Pedido pedido) {

        List<DetallePedidoResponse> productos =
                detallePedidoRepository
                        .findByPedido_IdPedido(
                                pedido.getIdPedido()
                        )
                        .stream()
                        .map(detalle -> new DetallePedidoResponse(
                                detalle.getProductoId(),
                                detalle.getNombreProducto(),
                                detalle.getImagenUrl(),
                                detalle.getCantidad(),
                                detalle.getPrecioUnitario(),
                                detalle.getSubtotal()
                        ))
                        .toList();

        return construirRespuesta(pedido, productos);
    }

    private PedidoResponse construirRespuesta(
            Pedido pedido,
            List<DetallePedidoResponse> productos) {
        int unidades = productos.stream()
                .mapToInt(DetallePedidoResponse::cantidad)
                .sum();
        String resumen = productos.stream()
                .map(p -> (p.nombre() == null ? "Articulo " + p.productoId() : p.nombre())
                        + " x" + p.cantidad())
                .collect(Collectors.joining(", "));
        return new PedidoResponse(
                pedido.getIdPedido(),
                pedido.getUsuarioNumRut(),
                pedido.getFechaPedido(),
                pedido.getEstado(),
                pedido.getTotalAPagar(),
                unidades,
                resumen,
                productos
        );
    }
}
