package ies.tetuan.gymbackend.dto;

import java.util.List;

public class RutinaRequestDto {
    private String nombre;
    private List<Long> ejerciciosIds;
    private String icono;


    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public List<Long> getEjerciciosIds() { return ejerciciosIds; }
    public void setEjerciciosIds(List<Long> ejerciciosIds) { this.ejerciciosIds = ejerciciosIds; }

    public String getIcono() { return icono; }
    public void setIcono(String icono) { this.icono = icono; }

}