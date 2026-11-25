package com.tuinmueble.api;

import com.tuinmueble.config.UsuarioSesion;
import com.tuinmueble.modelo.Usuario;
import com.tuinmueble.servicio.UsuarioServicio;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.net.URI;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * Servicio de autenticación (JSON).
 *
 * POST /api/auth/registro  crea una cuenta de cliente
 * POST /api/auth/ingresar  inicia sesión (Postman guarda la cookie JSESSIONID)
 * GET  /api/auth/yo        datos del usuario en sesión
 * POST /api/auth/salir     cierra la sesión
 */
@RestController
@RequestMapping("/api/auth")
public class AuthApi {

    /** Cuerpo JSON del registro: datos del usuario más la contraseña y su confirmación. */
    public record RegistroPeticion(@Valid Usuario usuario, String clave, String confirmarClave) {
    }

    /** Cuerpo JSON del ingreso. */
    public record IngresoPeticion(@NotBlank(message = "El correo es obligatorio.") String correo,
                                  @NotBlank(message = "La contraseña es obligatoria.") String clave) {
    }

    private final UsuarioServicio usuarioServicio;

    public AuthApi(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    @PostMapping("/registro")
    public ResponseEntity<Usuario> registro(@Valid @RequestBody RegistroPeticion peticion) {
        Usuario nuevo = usuarioServicio.registrar(peticion.usuario(), peticion.clave(), peticion.confirmarClave());
        return ResponseEntity.created(URI.create("/api/usuarios/" + nuevo.getIdUsuario())).body(nuevo);
    }

    @PostMapping("/ingresar")
    public Map<String, Object> ingresar(@Valid @RequestBody IngresoPeticion peticion, HttpServletRequest http) {
        Usuario usuario = usuarioServicio.autenticar(peticion.correo(), peticion.clave());
        HttpSession anterior = http.getSession(false);
        if (anterior != null) {
            anterior.invalidate();
        }
        UsuarioSesion sesion = UsuarioSesion.desde(usuario);
        http.getSession(true).setAttribute(UsuarioSesion.ATRIBUTO, sesion);
        return Map.of("mensaje", "Ingreso correcto.", "usuario", sesion);
    }

    @GetMapping("/yo")
    public UsuarioSesion yo(@SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false) UsuarioSesion sesion) {
        return SesionApi.exigir(sesion);
    }

    @PostMapping("/salir")
    public Map<String, String> salir(HttpServletRequest http) {
        HttpSession sesion = http.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        return Map.of("mensaje", "Sesión cerrada.");
    }
}
