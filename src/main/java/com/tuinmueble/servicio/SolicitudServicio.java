package com.tuinmueble.servicio;

import com.tuinmueble.modelo.Inmueble;
import com.tuinmueble.modelo.Solicitud;
import com.tuinmueble.modelo.Usuario;
import com.tuinmueble.repositorio.SolicitudRepositorio;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio del módulo de solicitudes de información o visita.
 */
@Service
public class SolicitudServicio {

    private final SolicitudRepositorio solicitudRepositorio;
    private final UsuarioServicio usuarioServicio;
    private final InmuebleServicio inmuebleServicio;

    public SolicitudServicio(SolicitudRepositorio solicitudRepositorio,
                             UsuarioServicio usuarioServicio,
                             InmuebleServicio inmuebleServicio) {
        this.solicitudRepositorio = solicitudRepositorio;
        this.usuarioServicio = usuarioServicio;
        this.inmuebleServicio = inmuebleServicio;
    }

    @Transactional(readOnly = true)
    public List<Solicitud> listar() {
        return solicitudRepositorio.findAllByOrderByIdSolicitudDesc();
    }

    /** Solicitudes que envió el usuario. */
    @Transactional(readOnly = true)
    public List<Solicitud> enviadasPor(Integer idUsuario) {
        return solicitudRepositorio.findByUsuarioIdUsuarioOrderByIdSolicitudDesc(idUsuario);
    }

    /** Solicitudes que recibió el usuario sobre sus inmuebles. */
    @Transactional(readOnly = true)
    public List<Solicitud> recibidasPor(Integer idPropietario) {
        return solicitudRepositorio.findByInmuebleUsuarioIdUsuarioOrderByIdSolicitudDesc(idPropietario);
    }

    @Transactional(readOnly = true)
    public Solicitud buscarPorId(Integer id) {
        return solicitudRepositorio.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la solicitud con id " + id + "."));
    }

    /**
     * Registra una solicitud. Reglas del negocio:
     * el inmueble debe estar disponible, el interesado no puede ser el propietario
     * y no puede tener otra solicitud pendiente sobre el mismo inmueble.
     */
    @Transactional
    public Solicitud crear(Integer idUsuario, Integer idInmueble, String mensaje) {
        Usuario interesado = usuarioServicio.buscarPorId(idUsuario);
        Inmueble inmueble = inmuebleServicio.buscarPorId(idInmueble);

        if (!"disponible".equals(inmueble.getEstado())) {
            throw new ReglaNegocioException("El inmueble \"" + inmueble.getTitulo()
                    + "\" no está disponible (estado: " + inmueble.getEstado() + ").");
        }
        if (inmueble.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new ReglaNegocioException("No puede solicitar información de su propio inmueble.");
        }
        if (solicitudRepositorio.existsByUsuarioIdUsuarioAndInmuebleIdInmuebleAndEstado(
                idUsuario, idInmueble, "pendiente")) {
            throw new ReglaNegocioException("Ya tiene una solicitud pendiente para este inmueble.");
        }
        String texto = mensaje == null ? "" : mensaje.trim();
        if (texto.length() < 10 || texto.length() > 500) {
            throw new ReglaNegocioException("El mensaje debe tener entre 10 y 500 caracteres.");
        }

        Solicitud solicitud = new Solicitud();
        solicitud.setUsuario(interesado);
        solicitud.setInmueble(inmueble);
        solicitud.setMensaje(texto);
        solicitud.setEstado("pendiente");
        return solicitudRepositorio.save(solicitud);
    }

    /**
     * Aprueba o rechaza una solicitud. Solo puede hacerlo el propietario del
     * inmueble o un administrador, y solo si la solicitud sigue pendiente.
     */
    @Transactional
    public Solicitud responder(Integer idSolicitud, String estado, Integer idUsuario, boolean esAdministrador) {
        if (!"aprobada".equals(estado) && !"rechazada".equals(estado)) {
            throw new ReglaNegocioException("La respuesta debe ser aprobada o rechazada.");
        }
        Solicitud solicitud = buscarPorId(idSolicitud);
        boolean esPropietario = solicitud.getInmueble().getUsuario().getIdUsuario().equals(idUsuario);
        if (!esPropietario && !esAdministrador) {
            throw new ReglaNegocioException("Solo el propietario del inmueble puede responder esta solicitud.");
        }
        if (!"pendiente".equals(solicitud.getEstado())) {
            throw new ReglaNegocioException("La solicitud #" + idSolicitud + " ya fue " + solicitud.getEstado() + ".");
        }
        solicitud.setEstado(estado);
        return solicitudRepositorio.save(solicitud);
    }

    @Transactional
    public void eliminar(Integer id) {
        solicitudRepositorio.delete(buscarPorId(id));
    }

    @Transactional(readOnly = true)
    public long contarPorEstado(String estado) {
        return solicitudRepositorio.countByEstado(estado);
    }
}
