package com.tuinmueble.repositorio;

import com.tuinmueble.modelo.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acceso a datos de la tabla "usuarios".
 * Spring Data JPA genera la implementación (save, findById, findAll, deleteById...).
 */
public interface UsuarioRepositorio extends JpaRepository<Usuario, Integer> {

    /** Busca un usuario por su correo (se usa para no repetir correos). */
    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    /** Lista los usuarios ordenados por nombre. */
    List<Usuario> findAllByOrderByNombreAscApellidoAsc();
}
