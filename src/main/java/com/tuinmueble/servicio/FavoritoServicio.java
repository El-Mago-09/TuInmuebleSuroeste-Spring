package com.tuinmueble.servicio;

import com.tuinmueble.modelo.Favorito;
import com.tuinmueble.modelo.Inmueble;
import com.tuinmueble.repositorio.FavoritoRepositorio;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas del módulo de favoritos: guardar y quitar inmuebles de la lista del usuario.
 */
@Service
public class FavoritoServicio {

    private final FavoritoRepositorio favoritoRepositorio;
    private final UsuarioServicio usuarioServicio;
    private final InmuebleServicio inmuebleServicio;

    public FavoritoServicio(FavoritoRepositorio favoritoRepositorio, UsuarioServicio usuarioServicio,
                            InmuebleServicio inmuebleServicio) {
        this.favoritoRepositorio = favoritoRepositorio;
        this.usuarioServicio = usuarioServicio;
        this.inmuebleServicio = inmuebleServicio;
    }

    @Transactional(readOnly = true)
    public List<Inmueble> listar(Integer idUsuario) {
        return favoritoRepositorio.findByUsuarioIdUsuarioOrderByIdFavoritoDesc(idUsuario).stream()
                .map(Favorito::getInmueble)
                .toList();
    }

    /** Ids de los inmuebles favoritos, para pintar el corazón lleno en las tarjetas. */
    @Transactional(readOnly = true)
    public Set<Integer> idsFavoritos(Integer idUsuario) {
        if (idUsuario == null) {
            return Set.of();
        }
        return listar(idUsuario).stream().map(Inmueble::getIdInmueble).collect(Collectors.toSet());
    }

    /**
     * Agrega el inmueble a favoritos o lo quita si ya estaba.
     *
     * @return true si quedó guardado, false si se quitó
     */
    @Transactional
    public boolean alternar(Integer idUsuario, Integer idInmueble) {
        Optional<Favorito> existente =
                favoritoRepositorio.findByUsuarioIdUsuarioAndInmuebleIdInmueble(idUsuario, idInmueble);
        if (existente.isPresent()) {
            favoritoRepositorio.delete(existente.get());
            return false;
        }
        favoritoRepositorio.save(new Favorito(usuarioServicio.buscarPorId(idUsuario),
                inmuebleServicio.buscarPorId(idInmueble)));
        return true;
    }
}
