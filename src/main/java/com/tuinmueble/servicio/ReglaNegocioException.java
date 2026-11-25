package com.tuinmueble.servicio;

/**
 * Error de una regla del negocio (por ejemplo, correo repetido o borrar un
 * usuario que todavía tiene inmuebles). El mensaje se muestra al usuario.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
