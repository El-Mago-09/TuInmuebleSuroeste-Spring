package com.tuinmueble.api;

import com.tuinmueble.config.UsuarioSesion;
import com.tuinmueble.modelo.Solicitud;
import com.tuinmueble.servicio.SolicitudServicio;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * Servicio de solicitudes de información o visita (JSON).
 *
 * GET    /api/solicitudes            todas (administrador)
 * GET    /api/solicitudes/enviadas   las que hizo el usuario en sesión
 * GET    /api/solicitudes/recibidas  las que recibió sobre sus inmuebles
 * POST   /api/solicitudes            crea {"idInmueble": 1, "mensaje": "..."}
 * PATCH  /api/solicitudes/{id}/estado responde {"estado": "aprobada" | "rechazada"}
 * DELETE /api/solicitudes/{id}       elimina (administrador)
 */
@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudApi {

    public record NuevaSolicitud(@NotNull(message = "El inmueble es obligatorio.") Integer idInmueble,
                                 @NotBlank(message = "El mensaje es obligatorio.") String mensaje) {
    }

    public record CambioEstado(@NotBlank(message = "El estado es obligatorio.") String estado) {
    }

    private final SolicitudServicio solicitudServicio;

    public SolicitudApi(SolicitudServicio solicitudServicio) {
        this.solicitudServicio = solicitudServicio;
    }

    @GetMapping
    public List<Solicitud> todas(@SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false) UsuarioSesion sesion) {
        SesionApi.exigirAdministrador(sesion);
        return solicitudServicio.listar();
    }

    @GetMapping("/enviadas")
    public List<Solicitud> enviadas(@SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                                    UsuarioSesion sesion) {
        return solicitudServicio.enviadasPor(SesionApi.exigir(sesion).idUsuario());
    }

    @GetMapping("/recibidas")
    public List<Solicitud> recibidas(@SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                                     UsuarioSesion sesion) {
        return solicitudServicio.recibidasPor(SesionApi.exigir(sesion).idUsuario());
    }

    @PostMapping
    public ResponseEntity<Solicitud> crear(@Valid @RequestBody NuevaSolicitud peticion,
                                           @SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                                           UsuarioSesion sesion) {
        Solicitud creada = solicitudServicio.crear(SesionApi.exigir(sesion).idUsuario(),
                peticion.idInmueble(), peticion.mensaje());
        return ResponseEntity.created(URI.create("/api/solicitudes/" + creada.getIdSolicitud())).body(creada);
    }

    @PatchMapping("/{id}/estado")
    public Solicitud responder(@PathVariable Integer id, @Valid @RequestBody CambioEstado peticion,
                               @SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                               UsuarioSesion sesion) {
        UsuarioSesion usuario = SesionApi.exigir(sesion);
        return solicitudServicio.responder(id, peticion.estado(), usuario.idUsuario(), usuario.esAdministrador());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id,
                                         @SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                                         UsuarioSesion sesion) {
        SesionApi.exigirAdministrador(sesion);
        solicitudServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
