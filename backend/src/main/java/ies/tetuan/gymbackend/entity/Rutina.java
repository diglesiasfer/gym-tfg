package ies.tetuan.gymbackend.entity;

import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "rutinas")
public class Rutina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idRutina;

    private String nombre; // Ej: "Fuerza 5x5", "Día 1: Pecho pesado"

    private String objetivo; // Ej: "Hipertrofia", "Pérdida de peso"

    // 👇 NUEVO: El icono o emoji de la rutina que configuramos en Flutter
    private String icono;

    // Relación: Muchos a Uno. (Muchas rutinas pueden ser creadas por 1 solo usuario)
    @JsonIncludeProperties({"idUsuario", "nombre", "rol", "fotoPerfilUrl"})
    @ManyToOne
    @JoinColumn(name = "id_usuario_creador", nullable = false)
    private Usuario creador;

    // 👇 NUEVO: Saber a qué cliente se la ha mandado el entrenador (Puede ser null si es una plantilla general)
    @JsonIncludeProperties({"idUsuario", "nombre", "rol", "fotoPerfilUrl"})
    @ManyToOne
    @JoinColumn(name = "id_cliente_asignado")
    private Usuario clienteAsignado;

    // Relación Muchos a Muchos con Ejercicios
    @ManyToMany
    @JoinTable(
            name = "rutina_ejercicio", // Nombre de la tabla intermedia
            joinColumns = @JoinColumn(name = "id_rutina"),
            inverseJoinColumns = @JoinColumn(name = "id_ejercicio")
    )
    private java.util.List<Ejercicio> ejercicios;
    // 👇 NUEVO: Para el borrado lógico (Papelera)
    private Boolean archivada = false;
    // 👇 NUEVO: Ayuda a Flutter a saber si es plantilla maestra o clon asignado
    @Transient
    public Boolean getEsDelEntrenador() {
        return this.clienteAsignado != null;
    }

    @Transient
    public Long getIdClienteAsignado() {
        return this.clienteAsignado != null ? this.clienteAsignado.getIdUsuario() : null;
    }
}