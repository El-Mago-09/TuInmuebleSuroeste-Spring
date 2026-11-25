package com.tuinmueble.repositorio;

import com.tuinmueble.modelo.Inmueble;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Acceso a datos de la tabla "inmuebles".
 */
public interface InmuebleRepositorio extends JpaRepository<Inmueble, Integer> {

    /** Lista todos los inmuebles, los más recientes primero. */
    List<Inmueble> findAllByOrderByIdInmuebleDesc();

    /** Inmuebles de un propietario (módulo Mi cuenta). */
    List<Inmueble> findByUsuarioIdUsuarioOrderByIdInmuebleDesc(Integer idUsuario);

    /** Los 6 inmuebles disponibles más recientes (destacados del inicio). */
    List<Inmueble> findTop6ByEstadoOrderByIdInmuebleDesc(String estado);

    /** Municipios que tienen inmuebles, para el filtro del catálogo. */
    @Query("SELECT DISTINCT i.municipio FROM Inmueble i ORDER BY i.municipio")
    List<String> listarMunicipios();

    /**
     * Búsqueda del catálogo. Cada filtro vacío (o nulo en el precio) no se aplica.
     * El texto busca en título, descripción y municipio.
     */
    @Query("""
           SELECT i FROM Inmueble i
           WHERE (:texto = '' OR LOWER(i.titulo) LIKE LOWER(CONCAT('%', :texto, '%'))
                              OR LOWER(i.municipio) LIKE LOWER(CONCAT('%', :texto, '%')))
             AND (:municipio = '' OR i.municipio = :municipio)
             AND (:tipo = '' OR i.tipo = :tipo)
             AND (:operacion = '' OR i.operacion = :operacion)
             AND (:precioMaximo IS NULL OR i.precio <= :precioMaximo)
             AND (:soloDisponibles = false OR i.estado = 'disponible')
           ORDER BY i.idInmueble DESC
           """)
    List<Inmueble> buscar(@Param("texto") String texto,
                          @Param("municipio") String municipio,
                          @Param("tipo") String tipo,
                          @Param("operacion") String operacion,
                          @Param("precioMaximo") BigDecimal precioMaximo,
                          @Param("soloDisponibles") boolean soloDisponibles);

    /** Cuenta los inmuebles de un propietario (para no borrar usuarios con inmuebles). */
    long countByUsuarioIdUsuario(Integer idUsuario);

    long countByEstado(String estado);
}
