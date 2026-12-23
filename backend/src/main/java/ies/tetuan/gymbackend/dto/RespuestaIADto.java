package ies.tetuan.gymbackend.dto;

import lombok.Data;
import java.util.List;

@Data
public class RespuestaIADto {
    private Integer puntuacionGlobal;
    private Boolean esNatural;
    private Double ffmi;
    private List<DetalleMuscularDto> detalles;
    private String imagenAnotadaBase64;
}