package com.tuinmueble.api;

import com.tuinmueble.config.UsuarioSesion;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Utilidades de la API para exigir sesión o rol administrador.
 * Responden 401 (no ha ingresado) o 403 (no tiene permiso).
 */
final class SesionApi {

    private SesionApi() {
    }

    static UsuarioSesion exigir(UsuarioSesion sesion) {
        if (sesion == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Debe ingresar primero (POST /api/auth/ingresar).");
        }
        return sesion;
    }

    static UsuarioSesion exigirAdministrador(UsuarioSesion sesion) {
        UsuarioSesion usuario = exigir(sesion);
        if (!usuario.esAdministrador()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo un administrador puede hacer esta operación.");
        }
        return usuario;
    }
}
