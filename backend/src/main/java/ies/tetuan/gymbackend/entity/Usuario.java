package ies.tetuan.gymbackend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data // Magia de Lombok: crea los getters, setters y constructores invisibles
@Entity // Le dice a Spring: "¡Oye, conviérteme en una tabla de MySQL!"
@Table(name = "usuarios") // El nombre que tendrá la tabla en la BD
public class Usuario {

    @Id // Esta es la Clave Primaria (Primary Key)
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Autoincremental (1, 2, 3...)
    private Long idUsuario;

    private String nombre;

    @Column(unique = true, nullable = false) // El email no puede estar repetido ni vacío
    private String email;

    @JsonIgnore // Nunca sale en una respuesta ni se acepta desde fuera
    private String passwordHash;

    @Enumerated(EnumType.STRING) // Guarda el texto "CLIENTE" en MySQL, no un número raro
    private Rol rol;

    @Enumerated(EnumType.STRING)
    private EstadoPago estadoPago;

    private Integer rachaActualDias = 0; // Por defecto empiezan con 0 días de racha

    private LocalDateTime fechaUltimoAcceso;

    // 👇 LA NOVEDAD: El entrenador asignado (Relación de la tabla consigo misma)
    // Puede ser null si el cliente es "Free" y entrena por su cuenta
    // 👇 AÑADE ESTA ETIQUETA PARA EVITAR EL BUCLE INFINITO AL CREAR EL JSON
    @JsonIncludeProperties({"idUsuario", "nombre"})
    @ManyToOne
    @JoinColumn(name = "id_entrenador_asignado")
    private Usuario entrenadorAsignado;
    private Double peso;
    private Double altura;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaNacimiento;
    private String fotoPerfilUrl; // Aquí guardaremos la ruta de la imagen

    @Column(columnDefinition = "boolean default false")
    private Boolean ocultoEnRanking = false;

    @Column(columnDefinition = "boolean default true")
    private Boolean notificacionesPush = true;
    // En tu clase Usuario
    @Enumerated(EnumType.STRING)
    private Genero genero; // Crea un Enum Genero { HOMBRE, MUJER, OTRO }
    // 👇 NUEVO: Evita que Flutter monte un bucle infinito buscando el nombre del coach
    @Transient
    public Boolean getTieneEntrenador() {
        return this.entrenadorAsignado != null;
    }

    @Transient
    public String getNombreEntrenador() {
        return this.entrenadorAsignado != null ? this.entrenadorAsignado.getNombre() : null;
    }
    // 👇 NUEVOS CAMPOS PARA EL CURRÍCULUM DEL ENTRENADOR
    private String especialidad; // Ej: "Hipertrofia", "Powerlifting"

    @Column(columnDefinition = "TEXT")
    private String biografia;

    @Column(name = "objetivo_calorias")
    private Double objetivoCalorias;

    public Double getObjetivoCalorias() { return objetivoCalorias; }
    public void setObjetivoCalorias(Double objetivoCalorias) { this.objetivoCalorias = objetivoCalorias; }
}