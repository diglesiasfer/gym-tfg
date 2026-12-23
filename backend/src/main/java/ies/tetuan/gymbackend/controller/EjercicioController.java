package ies.tetuan.gymbackend.controller;

import ies.tetuan.gymbackend.entity.Ejercicio;
import ies.tetuan.gymbackend.repository.EjercicioRepository;
import ies.tetuan.gymbackend.service.EjercicioSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ejercicios")
public class EjercicioController {

    @Autowired
    private EjercicioRepository ejercicioRepository;

    @Autowired
    private EjercicioSyncService syncService; // <-- INYECTAMOS EL ASPIRADOR

    @GetMapping
    public List<Ejercicio> obtenerEjercicios() {
        return ejercicioRepository.findAll();
    }

    @PostMapping
    public Ejercicio crearEjercicio(@RequestBody Ejercicio ejercicio) {
        return ejercicioRepository.save(ejercicio);
    }

    @PostMapping("/sincronizar")
    public String sincronizar() {
        // Llamamos al nuevo método de GitHub
        int cantidad = syncService.sincronizarDesdeGitHub();
        return "¡Éxito! Se han descargado y guardado " + cantidad + " ejercicios reales en la base de datos.";
    }
}