package com.tuinmueble.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Protege la API REST antes de leer el cuerpo de la petición:
 * cualquier operación que no sea GET (crear, actualizar, eliminar) exige sesión.
 * Así, una petición sin sesión recibe 401 aunque además traiga datos inválidos.
 * Las rutas de /api/auth (registro e ingreso) quedan libres.
 */
public class ApiSesionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest peticion, HttpServletResponse respuesta, Object manejador)
            throws Exception {
        if ("GET".equals(peticion.getMethod()) || "OPTIONS".equals(peticion.getMethod())) {
            return true;
        }
        HttpSession sesion = peticion.getSession(false);
        if (sesion != null && sesion.getAttribute(UsuarioSesion.ATRIBUTO) != null) {
            return true;
        }
        respuesta.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        respuesta.setContentType("application/json");
        respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        respuesta.getWriter().write(
                "{\"estado\":401,\"error\":\"Debe ingresar primero (POST /api/auth/ingresar).\"}");
        return false;
    }
}
