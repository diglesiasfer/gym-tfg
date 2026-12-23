package ies.tetuan.gymbackend.dto;

import lombok.Data;

@Data
public class MensajeChatDto {
    private Long emisorId;
    private Long receptorId;
    private String contenido;
}