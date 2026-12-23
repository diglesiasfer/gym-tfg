package ies.tetuan.gymbackend.controller;

import ies.tetuan.gymbackend.dto.RutinaRequestDto;
import ies.tetuan.gymbackend.entity.Ejercicio;
import ies.tetuan.gymbackend.entity.Rutina;
import ies.tetuan.gymbackend.entity.Usuario;
import ies.tetuan.gymbackend.repository.EjercicioRepository;
import ies.tetuan.gymbackend.repository.RutinaRepository;
import ies.tetuan.gymbackend.repository.UsuarioRepository;
import ies.tetuan.gymbackend.service.LogroEvaluatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rutinas")
public class RutinaController {

    @Autowired private RutinaRepository rutinaRepository;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private EjercicioRepository ejercicioRepository;
    @Autowired private LogroEvaluatorService logroEvaluatorService;
    // 1. Obtener solo MIS rutinas
    @GetMapping
    public ResponseEntity<List<Rutina>> obtenerMisRutinas(Authentication auth) {
        Usuario usuario = usuarioRepository.findByEmail(auth.getName()).orElseThrow();

        List<Rutina> misRutinas = rutinaRepository.findAll().stream()
                .filter(r ->
                        // 1. Es mi plantilla MAESTRA (Soy el creador y NO se la he asignado a nadie)
                        (r.getCreador().getIdUsuario().equals(usuario.getIdUsuario()) && r.getClienteAsignado() == null)
                                ||
                                // 2. O soy el CLIENTE al que se la han asignado
                                (r.getClienteAsignado() != null && r.getClienteAsignado().getIdUsuario().equals(usuario.getIdUsuario()))
                )
                .collect(Collectors.toList());

        return ResponseEntity.ok(misRutinas);
    }

    // 2. Crear una nueva plantilla de rutina
    @PostMapping
    public ResponseEntity<?> crearRutina(@RequestBody RutinaRequestDto dto, Authentication auth) {
        Usuario usuario = usuarioRepository.findByEmail(auth.getName()).orElseThrow();

        Rutina rutina = new Rutina();
        rutina.setNombre(dto.getNombre());
        rutina.setIcono(dto.getIcono());
        rutina.setCreador(usuario);
        rutina.setObjetivo("General");

        List<Ejercicio> ejercicios = new ArrayList<>();
        if (dto.getEjerciciosIds() != null) {
            for (Long id : dto.getEjerciciosIds()) {
                ejercicioRepository.findById(id).ifPresent(ejercicios::add);
            }
        }
        rutina.setEjercicios(ejercicios);

        rutinaRepository.save(rutina);

        // 👇 EL JUEZ ENTRA EN ACCIÓN AL CREAR LA RUTINA 👇
        List<ies.tetuan.gymbackend.entity.LogroCatalogo> nuevosLogros = logroEvaluatorService.evaluarLogroArquitecto(usuario);

        // Envolvemos la respuesta para enviar la rutina y los logros a la vez
        java.util.Map<String, Object> respuesta = new java.util.HashMap<>();
        respuesta.put("rutina", rutina);
        respuesta.put("nuevosLogros", nuevosLogros);

        return ResponseEntity.ok(respuesta);
    }

    // 👇 3. NUEVO: EDITAR RUTINA (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<?> editarRutina(@PathVariable Long id, @RequestBody RutinaRequestDto dto, Authentication auth) {
        Usuario usuario = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        Rutina rutina = rutinaRepository.findById(id).orElseThrow();

        // Seguridad: Solo el dueño puede editarla
        if (!rutina.getCreador().getIdUsuario().equals(usuario.getIdUsuario())) {
            return ResponseEntity.status(403).body("No tienes permiso para editar esta rutina");
        }

        // Actualizamos los datos
        rutina.setNombre(dto.getNombre());
        rutina.setIcono(dto.getIcono());

        List<Ejercicio> ejercicios = new ArrayList<>();
        if (dto.getEjerciciosIds() != null) {
            for (Long idEj : dto.getEjerciciosIds()) {
                ejercicioRepository.findById(idEj).ifPresent(ejercicios::add);
            }
        }
        rutina.setEjercicios(ejercicios);

        rutinaRepository.save(rutina);
        return ResponseEntity.ok(rutina);
    }
    @DeleteMapping ("/{id}")
    public ResponseEntity<?> eliminarRutina(@PathVariable Long id, Authentication auth) {
        Usuario usuario = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        Rutina rutina = rutinaRepository.findById(id).orElseThrow();

        // Verificamos que el usuario que intenta borrarla es el dueño
        if (!rutina.getCreador().getIdUsuario().equals(usuario.getIdUsuario())) {
            return ResponseEntity.status(403).body("No tienes permiso para eliminar esta rutina");
        }

        rutinaRepository.delete(rutina);
        return ResponseEntity.ok().build();
    }
    // 👇 NUEVO: Enviar a la papelera (Archivar)
    @PutMapping("/{id}/archivar")
    public ResponseEntity<?> archivarRutina(@PathVariable Long id, Authentication auth) {
        Usuario usuario = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        Rutina rutina = rutinaRepository.findById(id).orElseThrow();

        if (!rutina.getCreador().getIdUsuario().equals(usuario.getIdUsuario())) {
            return ResponseEntity.status(403).body("No tienes permiso");
        }

        rutina.setArchivada(true);
        rutinaRepository.save(rutina);
        return ResponseEntity.ok().build();
    }

    // 👇 NUEVO: Restaurar de la papelera (Desarchivar)
    @PutMapping("/{id}/desarchivar")
    public ResponseEntity<?> desarchivarRutina(@PathVariable Long id, Authentication auth) {
        Usuario usuario = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        Rutina rutina = rutinaRepository.findById(id).orElseThrow();

        if (!rutina.getCreador().getIdUsuario().equals(usuario.getIdUsuario())) {
            return ResponseEntity.status(403).body("No tienes permiso");
        }

        rutina.setArchivada(false);
        rutinaRepository.save(rutina);
        return ResponseEntity.ok().build();
    }
}