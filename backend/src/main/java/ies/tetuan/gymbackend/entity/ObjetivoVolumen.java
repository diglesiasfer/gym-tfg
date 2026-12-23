package ies.tetuan.gymbackend.entity;

import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "objetivos_volumen")
public class ObjetivoVolumen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idObjetivo;

    @JsonIncludeProperties({"idUsuario", "nombre", "rol", "fotoPerfilUrl"})
    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    private String musculo;
    private Integer seriesObjetivo;
    // ... debajo de seriesObjetivo
    @Column(name = "fijado_por_coach")
    private Boolean fijadoPorCoach = false;
}