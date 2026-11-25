package com.tuinmueble.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Protege las páginas privadas:
 * - Mi cuenta, publicar, favoritos y solicitar visita exigen haber ingresado.
 * - /admin/** exige además el rol administrador.
 * Si no cumple, redirige al ingreso (o a la página de acceso denegado).
 */
public class SesionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest peticion, HttpServletResponse respuesta, Object manejador)
            throws Exception {
        HttpSession sesion = peticion.getSession(false);
        UsuarioSesion usuario = sesion == null ? null : (UsuarioSesion) sesion.getAttribute(UsuarioSesion.ATRIBUTO);
        String ruta = peticion.getRequestURI().substring(peticion.getContextPath().length());

        if (usuario == null) {
            // Se guarda la página pedida para volver a ella después de ingresar (solo rutas internas).
            String volver = "GET".equals(peticion.getMethod()) ? ruta : "/";
            respuesta.sendRedirect(peticion.getContextPath() + "/ingresar?volver="
                    + URLEncoder.encode(volver, StandardCharsets.UTF_8));
            return false;
        }
        if (ruta.startsWith("/admin") && !usuario.esAdministrador()) {
            respuesta.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo para administradores.");
            return false;
        }
        return true;
    }
}
