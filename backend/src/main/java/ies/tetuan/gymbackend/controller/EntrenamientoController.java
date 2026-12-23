package ies.tetuan.gymbackend.controller;

import ies.tetuan.gymbackend.security.AccesoService;
import ies.tetuan.gymbackend.dto.HistorialRequestDto;
import ies.tetuan.gymbackend.dto.SetRequestDto;
import ies.tetuan.gymbackend.entity.Ejercicio;
import ies.tetuan.gymbackend.entity.HistorialEntrenamiento;
import ies.tetuan.gymbackend.entity.SetRealizado;
import ies.tetuan.gymbackend.entity.Usuario;
import ies.tetuan.gymbackend.repository.EjercicioRepository;
import ies.tetuan.gymbackend.repository.HistorialEntrenamientoRepository;
import ies.tetuan.gymbackend.repository.ObjetivoVolumenRepository;
import ies.tetuan.gymbackend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/entrenamientos")
public class EntrenamientoController {

    @Autowired
    private ObjetivoVolumenRepository objetivoRepo;
    @Autowired
    private HistorialEntrenamientoRepository historialRepo;
    @Autowired
    private UsuarioRepository usuarioRepo;
    @Autowired
    private AccesoService acceso;
    @Autowired
    private EjercicioRepository ejercicioRepo;
    @Autowired
    private ies.tetuan.gymbackend.service.LogroEvaluatorService logroEvaluatorService;

