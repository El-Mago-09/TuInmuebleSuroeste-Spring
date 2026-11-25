package com.tuinmueble.api;

import com.tuinmueble.config.UsuarioSesion;
import com.tuinmueble.modelo.Inmueble;
import com.tuinmueble.servicio.FiltroInmuebles;
import com.tuinmueble.servicio.InmuebleServicio;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;

/**
 * API REST de inmuebles (JSON). La consume la versión móvil y cualquier cliente externo.
 *
 * GET    /api/inmuebles            lista y filtra (público)
 * GET    /api/inmuebles/{id}       detalle (público)
 * GET    /api/inmuebles/municipios municipios con inmuebles (público)
 * POST   /api/inmuebles            crea (requiere sesión)
 * PUT    /api/inmuebles/{id}       actualiza (propietario o administrador)
 * DELETE /api/inmuebles/{id}       elimina (propietario o administrador)
 */
@RestController
@RequestMapping("/api/inmuebles")
public class InmuebleApi {

    private final InmuebleServicio inmuebleServicio;

    public InmuebleApi(InmuebleServicio inmuebleServicio) {
        this.inmuebleServicio = inmuebleServicio;
    }

    @GetMapping
    public List<Inmueble> listar(@RequestParam(defaultValue = "") String texto,
                                 @RequestParam(defaultValue = "") String municipio,
                                 @RequestParam(defaultValue = "") String tipo,
                                 @RequestParam(defaultValue = "") String operacion,
                                 @RequestParam(required = false) BigDecimal precioMaximo,
                                 @RequestParam(defaultValue = "false") boolean soloDisponibles) {
        return inmuebleServicio.buscar(
                new FiltroInmuebles(texto, municipio, tipo, operacion, precioMaximo, soloDisponibles));
    }

    @GetMapping("/{id}")
    public Inmueble detalle(@PathVariable Integer id) {
        return inmuebleServicio.buscarPorId(id);
    }

    @GetMapping("/municipios")
    public List<String> municipios() {
        return inmuebleServicio.municipios();
    }

    /** Crea un inmueble a nombre del usuario en sesión. Responde 201 con la ubicación del recurso. */
    @PostMapping
    public ResponseEntity<Inmueble> crear(@Valid @RequestBody Inmueble inmueble,
                                          @SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                                          UsuarioSesion sesion) {
        UsuarioSesion usuario = exigirSesion(sesion);
        inmueble.setIdInmueble(null);
        Inmueble creado = inmuebleServicio.guardar(inmueble, usuario.idUsuario());
        return ResponseEntity.created(URI.create("/api/inmuebles/" + creado.getIdInmueble())).body(creado);
    }

    @PutMapping("/{id}")
    public Inmueble actualizar(@PathVariable Integer id, @Valid @RequestBody Inmueble inmueble,
                               @SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                               UsuarioSesion sesion) {
        UsuarioSesion usuario = exigirSesion(sesion);
        Inmueble actual = inmuebleServicio.buscarParaModificar(id, usuario.idUsuario(), usuario.esAdministrador());
        inmueble.setIdInmueble(id);
        return inmuebleServicio.guardar(inmueble, actual.getUsuario().getIdUsuario());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id,
                                         @SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                                         UsuarioSesion sesion) {
        UsuarioSesion usuario = exigirSesion(sesion);
        inmuebleServicio.buscarParaModificar(id, usuario.idUsuario(), usuario.esAdministrador());
        inmuebleServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private UsuarioSesion exigirSesion(UsuarioSesion sesion) {
        return SesionApi.exigir(sesion);
    }
}
