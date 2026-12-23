package ies.tetuan.gymbackend.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "clases_grupales")
public class ClaseGrupal {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idClase;

    private String nombre;
    private String categoria;
    private String entrenador;
    private String sala;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fechaHora;
    private Integer ocupadas = 0;
    private Integer totales = 20;
    private String colorHex;
    private String imagenUrl;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    // 👇 LA MAGIA: TABLA INTERMEDIA PARA GUARDAR A LOS ASISTENTES
    @ManyToMany
    @JoinTable(
            name = "clase_usuario_reserva",
            joinColumns = @JoinColumn(name = "id_clase"),
            inverseJoinColumns = @JoinColumn(name = "id_usuario")
    )
    @JsonIgnore // Evita bucles infinitos al crear el JSON
    private List<Usuario> asistentes = new ArrayList<>();
}