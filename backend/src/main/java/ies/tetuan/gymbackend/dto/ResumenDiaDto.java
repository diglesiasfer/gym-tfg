package ies.tetuan.gymbackend.dto;
import lombok.Data;
import java.util.List;

@Data
public class ResumenDiaDto {
    private String fecha;
    private String nombreRutina;
    private Double tonelajeTotal;
    private Integer totalSeries;
    private Integer duracionMinutos; // ¡NUEVO!
    private List<SetResumenDto> sets; // ¡NUEVO! Aquí va la lista de ejercicios de ese día
}