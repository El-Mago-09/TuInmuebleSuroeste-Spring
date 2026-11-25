package com.tuinmueble.servicio;

/**
 * Correo o contraseña incorrectos al ingresar. La API la responde con 401.
 */
public class CredencialesInvalidasException extends ReglaNegocioException {

    public CredencialesInvalidasException() {
        super("Correo o contraseña incorrectos.");
    }
}
