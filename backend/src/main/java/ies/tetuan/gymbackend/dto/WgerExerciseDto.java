package ies.tetuan.gymbackend.dto;

import lombok.Data;
import java.util.List;


@Data
public class WgerExerciseDto {
    private String name;
    private String description;
    private WgerCategoryDto category;
    private List<WgerImageDto> images; // ¡AÑADIMOS ESTO PARA LAS FOTOS!

    // Añade los Getters y Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public WgerCategoryDto getCategory() { return category; }
    public void setCategory(WgerCategoryDto category) { this.category = category; }
    public List<WgerImageDto> getImages() { return images; }
    public void setImages(List<WgerImageDto> images) { this.images = images; }
}