package ies.tetuan.gymbackend.dto;

import lombok.Data;

@Data
public class DetalleMuscularDto {
    private String grupoMuscular;
    private String categoria;
    private Integer puntuacionEspecifica;
}