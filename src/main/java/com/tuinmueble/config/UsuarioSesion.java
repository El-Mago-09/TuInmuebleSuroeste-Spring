package com.tuinmueble.config;

import com.tuinmueble.modelo.Usuario;
import java.io.Serializable;

/**
 * Datos mínimos del usuario que se guardan en la sesión HTTP después de ingresar.
 * No se guarda la contraseña ni la entidad completa.
 */
public record UsuarioSesion(Integer idUsuario, String nombre, String correo, String rol) implements Serializable {

    /** Nombre del atributo en la sesión. */
    public static final String ATRIBUTO = "usuarioSesion";

    public static UsuarioSesion desde(Usuario usuario) {
        return new UsuarioSesion(usuario.getIdUsuario(), usuario.getNombre(), usuario.getCorreo(), usuario.getRol());
    }

    public boolean esAdministrador() {
        return "administrador".equals(rol);
    }
}
