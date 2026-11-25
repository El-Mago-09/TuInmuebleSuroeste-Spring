package com.tuinmueble.controlador;

import com.tuinmueble.servicio.NoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Manejo centralizado de errores de las páginas web.
 * Muestra una página amigable en vez de la traza del servidor.
 */
@ControllerAdvice(basePackages = "com.tuinmueble.controlador")
public class ManejadorErrores {

    /** Registro inexistente, por ejemplo /inmuebles/999. */
    @ExceptionHandler(NoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String noEncontrado(NoEncontradoException e, Model modelo) {
        modelo.addAttribute("titulo", "No encontrado");
        modelo.addAttribute("mensaje", e.getMessage());
        return "error";
    }

    /** Id con letras en la URL, por ejemplo /inmuebles/abc. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String parametroInvalido(MethodArgumentTypeMismatchException e, Model modelo) {
        modelo.addAttribute("titulo", "Solicitud no válida");
        modelo.addAttribute("mensaje", "El valor \"" + e.getValue() + "\" no es válido para " + e.getName() + ".");
        return "error";
    }
}
