package ies.tetuan.gymbackend.controller;

import ies.tetuan.gymbackend.entity.HistorialEntrenamiento;
import ies.tetuan.gymbackend.repository.HistorialEntrenamientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/historial")
public class HistorialEntrenamientoController {

    @Autowired
    private HistorialEntrenamientoRepository historialRepository;

    @GetMapping
    public List<HistorialEntrenamiento> obtenerHistoriales() {
        return historialRepository.findAll();
    }

    @PostMapping
    public HistorialEntrenamiento guardarEntrenamiento(@RequestBody HistorialEntrenamiento historial) {
        return historialRepository.save(historial);
    }
}