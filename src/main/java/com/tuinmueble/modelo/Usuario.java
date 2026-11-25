package com.tuinmueble.modelo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Entidad JPA que representa la tabla "usuarios".
 * Un usuario puede ser cliente (publica y solicita inmuebles) o administrador.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    /** Roles permitidos por la restricción chk_usuarios_rol de la base de datos. */
    public static final String[] ROLES = {"cliente", "administrador"};

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 100, message = "El nombre admite máximo 100 caracteres.")
    @Pattern(regexp = "^[\\p{L} ]*$", message = "El nombre solo puede tener letras y espacios.")
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio.")
    @Size(max = 100, message = "El apellido admite máximo 100 caracteres.")
    @Pattern(regexp = "^[\\p{L} ]*$", message = "El apellido solo puede tener letras y espacios.")
    @Column(nullable = false, length = 100)
    private String apellido;

    @NotBlank(message = "El correo es obligatorio.")
    // Además del formato básico, exige un dominio con extensión (ej. .com, .co): rechaza "ana@correo".
    @Email(regexp = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$", message = "El correo no tiene un formato válido.")
    @Size(max = 150, message = "El correo admite máximo 150 caracteres.")
    @Column(nullable = false, unique = true, length = 150)
    private String correo;

    @Pattern(regexp = "^$|^[0-9]{7,10}$", message = "El teléfono debe tener entre 7 y 10 dígitos, solo números.")
    @Column(length = 20)
    private String telefono;

    /** Se guarda cifrada con BCrypt; nunca se envía en la API. */
    @JsonIgnore
    @Column(nullable = false, length = 255)
    private String contrasena;

    @NotBlank(message = "El rol es obligatorio.")
    @Pattern(regexp = "^$|cliente|administrador", message = "El rol debe ser cliente o administrador.")
    @Column(nullable = false, length = 30)
    private String rol = "cliente";

    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro;

    /** Asigna la fecha de registro antes de insertar el usuario. */
    @PrePersist
    void antesDeGuardar() {
        if (fechaRegistro == null) {
            fechaRegistro = LocalDateTime.now();
        }
    }

    /** Nombre completo para mostrar en listas y selectores. */
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
