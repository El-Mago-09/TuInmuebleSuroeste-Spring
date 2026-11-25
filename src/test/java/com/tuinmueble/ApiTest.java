package com.tuinmueble;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.tuinmueble.modelo.Usuario;
import com.tuinmueble.servicio.UsuarioServicio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * Pruebas de la API REST: códigos HTTP, validaciones y control de acceso.
 * Equivalen a las peticiones de la colección de Postman.
 */
@SpringBootTest
@Transactional
class ApiTest {

    @Autowired private WebApplicationContext contexto;
    @Autowired private UsuarioServicio usuarioServicio;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).build();
        Usuario u = new Usuario();
        u.setNombre("Carlos");
        u.setApellido("Ríos");
        u.setCorreo("carlos@prueba.com");
        usuarioServicio.registrar(u, "Clave2026", "Clave2026");
    }

    @Test
    @DisplayName("GET /api/inmuebles responde 200 con una lista JSON")
    void listarInmuebles() throws Exception {
        mvc.perform(get("/api/inmuebles")).andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("Un inmueble inexistente responde 404 y un id con letras 400")
    void noEncontradoYTipoInvalido() throws Exception {
        mvc.perform(get("/api/inmuebles/99999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value(containsString("No existe")));
        mvc.perform(get("/api/inmuebles/abc")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Crear un inmueble sin haber ingresado responde 401")
    void crearSinSesion() throws Exception {
        mvc.perform(post("/api/inmuebles").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Ingreso con contraseña incorrecta responde 401; correcta responde 200")
    void ingreso() throws Exception {
        mvc.perform(post("/api/auth/ingresar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"carlos@prueba.com\",\"clave\":\"Mala12345\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/ingresar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"carlos@prueba.com\",\"clave\":\"Clave2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.rol").value("cliente"));
    }

    @Test
    @DisplayName("Con sesión: datos inválidos responden 400 con el mensaje de cada campo; datos válidos 201")
    void crearInmuebleConValidaciones() throws Exception {
        MockHttpSession sesion = (MockHttpSession) mvc.perform(post("/api/auth/ingresar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"carlos@prueba.com\",\"clave\":\"Clave2026\"}"))
                .andReturn().getRequest().getSession();

        mvc.perform(post("/api/inmuebles").session(sesion).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Ca\",\"tipo\":\"castillo\",\"operacion\":\"venta\",\"precio\":-1,"
                                + "\"municipio\":\"J4rdin\",\"estado\":\"disponible\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.titulo").exists())
                .andExpect(jsonPath("$.campos.precio").exists())
                .andExpect(jsonPath("$.campos.tipo").exists())
                .andExpect(jsonPath("$.campos.municipio").exists());

        mvc.perform(post("/api/inmuebles").session(sesion).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Casa de bahareque\",\"tipo\":\"casa\",\"operacion\":\"venta\","
                                + "\"precio\":410000000,\"municipio\":\"Jericó\",\"estado\":\"disponible\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.nombre").value("Carlos"));
    }

    @Test
    @DisplayName("Un cliente no puede listar usuarios (403) y la contraseña nunca sale en el JSON")
    void permisosYPrivacidad() throws Exception {
        MockHttpSession sesion = (MockHttpSession) mvc.perform(post("/api/auth/ingresar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"carlos@prueba.com\",\"clave\":\"Clave2026\"}"))
                .andReturn().getRequest().getSession();
        mvc.perform(get("/api/usuarios").session(sesion)).andExpect(status().isForbidden());
        mvc.perform(get("/api/auth/yo").session(sesion)).andExpect(status().isOk())
                .andExpect(jsonPath("$.contrasena").doesNotExist());
    }
}
