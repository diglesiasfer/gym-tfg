package ies.tetuan.gymbackend.dto;

import lombok.Data;
import java.util.List;

@Data
public class WgerResponseDto {
    private String next; // ¡CLAVE PARA EL BUCLE!
    private List<WgerExerciseDto> results;

    public String getNext() { return next; }
    public void setNext(String next) { this.next = next; }
    public List<WgerExerciseDto> getResults() { return results; }
    public void setResults(List<WgerExerciseDto> results) { this.results = results; }
}