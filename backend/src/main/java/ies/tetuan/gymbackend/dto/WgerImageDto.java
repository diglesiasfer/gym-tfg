package ies.tetuan.gymbackend.dto;

import lombok.Data;

@Data
public class WgerImageDto {
    private String image; // Wger llama "image" al campo que tiene la URL de la foto

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
}