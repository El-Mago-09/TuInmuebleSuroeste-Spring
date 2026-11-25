package com.tuinmueble.servicio;

import com.tuinmueble.modelo.Inmueble;
import com.tuinmueble.repositorio.FavoritoRepositorio;
import com.tuinmueble.repositorio.InmuebleRepositorio;
import com.tuinmueble.repositorio.SolicitudRepositorio;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio del módulo de inmuebles (catálogo, publicación y administración).
 * Lo usan los controladores web y la API REST.
 */
@Service
public class InmuebleServicio {

    private final InmuebleRepositorio inmuebleRepositorio;
    private final SolicitudRepositorio solicitudRepositorio;
    private final FavoritoRepositorio favoritoRepositorio;
    private final UsuarioServicio usuarioServicio;

    public InmuebleServicio(InmuebleRepositorio inmuebleRepositorio,
                            SolicitudRepositorio solicitudRepositorio,
                            FavoritoRepositorio favoritoRepositorio,
                            UsuarioServicio usuarioServicio) {
        this.inmuebleRepositorio = inmuebleRepositorio;
        this.solicitudRepositorio = solicitudRepositorio;
        this.favoritoRepositorio = favoritoRepositorio;
        this.usuarioServicio = usuarioServicio;
    }

    /** Busca inmuebles con los filtros del catálogo. */
    @Transactional(readOnly = true)
    public List<Inmueble> buscar(FiltroInmuebles filtro) {
        return inmuebleRepositorio.buscar(filtro.texto(), filtro.municipio(), filtro.tipo(),
                filtro.operacion(), filtro.precioMaximo(), filtro.soloDisponibles());
    }

    @Transactional(readOnly = true)
    public List<Inmueble> listarTodos() {
        return inmuebleRepositorio.findAllByOrderByIdInmuebleDesc();
    }

    /** Inmuebles disponibles más recientes para la página de inicio. */
    @Transactional(readOnly = true)
    public List<Inmueble> destacados() {
        return inmuebleRepositorio.findTop6ByEstadoOrderByIdInmuebleDesc("disponible");
    }

    @Transactional(readOnly = true)
    public List<String> municipios() {
        return inmuebleRepositorio.listarMunicipios();
    }

    @Transactional(readOnly = true)
    public List<Inmueble> listarPorPropietario(Integer idUsuario) {
        return inmuebleRepositorio.findByUsuarioIdUsuarioOrderByIdInmuebleDesc(idUsuario);
    }

    /** Busca un inmueble por id o lanza NoEncontradoException. */
    @Transactional(readOnly = true)
    public Inmueble buscarPorId(Integer id) {
        return inmuebleRepositorio.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el inmueble con id " + id + "."));
    }

    /**
     * Crea o actualiza un inmueble.
     *
     * @param inmueble      datos validados
     * @param idPropietario dueño del inmueble (el usuario en sesión o el elegido por el administrador)
     */
    @Transactional
    public Inmueble guardar(Inmueble inmueble, Integer idPropietario) {
        inmueble.setUsuario(usuarioServicio.buscarPorId(idPropietario));
        inmueble.setTitulo(inmueble.getTitulo().trim());
        inmueble.setMunicipio(inmueble.getMunicipio().trim());
        if (inmueble.getImagenUrl() != null && inmueble.getImagenUrl().isBlank()) {
            inmueble.setImagenUrl(null);
        }
        if (inmueble.getIdInmueble() != null) {
            // Se conserva la fecha original de publicación.
            inmueble.setFechaPublicacion(buscarPorId(inmueble.getIdInmueble()).getFechaPublicacion());
        }
        return inmuebleRepositorio.save(inmueble);
    }

    /**
     * Verifica que el usuario sea dueño del inmueble o administrador
     * antes de dejarlo editar o eliminar.
     */
    @Transactional(readOnly = true)
    public Inmueble buscarParaModificar(Integer idInmueble, Integer idUsuario, boolean esAdministrador) {
        Inmueble inmueble = buscarPorId(idInmueble);
        if (!esAdministrador && !inmueble.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new ReglaNegocioException("Solo el propietario puede modificar este inmueble.");
        }
        return inmueble;
    }

    /**
     * Elimina un inmueble si no tiene solicitudes (la BD usa ON DELETE RESTRICT).
     * Sus favoritos se borran primero (en la BD son ON DELETE CASCADE).
     */
    @Transactional
    public void eliminar(Integer id) {
        Inmueble inmueble = buscarPorId(id);
        if (solicitudRepositorio.countByInmuebleIdInmueble(id) > 0) {
            throw new ReglaNegocioException("No se puede eliminar \"" + inmueble.getTitulo()
                    + "\" porque tiene solicitudes de clientes. Cambie su estado en su lugar.");
        }
        favoritoRepositorio.deleteByInmuebleIdInmueble(id);
        inmuebleRepositorio.delete(inmueble);
    }

    @Transactional(readOnly = true)
    public long contar() {
        return inmuebleRepositorio.count();
    }

    @Transactional(readOnly = true)
    public long contarPorEstado(String estado) {
        return inmuebleRepositorio.countByEstado(estado);
    }
}
