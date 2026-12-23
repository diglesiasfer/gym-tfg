package ies.tetuan.gymbackend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "ejercicios")
public class Ejercicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEjercicio;

    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    private String grupoMuscular; // Ej: "Pectoral", "Cuádriceps"

    private String urlMedia; // Aquí guardaremos el enlace al GIF/Video de la API
    // ... tus campos anteriores (id, nombre, descripcion, grupoMuscular, urlMedia) ...

    @Column(name = "equipamiento")
    private String equipamiento;

    @Column(name = "nivel")
    private String nivel;

    @Column(name = "mecanica")
    private String mecanica;

    @Column(name = "fuerza")
    private String fuerza;

    @Column(name = "categoria")
    private String categoria;

    @Column(name = "musculos_secundarios")
    private String musculosSecundarios;

    public String getMusculosSecundarios() {
        return musculosSecundarios;
    }

    public void setMusculosSecundarios(String musculosSecundarios) {
        this.musculosSecundarios = musculosSecundarios;
    }

    public Long getIdEjercicio() {
        return idEjercicio;
    }

    public void setIdEjercicio(Long idEjercicio) {
        this.idEjercicio = idEjercicio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getGrupoMuscular() {
        return grupoMuscular;
    }

    public void setGrupoMuscular(String grupoMuscular) {
        this.grupoMuscular = grupoMuscular;
    }

    public String getUrlMedia() {
        return urlMedia;
    }

    public void setUrlMedia(String urlMedia) {
        this.urlMedia = urlMedia;
    }

    public String getEquipamiento() {
        return equipamiento;
    }

    public void setEquipamiento(String equipamiento) {
        this.equipamiento = equipamiento;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }

    public String getMecanica() {
        return mecanica;
    }

    public void setMecanica(String mecanica) {
        this.mecanica = mecanica;
    }

    public String getFuerza() {
        return fuerza;
    }

    public void setFuerza(String fuerza) {
        this.fuerza = fuerza;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

}