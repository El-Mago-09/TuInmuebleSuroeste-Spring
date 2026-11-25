package com.tuinmueble.repositorio;

import com.tuinmueble.modelo.Favorito;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a datos de la tabla "favoritos".
 */
public interface FavoritoRepositorio extends JpaRepository<Favorito, Integer> {

    List<Favorito> findByUsuarioIdUsuarioOrderByIdFavoritoDesc(Integer idUsuario);

    Optional<Favorito> findByUsuarioIdUsuarioAndInmuebleIdInmueble(Integer idUsuario, Integer idInmueble);

    /** Al borrar un inmueble se borran también sus favoritos (ON DELETE CASCADE en la BD). */
    void deleteByInmuebleIdInmueble(Integer idInmueble);
}
