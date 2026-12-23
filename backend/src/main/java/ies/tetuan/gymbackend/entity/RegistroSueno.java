package ies.tetuan.gymbackend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "registros_sueno")
public class RegistroSueno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long usuarioId;
    private LocalDate fecha;
    private String horaInicio;
    private String horaFin;
    private Double horasDormidas;
    private String objetivo; // "musculo", "perdida_peso", "mantenimiento"
}