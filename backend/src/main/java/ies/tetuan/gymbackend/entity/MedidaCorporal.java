package ies.tetuan.gymbackend.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "medidas_corporales")
public class MedidaCorporal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMedida;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    @JsonIgnore // Para que al devolver el JSON a Flutter no se haga un bucle infinito
    private Usuario usuario;

    private String zona; // Ej: "Pecho", "Bíceps", "Cintura", "Muslo", "Gemelo"

    private Double medidaCm; // Los centímetros

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fecha = LocalDateTime.now();
}