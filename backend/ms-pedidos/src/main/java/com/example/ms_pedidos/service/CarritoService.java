
package com.example.ms_pedidos.service;

import com.example.ms_pedidos.dto.CarritoResponse;
import com.example.ms_pedidos.dto.DetalleCarritoResponse;
import com.example.ms_pedidos.dto.ProductoCatalogoResponse;

import com.example.ms_pedidos.model.Carrito;
import com.example.ms_pedidos.model.DetalleCarrito;
import com.example.ms_pedidos.model.DetalleCarritoId;

import com.example.ms_pedidos.repository.CarritoRepository;
import com.example.ms_pedidos.repository.DetalleCarritoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final DetalleCarritoRepository detalleCarritoRepository;
    private final CatalogoClient catalogoClient;

    public CarritoService(
            CarritoRepository carritoRepository,
            DetalleCarritoRepository detalleCarritoRepository,
            CatalogoClient catalogoClient) {

        this.carritoRepository = carritoRepository;
        this.detalleCarritoRepository = detalleCarritoRepository;
        this.catalogoClient = catalogoClient;
    }

    // ==========================================
    // OBTENER O CREAR CARRITO
    // ==========================================

    @Transactional
    public CarritoResponse obtenerOCrearCarrito(Integer numRut) {

        Carrito carrito = buscarOCrearCarrito(numRut);

        return construirRespuesta(carrito);
    }

    // ==========================================
    // AGREGAR PRODUCTOS AL CARRITO
    // ==========================================

    @Transactional
    public CarritoResponse agregarProducto(
            Integer numRut,
            Integer productoId,
            Integer cantidad) {

        if (cantidad == null || cantidad <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La cantidad debe ser mayor que cero"
            );
        }

        ProductoCatalogoResponse producto =
                catalogoClient.obtenerProducto(productoId);

        if (!"S".equalsIgnoreCase(
                producto.disponibilidad())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El producto no esta disponible"
            );
        }

        if (producto.stock() == null
                || producto.stock() < cantidad) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Stock insuficiente"
            );
        }

        Carrito carrito = buscarOCrearCarrito(numRut);

        DetalleCarritoId detalleId =
                new DetalleCarritoId(
                        carrito.getIdCarrito(),
                        productoId
                );

        DetalleCarrito detalle =
                detalleCarritoRepository
                        .findById(detalleId)
                        .orElse(null);

        if (detalle == null) {

            detalle = new DetalleCarrito();
            detalle.setCarrito(carrito);
            detalle.setProductoId(productoId);
            detalle.setCantidad(cantidad);

        } else {

            long nuevaCantidad =
                    (long) detalle.getCantidad() + cantidad;

            if (nuevaCantidad > producto.stock()
                    || nuevaCantidad > Integer.MAX_VALUE) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La cantidad supera el stock disponible"
                );
            }

            detalle.setCantidad((int) nuevaCantidad);
        }

        detalleCarritoRepository.save(detalle);

        return construirRespuesta(carrito);
    }

    // ==========================================
    // ACTUALIZAR CANTIDAD DE UN PRODUCTO
    // ==========================================

    @Transactional
    public CarritoResponse actualizarCantidad(
            Integer numRut,
            Integer productoId,
            Integer cantidad) {

        if (numRut == null || numRut <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario no identificado"
            );
        }

        if (productoId == null || productoId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El ID del producto no es valido"
            );
        }

        if (cantidad == null || cantidad <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La cantidad debe ser mayor que cero"
            );
        }

        Carrito carrito = carritoRepository
                .findByUsuarioNumRut(numRut)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El usuario no tiene un carrito"
                ));

        DetalleCarritoId detalleId =
                new DetalleCarritoId(
                        carrito.getIdCarrito(),
                        productoId
                );

        DetalleCarrito detalle =
                detalleCarritoRepository
                        .findById(detalleId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "El producto no esta en el carrito"
                        ));

        ProductoCatalogoResponse producto =
                catalogoClient.obtenerProducto(productoId);

        if (!"S".equalsIgnoreCase(
                producto.disponibilidad())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El producto no esta disponible"
            );
        }

        if (producto.stock() == null
                || cantidad > producto.stock()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Stock insuficiente"
            );
        }

        detalle.setCantidad(cantidad);
        detalleCarritoRepository.save(detalle);

        return construirRespuesta(carrito);
    }

    // ==========================================
    // ELIMINAR PRODUCTO DEL CARRITO
    // ==========================================

    @Transactional
    public CarritoResponse eliminarProducto(
            Integer numRut,
            Integer productoId) {

        if (numRut == null || numRut <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario no identificado"
            );
        }

        if (productoId == null || productoId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El ID del producto no es valido"
            );
        }

        Carrito carrito = carritoRepository
                .findByUsuarioNumRut(numRut)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El usuario no tiene un carrito"
                ));

        DetalleCarritoId detalleId =
                new DetalleCarritoId(
                        carrito.getIdCarrito(),
                        productoId
                );

        DetalleCarrito detalle =
                detalleCarritoRepository
                        .findById(detalleId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "El producto no esta en el carrito"
                        ));

        detalleCarritoRepository.delete(detalle);

        detalleCarritoRepository.flush();

        return construirRespuesta(carrito);
    }

    // ==========================================
    // BUSCAR O CREAR CARRITO EN MYSQL
    // ==========================================

    private Carrito buscarOCrearCarrito(Integer numRut) {

        if (numRut == null || numRut <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario no identificado"
            );
        }

        return carritoRepository
                .findByUsuarioNumRut(numRut)
                .orElseGet(() -> {
                    Carrito nuevo = new Carrito();
                    nuevo.setUsuarioNumRut(numRut);

                    return carritoRepository.save(nuevo);
                });
    }

    // ==========================================
    // CONSTRUIR RESPUESTA DEL CARRITO
    // ==========================================

    private CarritoResponse construirRespuesta(Carrito carrito) {

        List<DetalleCarritoResponse> productos = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int unidades = 0;

        for (DetalleCarrito detalle : detalleCarritoRepository
                .findByCarrito_IdCarrito(carrito.getIdCarrito())) {
            ProductoCatalogoResponse producto;
            try {
                producto = catalogoClient.obtenerProducto(detalle.getProductoId());
            } catch (ResponseStatusException error) {
                if (error.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                    // Igual que la app: si el administrador borro el
                    // articulo, se retira tambien de los carritos
                    detalleCarritoRepository.delete(detalle);
                    continue;
                }
                throw error;
            }
            BigDecimal precio = producto.precio() == null ? BigDecimal.ZERO : producto.precio();
            BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(detalle.getCantidad()));
            total = total.add(subtotal);
            unidades += detalle.getCantidad();
            productos.add(new DetalleCarritoResponse(
                    detalle.getProductoId(),
                    producto.nombre(),
                    producto.imagenUrl(),
                    precio,
                    detalle.getCantidad(),
                    subtotal
            ));
        }

        return new CarritoResponse(
                carrito.getIdCarrito(),
                productos,
                unidades,
                total
        );
    }

    // ==========================================
    // VACIAR CARRITO
    // ==========================================
    @Transactional
    public CarritoResponse vaciarCarrito(Integer numRut) {
        Carrito carrito = buscarOCrearCarrito(numRut);
        detalleCarritoRepository.deleteAll(
                detalleCarritoRepository.findByCarrito_IdCarrito(carrito.getIdCarrito())
        );
        detalleCarritoRepository.flush();
        return construirRespuesta(carrito);
    }
}
