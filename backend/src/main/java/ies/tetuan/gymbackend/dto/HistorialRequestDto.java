package ies.tetuan.gymbackend.dto;
import lombok.Data;

import java.util.List;
@Data
public class HistorialRequestDto {
    private List<SetRequestDto> sets;

    public List<SetRequestDto> getSets() { return sets; }
    public void setSets(List<SetRequestDto> sets) { this.sets = sets; }
    // Añade esto y sus getters/setters:
    private Integer duracionMinutos;
    public Integer getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(Integer duracionMinutos) { this.duracionMinutos = duracionMinutos; }
}