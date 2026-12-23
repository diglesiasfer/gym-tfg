package ies.tetuan.gymbackend.controller;

import ies.tetuan.gymbackend.entity.ClaseGrupal;
import ies.tetuan.gymbackend.entity.Usuario;
import ies.tetuan.gymbackend.repository.ClaseGrupalRepository;
import ies.tetuan.gymbackend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clases")
public class ClaseGrupalController {

    @Autowired private ClaseGrupalRepository claseRepo;
    @Autowired private UsuarioRepository usuarioRepo;

    // 1. OBTENER CLASES (Calcula el aforo real y si yo estoy apuntado)
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> obtenerClases(Authentication auth) {
        Usuario yo = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
        List<ClaseGrupal> clases = claseRepo.findAll();
        List<Map<String, Object>> respuesta = new ArrayList<>();

        for (ClaseGrupal c : clases) {
            Map<String, Object> mapa = new HashMap<>();
            mapa.put("idClase", c.getIdClase());
            mapa.put("nombre", c.getNombre());
            mapa.put("categoria", c.getCategoria());
            mapa.put("entrenador", c.getEntrenador());
            mapa.put("sala", c.getSala());
            mapa.put("fechaHora", c.getFechaHora().toString());
            mapa.put("totales", c.getTotales());
            mapa.put("colorHex", c.getColorHex());
            mapa.put("imagenUrl", c.getImagenUrl());
            mapa.put("descripcion", c.getDescripcion());

            // 👇 CALCULAMOS LOS DATOS DINÁMICOS
            int asistentesReales = c.getAsistentes().size();
            mapa.put("ocupadas", asistentesReales); // Reemplaza el número falso por el real

            boolean estoyApuntado = c.getAsistentes().stream().anyMatch(u -> u.getIdUsuario().equals(yo.getIdUsuario()));
            mapa.put("reservadaPorMi", estoyApuntado);

            respuesta.add(mapa);
        }
        return ResponseEntity.ok(respuesta);
    }

    // 2. RESERVAR PLAZA
    @PostMapping("/{id}/reservar")
    public ResponseEntity<?> reservarClase(@PathVariable Long id, Authentication auth) {
        Usuario yo = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
        ClaseGrupal clase = claseRepo.findById(id).orElseThrow();

        if (clase.getAsistentes().size() >= clase.getTotales()) {
            return ResponseEntity.badRequest().body("La clase está llena");
        }

        if (!clase.getAsistentes().contains(yo)) {
            clase.getAsistentes().add(yo);
            clase.setOcupadas(clase.getAsistentes().size());
            claseRepo.save(clase);
        }
        return ResponseEntity.ok().build();
    }

    // 3. CANCELAR RESERVA
    @DeleteMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelarReserva(@PathVariable Long id, Authentication auth) {
        Usuario yo = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
        ClaseGrupal clase = claseRepo.findById(id).orElseThrow();

        clase.getAsistentes().removeIf(u -> u.getIdUsuario().equals(yo.getIdUsuario()));
        clase.setOcupadas(clase.getAsistentes().size());
        claseRepo.save(clase);

        return ResponseEntity.ok().build();
    }
    // 👇 NUEVOS ENDPOINTS PARA GESTIÓN DE CLASES (STAFF)
    @PostMapping("/staff/crear")
    public ResponseEntity<?> crearClaseStaff(@RequestBody ClaseGrupal clase) {
        clase.setIdClase(null);
        clase.setOcupadas(0); // Se calcula con las reservas
        return ResponseEntity.ok(claseRepo.save(clase));
    }

    @DeleteMapping("/staff/{id}/eliminar")
    public ResponseEntity<?> eliminarClaseStaff(@PathVariable Long id) {
        claseRepo.deleteById(id);
        return ResponseEntity.ok().build();
    }
}