package ies.tetuan.gymbackend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // <-- NUEVO IMPORT
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true) // <-- LA MAGIA ESTÁ AQUÍ
public class FreeExerciseDto {
    private String name;
    private List<String> instructions;
    private List<String> primaryMuscles;
    private List<String> images;
    private String equipment;
    private String level;
    private String mechanic;
    private String force;
    private String category;
    // Añade esto debajo de tus otras variables:
    private List<String> secondaryMuscles;

    // Y añade sus Getters y Setters:
    public List<String> getSecondaryMuscles() { return secondaryMuscles; }
    public void setSecondaryMuscles(List<String> secondaryMuscles) { this.secondaryMuscles = secondaryMuscles; }

    // --- GETTERS Y SETTERS ---
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getInstructions() { return instructions; }
    public void setInstructions(List<String> instructions) { this.instructions = instructions; }

    public List<String> getPrimaryMuscles() { return primaryMuscles; }
    public void setPrimaryMuscles(List<String> primaryMuscles) { this.primaryMuscles = primaryMuscles; }

    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }

    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) { this.equipment = equipment; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getMechanic() { return mechanic; }
    public void setMechanic(String mechanic) { this.mechanic = mechanic; }

    public String getForce() { return force; }
    public void setForce(String force) { this.force = force; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}