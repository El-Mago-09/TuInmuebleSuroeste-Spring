package com.tuinmueble.repositorio;

import com.tuinmueble.modelo.Solicitud;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a datos de la tabla "solicitudes".
 */
public interface SolicitudRepositorio extends JpaRepository<Solicitud, Integer> {

    /** Todas las solicitudes, las más recientes primero (administración). */
    List<Solicitud> findAllByOrderByIdSolicitudDesc();

    /** Solicitudes que hizo un usuario interesado. */
    List<Solicitud> findByUsuarioIdUsuarioOrderByIdSolicitudDesc(Integer idUsuario);

    /** Solicitudes que recibió un propietario sobre sus inmuebles. */
    List<Solicitud> findByInmuebleUsuarioIdUsuarioOrderByIdSolicitudDesc(Integer idPropietario);

    /** Evita que un usuario envíe dos solicitudes pendientes sobre el mismo inmueble. */
    boolean existsByUsuarioIdUsuarioAndInmuebleIdInmuebleAndEstado(Integer idUsuario, Integer idInmueble,
                                                                   String estado);

    /** La BD no deja borrar inmuebles con solicitudes (ON DELETE RESTRICT). */
    long countByInmuebleIdInmueble(Integer idInmueble);

    long countByUsuarioIdUsuario(Integer idUsuario);

    long countByEstado(String estado);
}
