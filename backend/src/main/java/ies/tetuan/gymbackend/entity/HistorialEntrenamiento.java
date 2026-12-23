package ies.tetuan.gymbackend.entity;

import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Entity
@Table(name = "historial_entrenamiento")
public class HistorialEntrenamiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idHistorial;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fecha;
    // ¿Quién entrenó?
    @JsonIncludeProperties({"idUsuario", "nombre", "rol", "fotoPerfilUrl"})
    @ManyToOne
    @JoinColumn(name = "id_cliente", nullable = false)
    private Usuario cliente;

    // ¿Qué rutina siguió? (Puede ser nulo si ese día entrenó por libre)
    @ManyToOne
    @JoinColumn(name = "id_rutina")
    private Rutina rutina;

    // Aquí está la magia: Un historial tiene una lista de Sets por dentro.
    // El "CascadeType.ALL" significa que si borramos el historial, se borran sus series.
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "id_historial", nullable = false) // Conecta con la tabla sets_realizados
    private List<SetRealizado> setsRealizados;
    // Añade esto debajo de "private Rutina rutina;"
    private Integer duracionMinutos = 0;
}