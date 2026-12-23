package ies.tetuan.gymbackend.controller;

import ies.tetuan.gymbackend.entity.CategoriaMusculo;
import ies.tetuan.gymbackend.entity.DetalleMuscularIA;
import ies.tetuan.gymbackend.entity.EvaluacionIA;
import ies.tetuan.gymbackend.entity.Usuario;
import ies.tetuan.gymbackend.repository.EvaluacionIARepository;
import ies.tetuan.gymbackend.repository.UsuarioRepository;
import ies.tetuan.gymbackend.service.FileStorageService;
import ies.tetuan.gymbackend.service.GeminiApiService; // 👈 NUEVO SERVICIO
import ies.tetuan.gymbackend.dto.RespuestaIADto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evaluaciones")
public class EvaluacionIAController {

    @Autowired
    private EvaluacionIARepository evaluacionIARepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private GeminiApiService geminiApiService; // 👈 INYECTAMOS GEMINI

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping
    public List<EvaluacionIA> obtenerEvaluaciones() {
        return evaluacionIARepository.findAll();
    }

    // EL NUEVO ENDPOINT SIMPLIFICADO
    @PostMapping(value = "/procesar", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public EvaluacionIA procesarNuevaEvaluacion(
            @RequestParam("foto") MultipartFile foto,
            org.springframework.security.core.Authentication auth) throws Exception {

        // 1. Buscamos al usuario por el Token (Ya no hace falta pasar el ID desde Flutter)
        Usuario usuario = usuarioRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // 2. Llamamos a Gemini pasándole al usuario (con su peso y altura reales)
        RespuestaIADto respuestaIA = geminiApiService.analizarFisicoConGemini(foto, usuario);

        // 3. Guardamos la evaluación
        EvaluacionIA nuevaEvaluacion = new EvaluacionIA();
        nuevaEvaluacion.setUsuario(usuario);

        // Como Gemini devuelve texto, guardamos la foto original en nuestro servidor
        String rutaNormal = fileStorageService.guardarArchivo(foto);
        nuevaEvaluacion.setFotoUrl(rutaNormal);

        nuevaEvaluacion.setPuntuacionGlobal(respuestaIA.getPuntuacionGlobal());
        nuevaEvaluacion.setEsNatural(respuestaIA.getEsNatural());
        nuevaEvaluacion.setFechaEvaluacion(java.time.LocalDateTime.now());
        // 4. Mapear los detalles
        List<DetalleMuscularIA> detalles = new ArrayList<>();
        if (respuestaIA.getDetalles() != null) {
            respuestaIA.getDetalles().forEach(detIA -> {
                DetalleMuscularIA detJava = new DetalleMuscularIA();
                detJava.setEvaluacion(nuevaEvaluacion);
                detJava.setGrupoMuscular(detIA.getGrupoMuscular());

                try {
                    detJava.setCategoria(CategoriaMusculo.valueOf(detIA.getCategoria().toUpperCase()));
                } catch (Exception e) {
                    detJava.setCategoria(CategoriaMusculo.BRONCE); // Salvavidas por si Gemini inventa una palabra
                }

                detJava.setPuntuacionEspecifica(detIA.getPuntuacionEspecifica());
                detalles.add(detJava);
            });
        }

        nuevaEvaluacion.setDetalles(detalles);
        return evaluacionIARepository.save(nuevaEvaluacion);
    }

    // ... (El resto del controlador - método /progreso - se queda exactamente igual)
    @GetMapping("/progreso")
    public ResponseEntity<?> obtenerProgreso(org.springframework.security.core.Authentication auth) {
        Usuario usuario = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        Map<String, String> progresoReal = new HashMap<>();
        progresoReal.put("genero", usuario.getGenero() != null ? usuario.getGenero().name().toLowerCase() : "hombre");

        List<EvaluacionIA> evaluaciones = evaluacionIARepository.findByUsuarioOrderByFechaEvaluacionDesc(usuario);
        if (!evaluaciones.isEmpty()) {
            EvaluacionIA ultima = evaluaciones.get(0);
            if (ultima.getDetalles() != null) {
                for (DetalleMuscularIA det : ultima.getDetalles()) {
                    String musculo = det.getGrupoMuscular().toLowerCase();
                    String categoria = det.getCategoria().name().toLowerCase();

                    if (musculo.contains("pectoral") || musculo.contains("pecho")) progresoReal.put("pectoral", categoria);
                    else if (musculo.contains("dorsal") || musculo.contains("espalda")) progresoReal.put("dorsal", categoria);
                    else if (musculo.contains("pierna") || musculo.contains("cuadriceps")) progresoReal.put("piernas", categoria);
                    else if (musculo.contains("brazo") || musculo.contains("biceps") || musculo.contains("triceps")) progresoReal.put("brazos", categoria);
                }
            }
        }
        return ResponseEntity.ok(progresoReal);
    }
}