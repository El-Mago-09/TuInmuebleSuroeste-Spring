package com.tuinmueble.controlador;

import com.tuinmueble.config.UsuarioSesion;
import com.tuinmueble.modelo.Usuario;
import com.tuinmueble.servicio.FavoritoServicio;
import com.tuinmueble.servicio.InmuebleServicio;
import com.tuinmueble.servicio.ReglaNegocioException;
import com.tuinmueble.servicio.SolicitudServicio;
import com.tuinmueble.servicio.UsuarioServicio;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Cuenta del usuario: crear cuenta, ingresar, salir, Mi cuenta y favoritos.
 */
@Controller
public class CuentaControlador {

    private final UsuarioServicio usuarioServicio;
    private final InmuebleServicio inmuebleServicio;
    private final SolicitudServicio solicitudServicio;
    private final FavoritoServicio favoritoServicio;

    public CuentaControlador(UsuarioServicio usuarioServicio, InmuebleServicio inmuebleServicio,
                             SolicitudServicio solicitudServicio, FavoritoServicio favoritoServicio) {
        this.usuarioServicio = usuarioServicio;
        this.inmuebleServicio = inmuebleServicio;
        this.solicitudServicio = solicitudServicio;
        this.favoritoServicio = favoritoServicio;
    }

    /* ---------------- Crear cuenta ---------------- */

    @GetMapping("/registro")
    public String registro(Model modelo) {
        modelo.addAttribute("usuario", new Usuario());
        return "cuenta/registro";
    }

    /** RF: registrarse como cliente. Al terminar inicia sesión automáticamente. */
    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult errores,
                            @RequestParam(defaultValue = "") String clave,
                            @RequestParam(defaultValue = "") String confirmarClave,
                            HttpServletRequest peticion, Model modelo, RedirectAttributes redireccion) {
        if (errores.hasErrors()) {
            return "cuenta/registro";
        }
        try {
            Usuario nuevo = usuarioServicio.registrar(usuario, clave, confirmarClave);
            iniciarSesion(peticion, nuevo);
            redireccion.addFlashAttribute("exito", "¡Bienvenido, " + nuevo.getNombre() + "! Su cuenta fue creada.");
            return "redirect:/mi-cuenta";
        } catch (ReglaNegocioException e) {
            modelo.addAttribute("errorNegocio", e.getMessage());
            return "cuenta/registro";
        }
    }

    /* ---------------- Ingresar / salir ---------------- */

    @GetMapping("/ingresar")
    public String formularioIngreso(@RequestParam(defaultValue = "/mi-cuenta") String volver, Model modelo) {
        modelo.addAttribute("volver", volver);
        return "cuenta/ingresar";
    }

    /** RF: iniciar sesión con correo y contraseña. */
    @PostMapping("/ingresar")
    public String ingresar(@RequestParam(defaultValue = "") String correo,
                           @RequestParam(defaultValue = "") String clave,
                           @RequestParam(defaultValue = "/mi-cuenta") String volver,
                           HttpServletRequest peticion, Model modelo, RedirectAttributes redireccion) {
        try {
            Usuario usuario = usuarioServicio.autenticar(correo, clave);
            iniciarSesion(peticion, usuario);
            redireccion.addFlashAttribute("exito", "Hola, " + usuario.getNombre() + ".");
            // Solo se permite volver a rutas internas para evitar redirecciones a otros sitios.
            boolean rutaInterna = volver.startsWith("/") && !volver.startsWith("//");
            if (usuario.getRol().equals("administrador") && volver.equals("/mi-cuenta")) {
                return "redirect:/admin";
            }
            return "redirect:" + (rutaInterna ? volver : "/mi-cuenta");
        } catch (ReglaNegocioException e) {
            modelo.addAttribute("errorNegocio", e.getMessage());
            modelo.addAttribute("correo", correo);
            modelo.addAttribute("volver", volver);
            return "cuenta/ingresar";
        }
    }

    @PostMapping("/salir")
    public String salir(HttpSession sesion, RedirectAttributes redireccion) {
        sesion.invalidate();
        redireccion.addFlashAttribute("exito", "Sesión cerrada.");
        return "redirect:/";
    }

    /* ---------------- Mi cuenta ---------------- */

    /** RF: ver mis inmuebles publicados, las solicitudes recibidas y las que envié. */
    @GetMapping("/mi-cuenta")
    public String miCuenta(@SessionAttribute(UsuarioSesion.ATRIBUTO) UsuarioSesion sesion, Model modelo) {
        modelo.addAttribute("usuario", usuarioServicio.buscarPorId(sesion.idUsuario()));
        modelo.addAttribute("misInmuebles", inmuebleServicio.listarPorPropietario(sesion.idUsuario()));
        modelo.addAttribute("recibidas", solicitudServicio.recibidasPor(sesion.idUsuario()));
        modelo.addAttribute("enviadas", solicitudServicio.enviadasPor(sesion.idUsuario()));
        return "cuenta/mi-cuenta";
    }

    /** RF: el propietario aprueba o rechaza una solicitud recibida. */
    @PostMapping("/mi-cuenta/solicitudes/{id}/responder")
    public String responderSolicitud(@PathVariable Integer id, @RequestParam String estado,
                                     @SessionAttribute(UsuarioSesion.ATRIBUTO) UsuarioSesion sesion,
                                     RedirectAttributes redireccion) {
        try {
            solicitudServicio.responder(id, estado, sesion.idUsuario(), false);
            redireccion.addFlashAttribute("exito", "Solicitud #" + id + " " + estado + ".");
        } catch (ReglaNegocioException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/mi-cuenta#recibidas";
    }

    /* ---------------- Favoritos ---------------- */

    @GetMapping("/favoritos")
    public String favoritos(@SessionAttribute(UsuarioSesion.ATRIBUTO) UsuarioSesion sesion, Model modelo) {
        modelo.addAttribute("inmuebles", favoritoServicio.listar(sesion.idUsuario()));
        return "cuenta/favoritos";
    }

    /** RF: guardar o quitar un inmueble de favoritos; vuelve a la página donde estaba. */
    @PostMapping("/favoritos/{idInmueble}")
    public String alternarFavorito(@PathVariable Integer idInmueble,
                                   @SessionAttribute(UsuarioSesion.ATRIBUTO) UsuarioSesion sesion,
                                   @RequestHeader(name = "Referer", required = false) String origen,
                                   RedirectAttributes redireccion) {
        boolean guardado = favoritoServicio.alternar(sesion.idUsuario(), idInmueble);
        redireccion.addFlashAttribute("exito", guardado ? "Inmueble guardado en favoritos." : "Inmueble quitado de favoritos.");
        String destino = "/favoritos";
        if (origen != null && origen.contains("/inmuebles/")) {
            destino = "/inmuebles/" + idInmueble;
        } else if (origen != null && origen.contains("/catalogo")) {
            destino = "/catalogo";
        }
        return "redirect:" + destino;
    }

    /** Guarda los datos básicos del usuario en una sesión nueva (evita fijación de sesión). */
    private void iniciarSesion(HttpServletRequest peticion, Usuario usuario) {
        HttpSession anterior = peticion.getSession(false);
        if (anterior != null) {
            anterior.invalidate();
        }
        peticion.getSession(true).setAttribute(UsuarioSesion.ATRIBUTO, UsuarioSesion.desde(usuario));
    }
}
