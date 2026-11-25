package com.tuinmueble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tuinmueble.modelo.Inmueble;
import com.tuinmueble.modelo.Solicitud;
import com.tuinmueble.modelo.Usuario;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Pruebas de las validaciones de los campos (Bean Validation) de las entidades:
 * campos obligatorios, textos, números, correo, longitudes y caracteres especiales.
 * No necesitan base de datos ni levantar Spring, por eso son rápidas.
 */
class ValidacionesTest {

    private static final Validator VALIDADOR = Validation.buildDefaultValidatorFactory().getValidator();

    /** Devuelve los nombres de los campos que no pasaron la validación. */
    private static <T> Set<String> camposConError(T objeto) {
        Set<ConstraintViolation<T>> errores = VALIDADOR.validate(objeto);
        return errores.stream().map(e -> e.getPropertyPath().toString()).collect(Collectors.toSet());
    }

    private static Usuario usuarioValido() {
        Usuario u = new Usuario();
        u.setNombre("Laura María");
        u.setApellido("Gómez");
        u.setCorreo("laura.gomez@ejemplo.com");
        u.setTelefono("3104567890");
        u.setRol("cliente");
        return u;
    }

    private static Inmueble inmuebleValido() {
        Inmueble i = new Inmueble();
        i.setTitulo("Casa campestre en Jardín");
        i.setTipo("casa");
        i.setOperacion("venta");
        i.setPrecio(new BigDecimal("450000000"));
        i.setMunicipio("Jardín");
        i.setEstado("disponible");
        return i;
    }

    @Test
    @DisplayName("Datos válidos (con tildes y ñ) no generan errores")
    void datosValidos() {
        assertTrue(camposConError(usuarioValido()).isEmpty());
        assertTrue(camposConError(inmuebleValido()).isEmpty());
    }

    @Test
    @DisplayName("Campos obligatorios vacíos: nombre, apellido, correo, título, precio y municipio")
    void camposObligatorios() {
        Usuario u = usuarioValido();
        u.setNombre("");
        u.setApellido("   ");
        u.setCorreo("");
        assertEquals(Set.of("nombre", "apellido", "correo"), camposConError(u));

        Inmueble i = inmuebleValido();
        i.setTitulo("");
        i.setPrecio(null);
        i.setMunicipio("");
        assertTrue(camposConError(i).containsAll(Set.of("titulo", "precio", "municipio")));
    }

    @ParameterizedTest(name = "Correo inválido: \"{0}\"")
    @ValueSource(strings = {"lauraejemplo.com", "laura@", "@ejemplo.com", "laura@ejemplo", "laura @ejemplo.com", "laura@@ejemplo.com"})
    @DisplayName("Correo electrónico con formato incorrecto")
    void correoInvalido(String correo) {
        Usuario u = usuarioValido();
        u.setCorreo(correo);
        assertEquals(Set.of("correo"), camposConError(u));
    }

    @Test
    @DisplayName("Textos: nombre y municipio no aceptan números ni caracteres especiales")
    void caracteresEspeciales() {
        Usuario u = usuarioValido();
        u.setNombre("Laura3");
        u.setApellido("<script>");
        assertEquals(Set.of("nombre", "apellido"), camposConError(u));

        Inmueble i = inmuebleValido();
        i.setMunicipio("J4rdín#");
        assertEquals(Set.of("municipio"), camposConError(i));
    }

    @Test
    @DisplayName("Números: teléfono solo dígitos (7 a 10) y precio mayor que cero con máximo 10 enteros")
    void numeros() {
        Usuario u = usuarioValido();
        u.setTelefono("31045abc");
        assertEquals(Set.of("telefono"), camposConError(u));
        u.setTelefono("123456");
        assertEquals(Set.of("telefono"), camposConError(u));

        Inmueble i = inmuebleValido();
        i.setPrecio(new BigDecimal("-5"));
        assertEquals(Set.of("precio"), camposConError(i));
        i.setPrecio(new BigDecimal("0"));
        assertEquals(Set.of("precio"), camposConError(i));
        i.setPrecio(new BigDecimal("12345678901"));
        assertEquals(Set.of("precio"), camposConError(i));
        i.setPrecio(new BigDecimal("1500000.555"));
        assertEquals(Set.of("precio"), camposConError(i));
    }

    @Test
    @DisplayName("Longitudes: título de 5 a 150 caracteres, descripción hasta 1000, mensaje de 10 a 500")
    void longitudes() {
        Inmueble i = inmuebleValido();
        i.setTitulo("Casa");                     // 4: por debajo
        assertEquals(Set.of("titulo"), camposConError(i));
        i.setTitulo("Casas");                    // 5: en el límite
        assertTrue(camposConError(i).isEmpty());
        i.setTitulo("x".repeat(151));            // 151: por encima
        assertEquals(Set.of("titulo"), camposConError(i));
        i.setTitulo("Casa campestre");
        i.setDescripcion("x".repeat(1001));
        assertEquals(Set.of("descripcion"), camposConError(i));

        Solicitud s = new Solicitud();
        s.setUsuario(usuarioValido());
        s.setInmueble(inmuebleValido());
        s.setEstado("pendiente");
        s.setMensaje("hola");                    // 4: por debajo de 10
        assertEquals(Set.of("mensaje"), camposConError(s));
        s.setMensaje("x".repeat(501));
        assertEquals(Set.of("mensaje"), camposConError(s));
    }

    @Test
    @DisplayName("Listas cerradas: tipo, operación, estado y rol solo aceptan sus valores; la foto debe ser https")
    void valoresPermitidos() {
        Inmueble i = inmuebleValido();
        i.setTipo("castillo");
        i.setOperacion("permuta");
        i.setEstado("perdido");
        i.setImagenUrl("http://foto.com/casa.jpg");
        assertEquals(Set.of("tipo", "operacion", "estado", "imagenUrl"), camposConError(i));

        Usuario u = usuarioValido();
        u.setRol("superusuario");
        assertEquals(Set.of("rol"), camposConError(u));
    }
}
