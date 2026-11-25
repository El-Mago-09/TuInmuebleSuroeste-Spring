package com.tuinmueble.api;

import com.tuinmueble.config.UsuarioSesion;
import com.tuinmueble.modelo.Inmueble;
import com.tuinmueble.servicio.FavoritoServicio;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * Servicio de favoritos del usuario en sesión (JSON).
 *
 * GET  /api/favoritos                lista los inmuebles guardados
 * POST /api/favoritos/{idInmueble}   guarda o quita (alterna) un inmueble
 */
@RestController
@RequestMapping("/api/favoritos")
public class FavoritoApi {

    private final FavoritoServicio favoritoServicio;

    public FavoritoApi(FavoritoServicio favoritoServicio) {
        this.favoritoServicio = favoritoServicio;
    }

    @GetMapping
    public List<Inmueble> listar(@SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                                 UsuarioSesion sesion) {
        return favoritoServicio.listar(SesionApi.exigir(sesion).idUsuario());
    }

    @PostMapping("/{idInmueble}")
    public Map<String, Object> alternar(@PathVariable Integer idInmueble,
                                        @SessionAttribute(name = UsuarioSesion.ATRIBUTO, required = false)
                                        UsuarioSesion sesion) {
        boolean guardado = favoritoServicio.alternar(SesionApi.exigir(sesion).idUsuario(), idInmueble);
        return Map.of("idInmueble", idInmueble, "favorito", guardado,
                "mensaje", guardado ? "Inmueble guardado en favoritos." : "Inmueble quitado de favoritos.");
    }
}
