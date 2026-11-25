package com.tuinmueble.servicio;

/**
 * Se lanza cuando se pide un registro (usuario, inmueble o solicitud) que no existe.
 */
public class NoEncontradoException extends RuntimeException {

    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
