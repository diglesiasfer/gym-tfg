package ies.tetuan.gymbackend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "detalles_musculares_ia")
public class DetalleMuscularIA {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDetalle;

    // ¿A qué evaluación general pertenece este detalle?
    @ManyToOne
    @JoinColumn(name = "id_evaluacion", nullable = false)
    @JsonIgnore
    private EvaluacionIA evaluacion;

    private String grupoMuscular; // Ej: "Pectoral", "Dorsal", "Bíceps"

    @Enumerated(EnumType.STRING)
    private CategoriaMusculo categoria; // BRONCE, PLATA, ORO...

    private Integer puntuacionEspecifica; // Nota del 1 al 100 para este músculo en concreto
}