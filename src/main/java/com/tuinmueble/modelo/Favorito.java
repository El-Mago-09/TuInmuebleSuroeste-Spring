package com.tuinmueble.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

/**
 * Entidad JPA de la tabla "favoritos": inmuebles que un usuario guarda para ver después.
 * La pareja (usuario, inmueble) no se puede repetir.
 */
@Entity
@Table(name = "favoritos",
       uniqueConstraints = @UniqueConstraint(name = "uq_favorito_usuario_inmueble",
                                             columnNames = {"id_usuario", "id_inmueble"}))
public class Favorito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_favorito")
    private Integer idFavorito;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_inmueble", nullable = false)
    private Inmueble inmueble;

    @Column(name = "fecha_agregado", updatable = false)
    private LocalDateTime fechaAgregado;

    /** Constructor vacío que exige JPA. */
    protected Favorito() {
    }

    public Favorito(Usuario usuario, Inmueble inmueble) {
        this.usuario = usuario;
        this.inmueble = inmueble;
    }

    @PrePersist
    void antesDeGuardar() {
        fechaAgregado = LocalDateTime.now();
    }

    public Integer getIdFavorito() { return idFavorito; }
    public Usuario getUsuario() { return usuario; }
    public Inmueble getInmueble() { return inmueble; }
    public LocalDateTime getFechaAgregado() { return fechaAgregado; }
}
