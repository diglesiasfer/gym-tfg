package ies.tetuan.gymbackend.entity;

import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "publicaciones_sociales")
public class PublicacionSocial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPublicacion;

    // ¿Quién sube la foto?
    @JsonIncludeProperties({"idUsuario", "nombre", "rol", "fotoPerfilUrl"})
    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    // Opcional: Si quieren compartir su resultado de la IA, conectamos la publicación con la evaluación
    @ManyToOne
    @JoinColumn(name = "id_evaluacion")
    private EvaluacionIA evaluacion;

    private String textoCaption; // El texto del post

    private String urlImagen; // La foto que suben (si no es de la IA)

    private Integer likesCount = 0; // Empieza con 0 likes

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fechaPublicacion = LocalDateTime.now();
}