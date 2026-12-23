package ies.tetuan.gymbackend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "sets_realizados")
public class SetRealizado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSet;

    // Relación: Muchos sets pertenecen a un solo ejercicio (Ej: Press Banca)
    @ManyToOne
    @JoinColumn(name = "id_ejercicio", nullable = false)
    private Ejercicio ejercicio;

    // (La relación con el Historial la pondremos enseguida)

    // Tus requisitos estrella para el TFG:
    private Double pesoKg;

    private Integer repeticiones;

    private Integer rir; // Reps in Reserve (0 a 5)

    private Integer rpe; // Rate of Perceived Exertion (1 a 10)
}