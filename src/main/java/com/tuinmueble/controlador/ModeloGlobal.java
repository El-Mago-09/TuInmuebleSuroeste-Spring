package com.tuinmueble.controlador;

import com.tuinmueble.config.UsuarioSesion;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * Agrega a todas las vistas el usuario en sesión y la ruta actual
 * (el encabezado los usa para el menú y para marcar la opción activa).
 */
@ControllerAdvice(basePackages = "com.tuinmueble.controlador")
public class ModeloGlobal {

    @ModelAttribute
    public void datosDeTodasLasPaginas(@SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                                       UsuarioSesion usuario,
                                       HttpServletRequest peticion, Model modelo) {
        modelo.addAttribute("sesion", usuario);
        modelo.addAttribute("rutaActual", peticion.getRequestURI());
    }
}
