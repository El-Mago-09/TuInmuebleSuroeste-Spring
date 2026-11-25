package com.tuinmueble.servicio;

import com.tuinmueble.modelo.Usuario;
import com.tuinmueble.repositorio.InmuebleRepositorio;
import com.tuinmueble.repositorio.SolicitudRepositorio;
import com.tuinmueble.repositorio.UsuarioRepositorio;
import java.util.List;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio del módulo de usuarios.
 * Los controladores (web y API) llaman a este servicio; nunca al repositorio directamente.
 */
@Service
public class UsuarioServicio {

    /** Mínimo 8 caracteres, con al menos una letra y un número. */
    private static final String REGLA_CONTRASENA = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$";

    private final UsuarioRepositorio usuarioRepositorio;
    private final InmuebleRepositorio inmuebleRepositorio;
    private final SolicitudRepositorio solicitudRepositorio;
    private final BCryptPasswordEncoder cifrador = new BCryptPasswordEncoder();

    /** Spring inyecta los repositorios por el constructor. */
    public UsuarioServicio(UsuarioRepositorio usuarioRepositorio,
                           InmuebleRepositorio inmuebleRepositorio,
                           SolicitudRepositorio solicitudRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.inmuebleRepositorio = inmuebleRepositorio;
        this.solicitudRepositorio = solicitudRepositorio;
    }

    /** Devuelve todos los usuarios ordenados por nombre. */
    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepositorio.findAllByOrderByNombreAscApellidoAsc();
    }

    /** Busca un usuario por id o lanza NoEncontradoException. */
    @Transactional(readOnly = true)
    public Usuario buscarPorId(Integer id) {
        return usuarioRepositorio.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el usuario con id " + id + "."));
    }

    /**
     * Crea o actualiza un usuario.
     *
     * @param usuario    datos ya validados con Bean Validation
     * @param contrasena contraseña en texto plano; obligatoria al crear y opcional al editar
     */
    @Transactional
    public Usuario guardar(Usuario usuario, String contrasena) {
        boolean esNuevo = usuario.getIdUsuario() == null;
        String correo = usuario.getCorreo().trim().toLowerCase();
        usuario.setCorreo(correo);
        usuario.setNombre(usuario.getNombre().trim());
        usuario.setApellido(usuario.getApellido().trim());

        // Regla: el correo no se puede repetir (restricción uq_usuarios_correo).
        usuarioRepositorio.findByCorreoIgnoreCase(correo)
                .filter(otro -> !otro.getIdUsuario().equals(usuario.getIdUsuario()))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe un usuario con el correo " + correo + ".");
                });

        boolean trajoContrasena = contrasena != null && !contrasena.isBlank();
        if (esNuevo && !trajoContrasena) {
            throw new ReglaNegocioException("La contraseña es obligatoria para un usuario nuevo.");
        }
        if (trajoContrasena) {
            if (!contrasena.matches(REGLA_CONTRASENA)) {
                throw new ReglaNegocioException(
                        "La contraseña debe tener mínimo 8 caracteres, con letras y números.");
            }
            usuario.setContrasena(cifrador.encode(contrasena));
        } else {
            // Al editar sin escribir contraseña se conserva la que ya tenía.
            Usuario actual = buscarPorId(usuario.getIdUsuario());
            usuario.setContrasena(actual.getContrasena());
            usuario.setFechaRegistro(actual.getFechaRegistro());
        }
        return usuarioRepositorio.save(usuario);
    }

    /**
     * Registro público (pantalla "Crear cuenta"): siempre crea el usuario con rol cliente,
     * aunque alguien intente enviar otro rol en el formulario.
     */
    @Transactional
    public Usuario registrar(Usuario usuario, String contrasena, String confirmacion) {
        if (contrasena == null || !contrasena.equals(confirmacion)) {
            throw new ReglaNegocioException("Las contraseñas no coinciden.");
        }
        usuario.setIdUsuario(null);
        usuario.setRol("cliente");
        return guardar(usuario, contrasena);
    }

    /**
     * Inicio de sesión: compara la contraseña con el hash BCrypt guardado.
     * El mensaje de error es el mismo si falla el correo o la contraseña,
     * para no revelar qué correos están registrados.
     */
    @Transactional(readOnly = true)
    public Usuario autenticar(String correo, String contrasena) {
        String correoLimpio = correo == null ? "" : correo.trim();
        return usuarioRepositorio.findByCorreoIgnoreCase(correoLimpio)
                .filter(usuario -> contrasena != null && usuario.getContrasena().startsWith("$2")
                        && cifrador.matches(contrasena, usuario.getContrasena()))
                .orElseThrow(CredencialesInvalidasException::new);
    }

    @Transactional(readOnly = true)
    public long contar() {
        return usuarioRepositorio.count();
    }

    /** Elimina un usuario solo si no tiene inmuebles ni solicitudes asociadas. */
    @Transactional
    public void eliminar(Integer id) {
        Usuario usuario = buscarPorId(id);
        if (inmuebleRepositorio.countByUsuarioIdUsuario(id) > 0) {
            throw new ReglaNegocioException("No se puede eliminar a " + usuario.getNombreCompleto()
                    + " porque tiene inmuebles publicados.");
        }
        if (solicitudRepositorio.countByUsuarioIdUsuario(id) > 0) {
            throw new ReglaNegocioException("No se puede eliminar a " + usuario.getNombreCompleto()
                    + " porque tiene solicitudes registradas.");
        }
        usuarioRepositorio.delete(usuario);
    }
}
