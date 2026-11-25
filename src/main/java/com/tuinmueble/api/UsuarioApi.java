package com.tuinmueble.api;

import com.tuinmueble.config.UsuarioSesion;
import com.tuinmueble.modelo.Usuario;
import com.tuinmueble.servicio.UsuarioServicio;
import jakarta.validation.Valid;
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
 * Servicio de gestión de usuarios (JSON).
 *
 * GET    /api/usuarios       lista (administrador)
 * GET    /api/usuarios/{id}  consulta (administrador o el mismo usuario)
 * POST   /api/usuarios       crea con cualquier rol (administrador); ?clave=...
 * PUT    /api/usuarios/{id}  actualiza (administrador o el mismo usuario); ?clave= opcional
 * DELETE /api/usuarios/{id}  elimina (administrador)
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioApi {

    private final UsuarioServicio usuarioServicio;

    public UsuarioApi(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    @GetMapping
    public List<Usuario> listar(@SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false) UsuarioSesion sesion) {
        SesionApi.exigirAdministrador(sesion);
        return usuarioServicio.listar();
    }

    @GetMapping("/{id}")
    public Usuario consultar(@PathVariable Integer id,
                             @SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false) UsuarioSesion sesion) {
        exigirAdministradorOMismo(sesion, id);
        return usuarioServicio.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Usuario> crear(@Valid @RequestBody Usuario usuario,
                                         @RequestParam(defaultValue = "") String clave,
                                         @SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                                         UsuarioSesion sesion) {
        SesionApi.exigirAdministrador(sesion);
        usuario.setIdUsuario(null);
        Usuario creado = usuarioServicio.guardar(usuario, clave);
        return ResponseEntity.created(URI.create("/api/usuarios/" + creado.getIdUsuario())).body(creado);
    }

    @PutMapping("/{id}")
    public Usuario actualizar(@PathVariable Integer id, @Valid @RequestBody Usuario usuario,
                              @RequestParam(defaultValue = "") String clave,
                              @SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                              UsuarioSesion sesion) {
        UsuarioSesion actual = exigirAdministradorOMismo(sesion, id);
        usuario.setIdUsuario(id);
        if (!actual.esAdministrador()) {
            // Un cliente no puede cambiarse el rol a sí mismo.
            usuario.setRol(usuarioServicio.buscarPorId(id).getRol());
        }
        return usuarioServicio.guardar(usuario, clave);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id,
                                         @SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                                         UsuarioSesion sesion) {
        UsuarioSesion admin = SesionApi.exigirAdministrador(sesion);
        if (admin.idUsuario().equals(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puede eliminar su propia cuenta.");
        }
        usuarioServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private UsuarioSesion exigirAdministradorOMismo(UsuarioSesion sesion, Integer id) {
        UsuarioSesion usuario = SesionApi.exigir(sesion);
        if (!usuario.esAdministrador() && !usuario.idUsuario().equals(id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puede consultar o modificar su propia cuenta.");
        }
        return usuario;
    }
}
