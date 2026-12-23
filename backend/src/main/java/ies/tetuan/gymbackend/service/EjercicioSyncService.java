package ies.tetuan.gymbackend.service;

import com.fasterxml.jackson.databind.ObjectMapper; // <-- LA HERRAMIENTA DE TRADUCCIÓN
import ies.tetuan.gymbackend.dto.FreeExerciseDto;
import ies.tetuan.gymbackend.entity.Ejercicio;
import ies.tetuan.gymbackend.repository.EjercicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class EjercicioSyncService {

    @Autowired
    private EjercicioRepository ejercicioRepository;

    public int sincronizarDesdeGitHub() {
        RestTemplate restTemplate = new RestTemplate();
        String jsonUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/dist/exercises.json";
        String imageBaseUrl = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/";

        System.out.println("Descargando base de datos desde GitHub...");
        int contador = 0;

        try {
            // 1. Descargamos la respuesta como un TEXTO PLANO gigante (Así Spring no se queja)
            String jsonResponse = restTemplate.getForObject(jsonUrl, String.class);

            // 2. Usamos Jackson (ObjectMapper) para traducir ese texto a nuestra lista de DTOs
            ObjectMapper mapper = new ObjectMapper();
            FreeExerciseDto[] ejercicios = mapper.readValue(jsonResponse, FreeExerciseDto[].class);

            if (ejercicios != null) {
                for (FreeExerciseDto dto : ejercicios) {
                    Ejercicio nuevoEjercicio = new Ejercicio();

                    // Textos
                    nuevoEjercicio.setNombre(dto.getName() != null ? dto.getName() : "Unknown");

                    if (dto.getInstructions() != null && !dto.getInstructions().isEmpty()) {
                        nuevoEjercicio.setDescripcion(String.join(" ", dto.getInstructions()));
                    } else {
                        nuevoEjercicio.setDescripcion("No description available.");
                    }

                    // Músculo Principal
                    if (dto.getPrimaryMuscles() != null && !dto.getPrimaryMuscles().isEmpty()) {
                        String musculo = dto.getPrimaryMuscles().get(0);
                        nuevoEjercicio.setGrupoMuscular(musculo.substring(0, 1).toUpperCase() + musculo.substring(1));
                    } else {
                        nuevoEjercicio.setGrupoMuscular("General");
                    }
                    if (dto.getSecondaryMuscles() != null && !dto.getSecondaryMuscles().isEmpty()) {
                        // Unimos la lista con comas (ej: "forearms, triceps")
                        String secundarios = String.join(", ", dto.getSecondaryMuscles());
                        nuevoEjercicio.setMusculosSecundarios(secundarios);
                    } else {
                        nuevoEjercicio.setMusculosSecundarios(""); // Si no tiene, lo dejamos vacío
                    }

                    // Los nuevos filtros
                    nuevoEjercicio.setEquipamiento(dto.getEquipment() != null ? dto.getEquipment() : "Bodyweight");
                    nuevoEjercicio.setNivel(dto.getLevel() != null ? dto.getLevel() : "Beginner");
                    nuevoEjercicio.setMecanica(dto.getMechanic() != null ? dto.getMechanic() : "Compound");
                    nuevoEjercicio.setFuerza(dto.getForce() != null ? dto.getForce() : "Push");
                    nuevoEjercicio.setCategoria(dto.getCategory() != null ? dto.getCategory() : "Strength");

                    // Fotos
                    if (dto.getImages() != null && !dto.getImages().isEmpty()) {
                        nuevoEjercicio.setUrlMedia(imageBaseUrl + dto.getImages().get(0));
                    } else {
                        nuevoEjercicio.setUrlMedia("");
                    }

                    ejercicioRepository.save(nuevoEjercicio);
                    contador++;
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Error al procesar el JSON: " + e.getMessage());
        }

        System.out.println("✅ ¡Sincronización completada! Se guardaron: " + contador + " ejercicios.");
        return contador;
    }
}