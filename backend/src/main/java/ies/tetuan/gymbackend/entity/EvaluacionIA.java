package ies.tetuan.gymbackend.entity;

import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "evaluaciones_ia")
public class EvaluacionIA {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEvaluacion;

    @JsonIncludeProperties({"idUsuario", "nombre", "rol", "fotoPerfilUrl"})
    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    private String fotoUrl;

    private Integer puntuacionGlobal;

    private Boolean esNatural;

    // 👇 SOLUCIÓN: El nombre correcto es fechaEvaluacion
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fechaEvaluacion = LocalDateTime.now();

    @OneToMany(mappedBy = "evaluacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleMuscularIA> detalles;
}