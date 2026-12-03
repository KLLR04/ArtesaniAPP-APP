package com.example.ms_catalogo.service;

import com.example.ms_catalogo.model.Favorito;
import com.example.ms_catalogo.model.FavoritoId;
import com.example.ms_catalogo.model.Producto;
import com.example.ms_catalogo.repository.FavoritoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final ProductoService productoService;

    public FavoritoService(
            FavoritoRepository favoritoRepository,
            ProductoService productoService) {
        this.favoritoRepository = favoritoRepository;
        this.productoService = productoService;
    }

    // ==========================================
    // LISTAR MIS FAVORITOS
    // ==========================================
    @Transactional(readOnly = true)
    public List<Producto> listarFavoritos(Integer numRut) {
        validarUsuario(numRut);
        return favoritoRepository.findByUsuarioNumRut(numRut)
                .stream()
                .map(Favorito::getProducto)
                .toList();
    }

    // ==========================================
    // AGREGAR A FAVORITOS (repetirlo no duplica)
    // ==========================================
    @Transactional
    public List<Producto> agregarFavorito(Integer numRut, Integer idProducto) {
        validarUsuario(numRut);
        Producto producto = productoService.obtenerProducto(idProducto);
        FavoritoId id = new FavoritoId(numRut, idProducto);
        if (!favoritoRepository.existsById(id)) {
            favoritoRepository.save(new Favorito(numRut, producto));
        }
        return listarFavoritos(numRut);
    }

    // ==========================================
    // QUITAR DE FAVORITOS
    // ==========================================
    @Transactional
    public List<Producto> quitarFavorito(Integer numRut, Integer idProducto) {
        validarUsuario(numRut);
        FavoritoId id = new FavoritoId(numRut, idProducto);
        if (!favoritoRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "El producto no esta en favoritos"
            );
        }
        favoritoRepository.deleteById(id);
        favoritoRepository.flush();
        return listarFavoritos(numRut);
    }

    private void validarUsuario(Integer numRut) {
        if (numRut == null || numRut <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario no identificado"
            );
        }
    }
}
