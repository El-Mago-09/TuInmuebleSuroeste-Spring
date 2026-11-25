package com.tuinmueble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tuinmueble.modelo.Inmueble;
import com.tuinmueble.modelo.Solicitud;
import com.tuinmueble.modelo.Usuario;
import com.tuinmueble.servicio.CredencialesInvalidasException;
import com.tuinmueble.servicio.FavoritoServicio;
import com.tuinmueble.servicio.FiltroInmuebles;
import com.tuinmueble.servicio.InmuebleServicio;
import com.tuinmueble.servicio.ReglaNegocioException;
import com.tuinmueble.servicio.SolicitudServicio;
import com.tuinmueble.servicio.UsuarioServicio;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pruebas de las reglas de negocio de los servicios (usuarios, inmuebles,
 * solicitudes y favoritos). Cada prueba corre en una transacción que se
 * revierte al final, así no se afectan entre sí.
 */
@SpringBootTest
@Transactional
class ServiciosTest {

    @Autowired private UsuarioServicio usuarioServicio;
    @Autowired private InmuebleServicio inmuebleServicio;
    @Autowired private SolicitudServicio solicitudServicio;
    @Autowired private FavoritoServicio favoritoServicio;

    private Usuario propietario;
    private Usuario interesado;
    private Inmueble casa;

    @BeforeEach
    void prepararDatos() {
        propietario = usuarioServicio.registrar(usuario("Laura", "laura@prueba.com"), "Clave2026", "Clave2026");
        interesado = usuarioServicio.registrar(usuario("Carlos", "carlos@prueba.com"), "Clave2026", "Clave2026");
        casa = inmuebleServicio.guardar(inmueble("Casa campestre en Jardín", "Jardín", "venta", 450_000_000), propietario.getIdUsuario());
    }

    @Test
    @DisplayName("El registro cifra la contraseña con BCrypt y siempre asigna rol cliente")
    void registroCifraYAsignaCliente() {
        Usuario u = usuario("Ana", "ana@prueba.com");
        u.setRol("administrador");
        Usuario guardado = usuarioServicio.registrar(u, "Segura2026", "Segura2026");
        assertEquals("cliente", guardado.getRol());
        assertNotEquals("Segura2026", guardado.getContrasena());
        assertTrue(guardado.getContrasena().startsWith("$2"));
    }

