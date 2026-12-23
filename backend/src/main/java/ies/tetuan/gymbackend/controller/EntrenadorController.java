package ies.tetuan.gymbackend.controller;

import ies.tetuan.gymbackend.security.AccesoService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
import ies.tetuan.gymbackend.entity.*;
import ies.tetuan.gymbackend.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coach")
public class EntrenadorController {
    private final UsuarioRepository usuarioRepo;
    private final MedidaCorporalRepository medidaRepo;
    private final HistorialEntrenamientoRepository historialRepo;
    private final LogroDesbloqueadoRepository logrosRepo;
    private final RutinaRepository rutinaRepo;
    private final AccesoService acceso;

    public EntrenadorController(UsuarioRepository usuarioRepo, MedidaCorporalRepository medidaRepo, HistorialEntrenamientoRepository historialRepo, LogroDesbloqueadoRepository logrosRepo, RutinaRepository rutinaRepo, AccesoService acceso) {
        this.usuarioRepo = usuarioRepo;
        this.medidaRepo = medidaRepo;
        this.historialRepo = historialRepo;
        this.logrosRepo = logrosRepo;
        this.rutinaRepo = rutinaRepo;
        this.acceso = acceso;
    }

    private Rutina rutina(Long id) {
        return rutinaRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/cliente/{id}/medidas")
    public ResponseEntity<?> getMedidas(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(medidaRepo.findByUsuarioOrderByFechaAsc(acceso.clienteDe(id, auth)));
    }

    @GetMapping("/cliente/{id}/entrenamientos/resumen")
    public ResponseEntity<?> getResumen(@PathVariable Long id, Authentication auth) {
        List<HistorialEntrenamiento> historial = historialRepo.findByClienteOrderByFechaDesc(acceso.clienteDe(id, auth));
        List<Map<String, Object>> resumen = new ArrayList<>();
        for (HistorialEntrenamiento h : historial) {
            Map<String, Object> map = new HashMap<>();
            map.put("fecha", h.getFecha().toString());
            map.put("nombreRutina", h.getRutina() != null ? h.getRutina().getNombre() : "Libre");
            map.put("duracionMinutos", h.getDuracionMinutos());
            map.put("totalSeries", h.getSetsRealizados().size());
            map.put("tonelajeTotal", h.getSetsRealizados().stream().mapToDouble(s -> (s.getPesoKg() != null ? s.getPesoKg() : 0) * (s.getRepeticiones() != null ? s.getRepeticiones() : 0)).sum());
            List<Map<String, Object>> sets = new ArrayList<>();
            for (SetRealizado s : h.getSetsRealizados()) {
                Map<String, Object> smap = new HashMap<>();
                if (s.getEjercicio() != null) {
                    smap.put("nombreEjercicio", s.getEjercicio().getNombre());
                    smap.put("grupoMuscular", s.getEjercicio().getGrupoMuscular());
                }
                smap.put("pesoKg", s.getPesoKg());
                smap.put("repeticiones", s.getRepeticiones());
                sets.add(smap);
            }
            map.put("sets", sets);
            resumen.add(map);
        }
        return ResponseEntity.ok(resumen);
    }

    @GetMapping("/cliente/{id}/logros")
    public ResponseEntity<?> getLogros(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(logrosRepo.findByUsuario(acceso.clienteDe(id, auth)));
    }

    // 1. OBTENER TODAS LAS RUTINAS (Las suyas y las que le asigné yo)
    @GetMapping("/cliente/{id}/rutinas")
    public ResponseEntity<?> getRutinas(@PathVariable Long id, Authentication auth) {
        acceso.clienteDe(id, auth);
        List<Rutina> rutinasDelCliente = rutinaRepo.findAll().stream()
                .filter(r ->
                        // Opcion A: Creadas por el propio cliente
                        (r.getCreador().getIdUsuario().equals(id) && r.getClienteAsignado() == null) ||
                                // Opcion B: Asignadas al cliente por un entrenador
                                (r.getClienteAsignado() != null && r.getClienteAsignado().getIdUsuario().equals(id))
                )
                .toList();
        return ResponseEntity.ok(rutinasDelCliente);
    }

    // 2. NUEVO: IMPORTAR RUTINA DEL CLIENTE A MI BIBLIOTECA
    @PostMapping("/importar-rutina/{idRutina}")
    public ResponseEntity<?> importarRutina(@PathVariable Long idRutina, Authentication auth) {
        Usuario yoCoach = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
        Rutina original = rutina(idRutina);
        acceso.exigir(acceso.puedeCopiar(original, yoCoach));

        Rutina clon = new Rutina();
        clon.setNombre(original.getNombre() + " (Copia)");
        clon.setIcono(original.getIcono());
        clon.setObjetivo(original.getObjetivo());
        clon.setCreador(yoCoach); // Ahora el creador soy yo (El Entrenador)
        clon.setClienteAsignado(null); // No está asignada a nadie, es plantilla maestra
        clon.setArchivada(false);
        clon.setEjercicios(new java.util.ArrayList<>(original.getEjercicios()));

        rutinaRepo.save(clon);
        return ResponseEntity.ok(clon);
    }

    // 👇 LA MAGIA: ASIGNAR UNA RUTINA
    @PostMapping("/cliente/{id}/asignar-rutina/{idRutina}")
    public ResponseEntity<?> asignarRutina(@PathVariable Long id, @PathVariable Long idRutina, Authentication auth) {
        Usuario cliente = acceso.clienteDe(id, auth);
        Rutina rutinaOriginal = rutina(idRutina);
        acceso.exigir(acceso.esMio(rutinaOriginal.getCreador().getIdUsuario(), acceso.actual(auth)));

        Rutina clon = new Rutina();
        clon.setNombre(rutinaOriginal.getNombre());
        clon.setIcono(rutinaOriginal.getIcono());
        clon.setObjetivo(rutinaOriginal.getObjetivo());
        clon.setCreador(rutinaOriginal.getCreador()); // The original creator
        clon.setClienteAsignado(cliente); // CORRECTED: Set the whole object
        clon.setArchivada(false);
        clon.setEjercicios(new ArrayList<>(rutinaOriginal.getEjercicios()));

        rutinaRepo.save(clon);
        return ResponseEntity.ok(clon);
    }
}