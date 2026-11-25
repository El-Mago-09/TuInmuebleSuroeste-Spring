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
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad JPA que representa la tabla "inmuebles".
 * Cada inmueble pertenece a un usuario (propietario).
 */
@Entity
@Table(name = "inmuebles")
public class Inmueble {

    /** Valores que ofrece la aplicación en los selectores del formulario. */
    public static final String[] TIPOS = {"casa", "apartamento", "finca", "terreno", "local"};
    public static final String[] OPERACIONES = {"venta", "arriendo"};
    public static final String[] ESTADOS = {"disponible", "reservado", "vendido", "arrendado"};

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_inmueble")
    private Integer idInmueble;

    /** Propietario del inmueble (llave foránea id_usuario). Lo asigna el servicio, no el formulario. */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    @JsonIgnoreProperties({"correo", "telefono", "rol", "fechaRegistro"})
    private Usuario usuario;

    @NotBlank(message = "El título es obligatorio.")
    @Size(min = 5, max = 150, message = "El título debe tener entre 5 y 150 caracteres.")
    @Column(nullable = false, length = 150)
    private String titulo;

    @Size(max = 1000, message = "La descripción admite máximo 1000 caracteres.")
    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @NotBlank(message = "El tipo es obligatorio.")
    @Pattern(regexp = "^$|casa|apartamento|finca|terreno|local", message = "El tipo no es válido.")
    @Column(nullable = false, length = 50)
    private String tipo;

    @NotBlank(message = "La operación es obligatoria.")
    @Pattern(regexp = "^$|venta|arriendo", message = "La operación debe ser venta o arriendo.")
    @Column(nullable = false, length = 30)
    private String operacion;

    @NotNull(message = "El precio es obligatorio y debe ser un número.")
    @DecimalMin(value = "1", message = "El precio debe ser mayor que cero.")
    @DecimalMax(value = "9999999999.99", message = "El precio supera el valor máximo permitido.")
    @Digits(integer = 10, fraction = 2, message = "El precio admite máximo 10 enteros y 2 decimales.")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Size(max = 200, message = "La dirección admite máximo 200 caracteres.")
    @Column(length = 200)
    private String direccion;

    @NotBlank(message = "El municipio es obligatorio.")
    @Size(max = 100, message = "El municipio admite máximo 100 caracteres.")
    @Pattern(regexp = "^[\\p{L} .-]*$", message = "El municipio solo puede tener letras.")
    @Column(nullable = false, length = 100)
    private String municipio;

    @NotBlank(message = "El estado es obligatorio.")
    @Pattern(regexp = "^$|disponible|reservado|vendido|arrendado", message = "El estado no es válido.")
    @Column(nullable = false, length = 30)
    private String estado = "disponible";

    /** Foto principal (columna agregada con sql/03_ajustes_spring.sql). */
    @Size(max = 300, message = "La URL de la foto admite máximo 300 caracteres.")
    @Pattern(regexp = "^$|^https://.+", message = "La foto debe ser una URL que empiece por https://")
    @Column(name = "imagen_url", length = 300)
    private String imagenUrl;

    @Column(name = "fecha_publicacion", updatable = false)
    private LocalDateTime fechaPublicacion;

    /** Asigna la fecha de publicación antes de insertar el inmueble. */
    @PrePersist
    void antesDeGuardar() {
        if (fechaPublicacion == null) {
            fechaPublicacion = LocalDateTime.now();
        }
    }

    public Integer getIdInmueble() { return idInmueble; }
    public void setIdInmueble(Integer idInmueble) { this.idInmueble = idInmueble; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getOperacion() { return operacion; }
    public void setOperacion(String operacion) { this.operacion = operacion; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getMunicipio() { return municipio; }
    public void setMunicipio(String municipio) { this.municipio = municipio; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
    public LocalDateTime getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDateTime fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }
}