    @Test
    @DisplayName("No se permite registrar dos usuarios con el mismo correo (sin importar mayúsculas)")
    void correoRepetido() {
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> usuarioServicio.registrar(usuario("Otra", "LAURA@prueba.com"), "Clave2026", "Clave2026"));
        assertTrue(e.getMessage().contains("Ya existe"));
    }

    @Test
    @DisplayName("La contraseña debe tener 8 caracteres con letras y números, y coincidir con la confirmación")
    void reglasDeContrasena() {
        assertThrows(ReglaNegocioException.class,
                () -> usuarioServicio.registrar(usuario("Ana", "a1@prueba.com"), "corta1", "corta1"));
        assertThrows(ReglaNegocioException.class,
                () -> usuarioServicio.registrar(usuario("Ana", "a2@prueba.com"), "solotexto", "solotexto"));
        assertThrows(ReglaNegocioException.class,
                () -> usuarioServicio.registrar(usuario("Ana", "a3@prueba.com"), "Clave2026", "Clave2027"));
    }

    @Test
    @DisplayName("Ingreso: acepta la contraseña correcta y rechaza la incorrecta")
    void autenticacion() {
        assertEquals(propietario.getIdUsuario(),
                usuarioServicio.autenticar("laura@prueba.com", "Clave2026").getIdUsuario());
        assertThrows(CredencialesInvalidasException.class,
                () -> usuarioServicio.autenticar("laura@prueba.com", "Incorrecta1"));
        assertThrows(CredencialesInvalidasException.class,
                () -> usuarioServicio.autenticar("noexiste@prueba.com", "Clave2026"));
    }

    @Test
    @DisplayName("El catálogo filtra por municipio, operación y precio máximo")
    void filtrosDelCatalogo() {
        inmuebleServicio.guardar(inmueble("Apartamento en Andes", "Andes", "arriendo", 1_500_000), propietario.getIdUsuario());
        assertEquals(1, inmuebleServicio.buscar(new FiltroInmuebles("", "Jardín", "", "", null, false)).size());
        assertEquals(1, inmuebleServicio.buscar(new FiltroInmuebles("", "", "", "arriendo", null, false)).size());
        assertEquals(1, inmuebleServicio.buscar(new FiltroInmuebles("", "", "", "", new BigDecimal("2000000"), false)).size());
        assertEquals(1, inmuebleServicio.buscar(new FiltroInmuebles("campestre", "", "", "", null, false)).size());
    }

    @Test
    @DisplayName("Solo el propietario (o un administrador) puede modificar un inmueble")
    void permisosSobreInmueble() {
        assertThrows(ReglaNegocioException.class,
                () -> inmuebleServicio.buscarParaModificar(casa.getIdInmueble(), interesado.getIdUsuario(), false));
        assertEquals(casa.getIdInmueble(),
                inmuebleServicio.buscarParaModificar(casa.getIdInmueble(), interesado.getIdUsuario(), true).getIdInmueble());
    }

    @Test
    @DisplayName("Solicitud: se crea pendiente y no se puede duplicar ni hacer sobre el inmueble propio")
    void reglasDeSolicitud() {
        Solicitud s = solicitudServicio.crear(interesado.getIdUsuario(), casa.getIdInmueble(), "Quiero visitarla el sábado");
        assertEquals("pendiente", s.getEstado());
        assertThrows(ReglaNegocioException.class,
                () -> solicitudServicio.crear(interesado.getIdUsuario(), casa.getIdInmueble(), "Otra vez la misma visita"));
        assertThrows(ReglaNegocioException.class,
                () -> solicitudServicio.crear(propietario.getIdUsuario(), casa.getIdInmueble(), "Mi propio inmueble"));
        assertThrows(ReglaNegocioException.class,
                () -> solicitudServicio.crear(interesado.getIdUsuario(), casa.getIdInmueble(), "corto"));
    }

    @Test
    @DisplayName("No se aceptan solicitudes sobre inmuebles que no están disponibles")
    void inmuebleNoDisponible() {
        casa.setEstado("vendido");
        inmuebleServicio.guardar(casa, propietario.getIdUsuario());
        assertThrows(ReglaNegocioException.class,
                () -> solicitudServicio.crear(interesado.getIdUsuario(), casa.getIdInmueble(), "¿Sigue disponible?"));
    }

    @Test
    @DisplayName("El propietario responde la solicitud una sola vez; otro usuario no puede responderla")
    void responderSolicitud() {
        Solicitud s = solicitudServicio.crear(interesado.getIdUsuario(), casa.getIdInmueble(), "Quiero visitarla el sábado");
        assertThrows(ReglaNegocioException.class,
                () -> solicitudServicio.responder(s.getIdSolicitud(), "aprobada", interesado.getIdUsuario(), false));
        assertEquals("aprobada",
                solicitudServicio.responder(s.getIdSolicitud(), "aprobada", propietario.getIdUsuario(), false).getEstado());
        assertThrows(ReglaNegocioException.class,
                () -> solicitudServicio.responder(s.getIdSolicitud(), "rechazada", propietario.getIdUsuario(), false));
    }

    @Test
    @DisplayName("No se puede eliminar un inmueble con solicitudes ni un usuario con inmuebles")
    void eliminacionesProtegidas() {
        solicitudServicio.crear(interesado.getIdUsuario(), casa.getIdInmueble(), "Quiero visitarla el sábado");
        assertThrows(ReglaNegocioException.class, () -> inmuebleServicio.eliminar(casa.getIdInmueble()));
        assertThrows(ReglaNegocioException.class, () -> usuarioServicio.eliminar(propietario.getIdUsuario()));
    }

    @Test
    @DisplayName("Favoritos: el mismo botón agrega y quita el inmueble")
    void alternarFavorito() {
        assertTrue(favoritoServicio.alternar(interesado.getIdUsuario(), casa.getIdInmueble()));
        assertEquals(1, favoritoServicio.listar(interesado.getIdUsuario()).size());
        assertFalse(favoritoServicio.alternar(interesado.getIdUsuario(), casa.getIdInmueble()));
        assertTrue(favoritoServicio.listar(interesado.getIdUsuario()).isEmpty());
    }

    /* ---------- Datos de apoyo ---------- */

    private static Usuario usuario(String nombre, String correo) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setApellido("Prueba");
        u.setCorreo(correo);
        u.setTelefono("3001234567");
        return u;
    }

    private static Inmueble inmueble(String titulo, String municipio, String operacion, long precio) {
        Inmueble i = new Inmueble();
        i.setTitulo(titulo);
        i.setTipo("casa");
        i.setOperacion(operacion);
        i.setPrecio(BigDecimal.valueOf(precio));
        i.setMunicipio(municipio);
        i.setEstado("disponible");
        return i;
    }
}