    @PostMapping("/guardar")
    public ResponseEntity<?> guardarEntrenamiento(@RequestBody HistorialRequestDto request, Authentication authentication) {

        String emailUsuario = authentication.getName();
        Usuario cliente = usuarioRepo.findByEmail(emailUsuario).orElseThrow();

        HistorialEntrenamiento historial = new HistorialEntrenamiento();
        historial.setFecha(LocalDate.now());
        historial.setCliente(cliente);
        historial.setDuracionMinutos(request.getDuracionMinutos() != null ? request.getDuracionMinutos() : 0);

        List<SetRealizado> listaSets = new ArrayList<>();

        for (SetRequestDto setDto : request.getSets()) {
            SetRealizado nuevoSet = new SetRealizado();
            Ejercicio ejercicio = ejercicioRepo.findById(setDto.getIdEjercicio()).orElseThrow();

            nuevoSet.setEjercicio(ejercicio);
            nuevoSet.setPesoKg(setDto.getPesoKg());
            nuevoSet.setRepeticiones(setDto.getRepeticiones());
            nuevoSet.setRir(setDto.getRir());
            nuevoSet.setRpe(setDto.getRpe());

            listaSets.add(nuevoSet);
        }
        historial.setSetsRealizados(listaSets);
        historialRepo.save(historial);

        // 👇 OPTIMIZACIÓN: Solo traemos el historial de este usuario (rápido y en 1 consulta)
        List<HistorialEntrenamiento> historialCompleto = historialRepo.findByClienteEmailEager(emailUsuario);

        List<ies.tetuan.gymbackend.entity.LogroCatalogo> nuevosLogros =
                logroEvaluatorService.evaluarLogros(cliente, historialCompleto, historial);

        java.util.Map<String, Object> respuesta = new java.util.HashMap<>();
        respuesta.put("mensaje", "Entrenamiento guardado correctamente");
        respuesta.put("nuevosLogros", nuevosLogros);

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/anterior/{idEjercicio}")
    public ResponseEntity<List<SetRequestDto>> obtenerUltimoEntrenamiento(@PathVariable Long idEjercicio, Authentication authentication) {
        String emailUsuario = authentication.getName();

        // 👇 OPTIMIZACIÓN
        List<HistorialEntrenamiento> historiales = historialRepo.findByClienteEmailEager(emailUsuario);

        List<SetRequestDto> ultimosSets = new ArrayList<>();

        for (HistorialEntrenamiento historial : historiales) {
            boolean encontrado = false;

            for (SetRealizado set : historial.getSetsRealizados()) {
                if (set.getEjercicio().getIdEjercicio().equals(idEjercicio)) {
                    SetRequestDto dto = new SetRequestDto();
                    dto.setIdEjercicio(idEjercicio);
                    dto.setPesoKg(set.getPesoKg());
                    dto.setRepeticiones(set.getRepeticiones());
                    dto.setRir(set.getRir());
                    ultimosSets.add(dto);
                    encontrado = true;
                }
            }
            if (encontrado) break;
        }
        return ResponseEntity.ok(ultimosSets);
    }

    @GetMapping("/mapa-calor")
    public ResponseEntity<java.util.Map<String, java.util.Map<String, Object>>> obtenerMapaCalor(Authentication authentication) {
        Usuario usuario = usuarioRepo.findByEmail(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(calcularMapaCalor(usuario));
    }

    @GetMapping("/coach/cliente/{idCliente}/mapa-calor")
    public ResponseEntity<java.util.Map<String, java.util.Map<String, Object>>> obtenerMapaCalorDeCliente(@PathVariable Long idCliente, Authentication auth) {
        Usuario cliente = acceso.clienteDe(idCliente, auth);
        return ResponseEntity.ok(calcularMapaCalor(cliente));
    }

    @PostMapping("/objetivos")
    public ResponseEntity<?> guardarObjetivo(@RequestBody java.util.Map<String, Object> body, Authentication auth) {
        Usuario usuario = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
        return procesarGuardadoObjetivo(usuario, body, false);
    }

    @PostMapping("/coach/cliente/{idCliente}/objetivos")
    public ResponseEntity<?> guardarObjetivoCoach(@PathVariable Long idCliente, @RequestBody java.util.Map<String, Object> body, Authentication auth) {
        Usuario cliente = acceso.clienteDe(idCliente, auth);
        return procesarGuardadoObjetivo(cliente, body, true);
    }

    private ResponseEntity<?> procesarGuardadoObjetivo(Usuario usuario, java.util.Map<String, Object> body, boolean esCoach) {
        String musculo = (String) body.get("musculo");
        Integer series = (Integer) body.get("seriesObjetivo");

        ies.tetuan.gymbackend.entity.ObjetivoVolumen obj = objetivoRepo.findByUsuarioAndMusculo(usuario, musculo)
                .orElse(new ies.tetuan.gymbackend.entity.ObjetivoVolumen());

        if (!esCoach && obj.getFijadoPorCoach() != null && obj.getFijadoPorCoach()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Bloqueado por el Entrenador");
        }

        obj.setUsuario(usuario);
        obj.setMusculo(musculo);
        obj.setSeriesObjetivo(series);
        if (esCoach) obj.setFijadoPorCoach(true);
        objetivoRepo.save(obj);

        return ResponseEntity.ok().build();
    }

    private java.util.Map<String, java.util.Map<String, Object>> calcularMapaCalor(Usuario usuario) {
        LocalDate hace7Dias = LocalDate.now().minusDays(7);

        // 👇 OPTIMIZACIÓN: Solo descargamos de BD los de los últimos 7 días y de este usuario
        List<HistorialEntrenamiento> historiales = historialRepo.findByClienteAndFechaAfterEager(usuario, hace7Dias.minusDays(1));

        java.util.Map<String, Double> hechas = new java.util.HashMap<>();
        for (HistorialEntrenamiento h : historiales) {
            for (SetRealizado s : h.getSetsRealizados()) {
                if (s.getEjercicio() == null) continue;
                String mPrin = s.getEjercicio().getGrupoMuscular();
                if (mPrin != null) sumarAlMapa(hechas, mPrin, 1.0);
                String mSec = s.getEjercicio().getMusculosSecundarios();
                if (mSec != null && !mSec.isEmpty()) {
                    for (String sec : mSec.split(",")) { sumarAlMapa(hechas, sec, 0.5); }
                }
            }
        }

        List<ies.tetuan.gymbackend.entity.ObjetivoVolumen> objetivosBD = objetivoRepo.findByUsuario(usuario);
        java.util.Map<String, Integer> objetivos = new java.util.HashMap<>();
        java.util.Map<String, Boolean> fijados = new java.util.HashMap<>();

        for(ies.tetuan.gymbackend.entity.ObjetivoVolumen obj : objetivosBD) {
            objetivos.put(obj.getMusculo(), obj.getSeriesObjetivo());
            fijados.put(obj.getMusculo(), obj.getFijadoPorCoach() != null ? obj.getFijadoPorCoach() : false);
        }

        String[] todosMusculos = {"chest", "abs_core", "shoulders", "biceps", "triceps", "forearms", "neck", "back_high", "back_low", "lats", "quads", "hamstrings", "glutes", "calves", "adductors", "abductors"};
        java.util.Map<String, java.util.Map<String, Object>> respuesta = new java.util.HashMap<>();

        for (String m : todosMusculos) {
            java.util.Map<String, Object> datos = new java.util.HashMap<>();
            datos.put("hechas", hechas.getOrDefault(m, 0.0));
            datos.put("objetivo", objetivos.getOrDefault(m, 0));
            datos.put("fijadoPorCoach", fijados.getOrDefault(m, false));
            respuesta.put(m, datos);
        }
        return respuesta;
    }

    private void sumarAlMapa(java.util.Map<String, Double> mapa, String m, double valor) {
        String original = m.trim().toLowerCase();
        String key = "";

        if (original.contains("chest") || original.contains("pecho")) key = "chest";
        else if (original.contains("abdominals") || original.contains("abs") || original.contains("obliques") || original.contains("oblicuos")) key = "abs_core";
        else if (original.contains("shoulders") || original.contains("hombro")) key = "shoulders";
        else if (original.contains("biceps")) key = "biceps";
        else if (original.contains("triceps")) key = "triceps";
        else if (original.contains("forearms") || original.contains("antebrazo")) key = "forearms";
        else if (original.contains("neck") || original.contains("cuello")) key = "neck";
        else if (original.contains("middle back") || original.contains("traps") || original.contains("trapecio")) key = "back_high";
        else if (original.contains("lower back") || original.contains("lumbar")) key = "back_low";
        else if (original.contains("lats") || original.contains("dorsal")) key = "lats";
        else if (original.contains("quadriceps") || original.contains("cuadriceps")) key = "quads";
        else if (original.contains("hamstrings") || original.contains("isquios")) key = "hamstrings";
        else if (original.contains("glutes") || original.contains("gluteo")) key = "glutes";
        else if (original.contains("calves") || original.contains("gemelos")) key = "calves";
        else if (original.contains("adductors") || original.contains("aductores")) key = "adductors";
        else if (original.contains("abductors") || original.contains("abductores")) key = "abductors";

        if (!key.isEmpty()) {
            mapa.put(key, mapa.getOrDefault(key, 0.0) + valor);
        }
    }

    @GetMapping("/coach/cliente/{idCliente}/historial")
    public ResponseEntity<List<HistorialEntrenamiento>> obtenerHistorialDeCliente(@PathVariable Long idCliente, Authentication auth) {
        Usuario cliente = acceso.clienteDe(idCliente, auth);

        // 👇 OPTIMIZACIÓN: Solo el historial de este cliente, ordenado y con las tablas unidas
        List<HistorialEntrenamiento> entrenosCliente = historialRepo.findByClienteIdEager(cliente.getIdUsuario());
        return ResponseEntity.ok(entrenosCliente);
    }

    @GetMapping("/historial")
    public ResponseEntity<List<HistorialEntrenamiento>> obtenerMiHistorial(Authentication auth) {
        Usuario usuario = usuarioRepo.findByEmail(auth.getName()).orElseThrow();

        // 👇 OPTIMIZACIÓN EXACTAMENTE IGUAL
        List<HistorialEntrenamiento> misEntrenos = historialRepo.findByClienteIdEager(usuario.getIdUsuario());
        return ResponseEntity.ok(misEntrenos);
    }
}