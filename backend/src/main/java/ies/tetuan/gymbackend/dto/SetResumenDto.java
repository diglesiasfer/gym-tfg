package ies.tetuan.gymbackend.dto;
import lombok.Data;

@Data
public class SetResumenDto {
    private String nombreEjercicio;
    private String grupoMuscular;
    private Double pesoKg;
    private Integer repeticiones;
}