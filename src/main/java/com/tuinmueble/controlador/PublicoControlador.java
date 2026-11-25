package com.tuinmueble.controlador;

import com.tuinmueble.config.UsuarioSesion;
import com.tuinmueble.modelo.Inmueble;
import com.tuinmueble.servicio.FavoritoServicio;
import com.tuinmueble.servicio.FiltroInmuebles;
import com.tuinmueble.servicio.InmuebleServicio;
import com.tuinmueble.servicio.ReglaNegocioException;
import com.tuinmueble.servicio.SolicitudServicio;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Páginas públicas: inicio, catálogo con filtros y detalle del inmueble.
 * Desde el detalle, un usuario que ingresó puede solicitar información o visita.
 */
@Controller
public class PublicoControlador {

    private final InmuebleServicio inmuebleServicio;
    private final SolicitudServicio solicitudServicio;
    private final FavoritoServicio favoritoServicio;

    public PublicoControlador(InmuebleServicio inmuebleServicio, SolicitudServicio solicitudServicio,
                              FavoritoServicio favoritoServicio) {
        this.inmuebleServicio = inmuebleServicio;
        this.solicitudServicio = solicitudServicio;
        this.favoritoServicio = favoritoServicio;
    }

    /** RF: ver inmuebles destacados y buscar desde el inicio. */
    @GetMapping("/")
    public String inicio(@SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false) UsuarioSesion sesion,
                         Model modelo) {
        modelo.addAttribute("destacados", inmuebleServicio.destacados());
        modelo.addAttribute("municipios", inmuebleServicio.municipios());
        modelo.addAttribute("tipos", Inmueble.TIPOS);
        modelo.addAttribute("favoritos", favoritoServicio.idsFavoritos(sesion == null ? null : sesion.idUsuario()));
        return "publico/inicio";
    }

    /**
     * RF: consultar el catálogo con filtros. Todos los filtros son opcionales.
     * El precio máximo llega como texto para validar que sea un número.
     */
    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(defaultValue = "") String texto,
                           @RequestParam(defaultValue = "") String municipio,
                           @RequestParam(defaultValue = "") String tipo,
                           @RequestParam(defaultValue = "") String operacion,
                           @RequestParam(defaultValue = "") String precioMaximo,
                           @RequestParam(defaultValue = "false") boolean soloDisponibles,
                           @SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false) UsuarioSesion sesion,
                           Model modelo) {
        BigDecimal tope = null;
        if (!precioMaximo.isBlank()) {
            try {
                tope = new BigDecimal(precioMaximo.replace(".", "").replace(",", "").trim());
                if (tope.signum() <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                modelo.addAttribute("errorFiltro", "El precio máximo debe ser un número mayor que cero.");
            }
        }
        FiltroInmuebles filtro = new FiltroInmuebles(texto, municipio, tipo, operacion, tope, soloDisponibles);
        modelo.addAttribute("inmuebles", inmuebleServicio.buscar(filtro));
        modelo.addAttribute("filtro", filtro);
        modelo.addAttribute("precioMaximo", precioMaximo);
        modelo.addAttribute("municipios", inmuebleServicio.municipios());
        modelo.addAttribute("tipos", Inmueble.TIPOS);
        modelo.addAttribute("operaciones", Inmueble.OPERACIONES);
        modelo.addAttribute("favoritos", favoritoServicio.idsFavoritos(sesion == null ? null : sesion.idUsuario()));
        return "publico/catalogo";
    }

    /** RF: ver el detalle de un inmueble. */
    @GetMapping("/inmuebles/{id}")
    public String detalle(@PathVariable Integer id,
                          @SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false) UsuarioSesion sesion,
                          Model modelo) {
        Inmueble inmueble = inmuebleServicio.buscarPorId(id);
        modelo.addAttribute("inmueble", inmueble);
        modelo.addAttribute("esFavorito", favoritoServicio.idsFavoritos(
                sesion == null ? null : sesion.idUsuario()).contains(id));
        modelo.addAttribute("esPropietario", sesion != null
                && inmueble.getUsuario().getIdUsuario().equals(sesion.idUsuario()));
        return "publico/detalle";
    }

    /** RF: solicitar información o visita (requiere haber ingresado; lo controla el interceptor). */
    @PostMapping("/inmuebles/{id}/solicitar")
    public String solicitar(@PathVariable Integer id, @RequestParam(defaultValue = "") String mensaje,
                            @SessionAttribute(UsuarioSesion.ATRIBUTO) UsuarioSesion sesion,
                            RedirectAttributes redireccion) {
        try {
            solicitudServicio.crear(sesion.idUsuario(), id, mensaje);
            redireccion.addFlashAttribute("exito",
                    "Solicitud enviada. El propietario la verá en su cuenta y le responderá.");
        } catch (ReglaNegocioException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
            redireccion.addFlashAttribute("mensajeEscrito", mensaje);
        }
        return "redirect:/inmuebles/" + id;
    }
}
