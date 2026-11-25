package com.tuinmueble.controlador;

import com.tuinmueble.config.UsuarioSesion;
import com.tuinmueble.modelo.Inmueble;
import com.tuinmueble.servicio.InmuebleServicio;
import com.tuinmueble.servicio.ReglaNegocioException;
import com.tuinmueble.servicio.UsuarioServicio;
import jakarta.validation.Valid;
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
 * Publicar, editar y eliminar inmuebles.
 * Un cliente solo modifica sus propios inmuebles; el administrador puede modificar cualquiera
 * y elegir el propietario.
 */
@Controller
@RequestMapping("/publicar")
public class PublicarControlador {

    private final InmuebleServicio inmuebleServicio;
    private final UsuarioServicio usuarioServicio;

    public PublicarControlador(InmuebleServicio inmuebleServicio, UsuarioServicio usuarioServicio) {
        this.inmuebleServicio = inmuebleServicio;
        this.usuarioServicio = usuarioServicio;
    }

    /** Listas de los selectores del formulario. */
    @ModelAttribute
    public void datosFormulario(Model modelo) {
        modelo.addAttribute("tipos", Inmueble.TIPOS);
        modelo.addAttribute("operaciones", Inmueble.OPERACIONES);
        modelo.addAttribute("estados", Inmueble.ESTADOS);
    }

    @GetMapping
    public String nuevo(@SessionAttribute(UsuarioSesion.ATRIBUTO) UsuarioSesion sesion, Model modelo) {
        modelo.addAttribute("inmueble", new Inmueble());
        return formulario(sesion, sesion.idUsuario(), modelo);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, @SessionAttribute(UsuarioSesion.ATRIBUTO) UsuarioSesion sesion,
                         Model modelo, RedirectAttributes redireccion) {
        try {
            Inmueble inmueble = inmuebleServicio.buscarParaModificar(id, sesion.idUsuario(), sesion.esAdministrador());
            modelo.addAttribute("inmueble", inmueble);
            return formulario(sesion, inmueble.getUsuario().getIdUsuario(), modelo);
        } catch (ReglaNegocioException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
            return "redirect:/mi-cuenta";
        }
    }

    /** RF: publicar o actualizar un inmueble con validación de todos los campos. */
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("inmueble") Inmueble inmueble, BindingResult errores,
                          @RequestParam(required = false) Integer idPropietario,
                          @SessionAttribute(UsuarioSesion.ATRIBUTO) UsuarioSesion sesion,
                          Model modelo, RedirectAttributes redireccion) {
        // Solo el administrador puede asignar otro propietario; un cliente siempre publica a su nombre.
        Integer propietario = sesion.esAdministrador() && idPropietario != null ? idPropietario : sesion.idUsuario();
        if (errores.hasErrors()) {
            return formulario(sesion, propietario, modelo);
        }
        try {
            boolean esNuevo = inmueble.getIdInmueble() == null;
            if (!esNuevo) {
                Inmueble actual = inmuebleServicio.buscarParaModificar(inmueble.getIdInmueble(),
                        sesion.idUsuario(), sesion.esAdministrador());
                if (!sesion.esAdministrador()) {
                    propietario = actual.getUsuario().getIdUsuario();
                }
            }
            Inmueble guardado = inmuebleServicio.guardar(inmueble, propietario);
            redireccion.addFlashAttribute("exito", esNuevo
                    ? "Inmueble publicado: \"" + guardado.getTitulo() + "\"."
                    : "Cambios guardados en \"" + guardado.getTitulo() + "\".");
            return "redirect:/inmuebles/" + guardado.getIdInmueble();
        } catch (ReglaNegocioException e) {
            modelo.addAttribute("errorNegocio", e.getMessage());
            return formulario(sesion, propietario, modelo);
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Integer id, @SessionAttribute(UsuarioSesion.ATRIBUTO) UsuarioSesion sesion,
                           RedirectAttributes redireccion) {
        try {
            Inmueble inmueble = inmuebleServicio.buscarParaModificar(id, sesion.idUsuario(), sesion.esAdministrador());
            inmuebleServicio.eliminar(id);
            redireccion.addFlashAttribute("exito", "Inmueble \"" + inmueble.getTitulo() + "\" eliminado.");
        } catch (ReglaNegocioException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return sesion.esAdministrador() ? "redirect:/admin/inmuebles" : "redirect:/mi-cuenta";
    }

    private String formulario(UsuarioSesion sesion, Integer idPropietario, Model modelo) {
        if (sesion.esAdministrador()) {
            modelo.addAttribute("propietarios", usuarioServicio.listar());
        }
        modelo.addAttribute("idPropietario", idPropietario);
        return "cuenta/publicar";
    }
}
