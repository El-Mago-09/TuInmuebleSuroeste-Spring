package com.tuinmueble.modelo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Entidad JPA que representa la tabla "solicitudes":
 * un usuario interesado pide información o una visita de un inmueble.
 */
@Entity
@Table(name = "solicitudes")
public class Solicitud {

    public static final String[] ESTADOS = {"pendiente", "aprobada", "rechazada"};

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_solicitud")
    private Integer idSolicitud;

    @NotNull(message = "Debe seleccionar el usuario interesado.")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    @JsonIgnoreProperties({"correo", "telefono", "rol", "fechaRegistro"})
    private Usuario usuario;

    @NotNull(message = "Debe seleccionar el inmueble.")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_inmueble", nullable = false)
    @JsonIgnoreProperties({"usuario", "descripcion"})
    private Inmueble inmueble;

    @NotBlank(message = "El mensaje es obligatorio.")
    @Size(min = 10, max = 500, message = "El mensaje debe tener entre 10 y 500 caracteres.")
    @Column(columnDefinition = "TEXT")
    private String mensaje;

    @NotBlank(message = "El estado es obligatorio.")
    @Pattern(regexp = "^$|pendiente|aprobada|rechazada", message = "El estado no es válido.")
    @Column(nullable = false, length = 30)
    private String estado = "pendiente";

    @Column(name = "fecha_solicitud", updatable = false)
    private LocalDateTime fechaSolicitud;

    /** Asigna la fecha de la solicitud antes de insertarla. */
    @PrePersist
    void antesDeGuardar() {
        if (fechaSolicitud == null) {
            fechaSolicitud = LocalDateTime.now();
        }
    }

    public Integer getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(Integer idSolicitud) { this.idSolicitud = idSolicitud; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Inmueble getInmueble() { return inmueble; }
    public void setInmueble(Inmueble inmueble) { this.inmueble = inmueble; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }
}
