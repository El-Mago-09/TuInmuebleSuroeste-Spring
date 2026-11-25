package com.tuinmueble.controlador.admin;

import com.tuinmueble.config.UsuarioSesion;
import com.tuinmueble.modelo.Inmueble;
import com.tuinmueble.modelo.Usuario;
import com.tuinmueble.servicio.InmuebleServicio;
import com.tuinmueble.servicio.ReglaNegocioException;
import com.tuinmueble.servicio.SolicitudServicio;
import com.tuinmueble.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Área administrativa (solo rol administrador; lo controla SesionInterceptor):
 * panel con indicadores, gestión de usuarios, inmuebles y solicitudes.
 */
@Controller
@RequestMapping("/admin")
public class AdminControlador {

    private final UsuarioServicio usuarioServicio;
    private final InmuebleServicio inmuebleServicio;
    private final SolicitudServicio solicitudServicio;

    public AdminControlador(UsuarioServicio usuarioServicio, InmuebleServicio inmuebleServicio,
                            SolicitudServicio solicitudServicio) {
        this.usuarioServicio = usuarioServicio;
        this.inmuebleServicio = inmuebleServicio;
        this.solicitudServicio = solicitudServicio;
    }

    /* ---------------- Panel ---------------- */

    /** RF: ver indicadores generales de la plataforma. */
    @GetMapping
    public String panel(Model modelo) {
        Map<String, Long> inmueblesPorEstado = new LinkedHashMap<>();
        for (String estado : Inmueble.ESTADOS) {
            inmueblesPorEstado.put(estado, inmuebleServicio.contarPorEstado(estado));
        }
        modelo.addAttribute("totalUsuarios", usuarioServicio.contar());
        modelo.addAttribute("totalInmuebles", inmuebleServicio.contar());
        modelo.addAttribute("pendientes", solicitudServicio.contarPorEstado("pendiente"));
        modelo.addAttribute("inmueblesPorEstado", inmueblesPorEstado);
        modelo.addAttribute("ultimasSolicitudes", solicitudServicio.listar().stream().limit(5).toList());
        return "admin/panel";
    }

    /* ---------------- Usuarios ---------------- */

    @GetMapping("/usuarios")
    public String usuarios(Model modelo) {
        modelo.addAttribute("usuarios", usuarioServicio.listar());
        return "admin/usuarios";
    }

    @GetMapping("/usuarios/nuevo")
    public String nuevoUsuario(Model modelo) {
        modelo.addAttribute("usuario", new Usuario());
        modelo.addAttribute("roles", Usuario.ROLES);
        return "admin/usuario-formulario";
    }

    @GetMapping("/usuarios/{id}/editar")
    public String editarUsuario(@PathVariable Integer id, Model modelo) {
        modelo.addAttribute("usuario", usuarioServicio.buscarPorId(id));
        modelo.addAttribute("roles", Usuario.ROLES);
        return "admin/usuario-formulario";
    }

    /** RF: el administrador crea o edita usuarios y asigna el rol. */
    @PostMapping("/usuarios/guardar")
    public String guardarUsuario(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult errores,
                                 @RequestParam(defaultValue = "") String clave,
                                 Model modelo, RedirectAttributes redireccion) {
        modelo.addAttribute("roles", Usuario.ROLES);
        if (errores.hasErrors()) {
            return "admin/usuario-formulario";
        }
        try {
            boolean esNuevo = usuario.getIdUsuario() == null;
            Usuario guardado = usuarioServicio.guardar(usuario, clave);
            redireccion.addFlashAttribute("exito", (esNuevo ? "Usuario creado: " : "Usuario actualizado: ")
                    + guardado.getNombreCompleto() + ".");
            return "redirect:/admin/usuarios";
        } catch (ReglaNegocioException e) {
            modelo.addAttribute("errorNegocio", e.getMessage());
            return "admin/usuario-formulario";
        }
    }

    @PostMapping("/usuarios/{id}/eliminar")
    public String eliminarUsuario(@PathVariable Integer id,
                                  @SessionAttribute(UsuarioSesion.ATRIBUTO) UsuarioSesion sesion,
                                  RedirectAttributes redireccion) {
        try {
            if (id.equals(sesion.idUsuario())) {
                throw new ReglaNegocioException("No puede eliminar su propia cuenta mientras está en sesión.");
            }
            usuarioServicio.eliminar(id);
            redireccion.addFlashAttribute("exito", "Usuario eliminado.");
        } catch (ReglaNegocioException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    /* ---------------- Inmuebles ---------------- */

    @GetMapping("/inmuebles")
    public String inmuebles(Model modelo) {
        modelo.addAttribute("inmuebles", inmuebleServicio.listarTodos());
        modelo.addAttribute("estados", Inmueble.ESTADOS);
        return "admin/inmuebles";
    }

    /** RF: cambiar el estado de un inmueble (disponible, reservado, vendido, arrendado). */
    @PostMapping("/inmuebles/{id}/estado")
    public String cambiarEstadoInmueble(@PathVariable Integer id, @RequestParam String estado,
                                        RedirectAttributes redireccion) {
        Inmueble inmueble = inmuebleServicio.buscarPorId(id);
        if (!java.util.List.of(Inmueble.ESTADOS).contains(estado)) {
            redireccion.addFlashAttribute("error", "Estado no válido.");
        } else {
            inmueble.setEstado(estado);
            inmuebleServicio.guardar(inmueble, inmueble.getUsuario().getIdUsuario());
            redireccion.addFlashAttribute("exito", "\"" + inmueble.getTitulo() + "\" ahora está " + estado + ".");
        }
        return "redirect:/admin/inmuebles";
    }

    /* ---------------- Solicitudes ---------------- */

    @GetMapping("/solicitudes")
    public String solicitudes(Model modelo) {
        modelo.addAttribute("solicitudes", solicitudServicio.listar());
        return "admin/solicitudes";
    }

    @PostMapping("/solicitudes/{id}/responder")
    public String responder(@PathVariable Integer id, @RequestParam String estado,
                            @SessionAttribute(UsuarioSesion.ATRIBUTO) UsuarioSesion sesion,
                            RedirectAttributes redireccion) {
        try {
            solicitudServicio.responder(id, estado, sesion.idUsuario(), true);
            redireccion.addFlashAttribute("exito", "Solicitud #" + id + " " + estado + ".");
        } catch (ReglaNegocioException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/solicitudes";
    }

    @PostMapping("/solicitudes/{id}/eliminar")
    public String eliminarSolicitud(@PathVariable Integer id, RedirectAttributes redireccion) {
        solicitudServicio.eliminar(id);
        redireccion.addFlashAttribute("exito", "Solicitud #" + id + " eliminada.");
        return "redirect:/admin/solicitudes";
    }
}
