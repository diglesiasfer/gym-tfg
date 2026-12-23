package ies.tetuan.gymbackend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "logros_catalogo")
public class LogroCatalogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idLogro;

    private String nombre; // Ej: "Levanta tu peso en Press Banca"

    private String descripcion;

    private String iconoUrl; // La imagen de la medalla

    @Enumerated(EnumType.STRING)
    private CategoriaDificultad dificultad;
}