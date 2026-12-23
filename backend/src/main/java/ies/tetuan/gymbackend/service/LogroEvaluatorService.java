package ies.tetuan.gymbackend.service;

import ies.tetuan.gymbackend.entity.*;
import ies.tetuan.gymbackend.repository.HistorialEntrenamientoRepository;
import ies.tetuan.gymbackend.repository.LogroCatalogoRepository;
import ies.tetuan.gymbackend.repository.LogroDesbloqueadoRepository;
import ies.tetuan.gymbackend.repository.MedidaCorporalRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LogroEvaluatorService {

    private final LogroCatalogoRepository catalogoRepo;
    private final LogroDesbloqueadoRepository desbloqueadoRepo;
    private final MedidaCorporalRepository medidaRepo;
    private final HistorialEntrenamientoRepository historialRepo;

    public LogroEvaluatorService(LogroCatalogoRepository catalogoRepo, LogroDesbloqueadoRepository desbloqueadoRepo, MedidaCorporalRepository medidaRepo, HistorialEntrenamientoRepository historialRepo) {
        this.catalogoRepo = catalogoRepo;
        this.desbloqueadoRepo = desbloqueadoRepo;
        this.medidaRepo = medidaRepo;
        this.historialRepo = historialRepo;
    }

    // ====================================================================
    // 1. EVALUAR LOGROS DE ENTRENAMIENTO (Fuerza, Volumen, Constancia)
    // ====================================================================
    public List<LogroCatalogo> evaluarLogros(Usuario usuario, List<HistorialEntrenamiento> historialCompleto, HistorialEntrenamiento entrenoDeHoy) {
        if (usuario.getRol() != Rol.CLIENTE) return new ArrayList<>();

        List<LogroCatalogo> nuevosLogros = new ArrayList<>();
        List<LogroCatalogo> pendientes = obtenerLogrosPendientes(usuario);

        // --- CÁLCULOS DE LA SESIÓN DE HOY ---
        double tonelajeHoy = calcularTonelaje(entrenoDeHoy);
        int repsHoy = calcularReps(entrenoDeHoy);
        boolean hizoPierna = entrenoDeHoy.getSetsRealizados().stream().anyMatch(s -> esMusculo(s, "leg") || esMusculo(s, "pierna") || esMusculo(s, "cuadriceps"));
        boolean hizoPecho = entrenoDeHoy.getSetsRealizados().stream().anyMatch(s -> esMusculo(s, "chest") || esMusculo(s, "pecho"));
        boolean hizoEspalda = entrenoDeHoy.getSetsRealizados().stream().anyMatch(s -> esMusculo(s, "back") || esMusculo(s, "espalda") || esMusculo(s, "dorsal"));

        // --- CÁLCULOS HISTÓRICOS (Toda la vida del usuario) ---
        int totalEntrenos = historialCompleto.size();
        double tonelajeTotalVida = historialCompleto.stream().mapToDouble(this::calcularTonelaje).sum();
        int repsTotalVida = historialCompleto.stream().mapToInt(this::calcularReps).sum();
        int rachaSemanas = calcularRachaSemanas(historialCompleto);

        // --- CÁLCULOS DE FUERZA (1RM Máximo Histórico) ---
        double max1RMBanca = calcularMax1RMHistórico(historialCompleto, "chest", "pecho");
        double max1RMSentadilla = calcularMax1RMHistórico(historialCompleto, "leg", "pierna");
        double max1RMPesoMuerto = calcularMax1RMHistórico(historialCompleto, "back", "espalda"); // Simplificación: asumiendo PM en día de espalda

        for (LogroCatalogo logro : pendientes) {
            boolean conseguido = false;
            String n = logro.getNombre().toLowerCase().trim();

            // BRONCE
            if (n.equals("el primer paso")) conseguido = totalEntrenos >= 1;
            else if (n.equals("día de piernas") || n.equals("dia de piernas")) conseguido = hizoPierna;
            else if (n.equals("sesión sólida") || n.equals("sesion solida")) conseguido = entrenoDeHoy.getDuracionMinutos() != null && entrenoDeHoy.getDuracionMinutos() > 30;
            else if (n.equals("semana perfecta")) conseguido = entrenosEnUltimos7Dias(historialCompleto) >= 3;
            else if (n.equals("la barra vacía") || n.equals("la barra vacia")) conseguido = max1RMBanca > 20 || max1RMSentadilla > 20 || max1RMPesoMuerto > 20;
            else if (n.equals("peso pluma")) conseguido = max1RMBanca >= 40.0;
            else if (n.equals("calentando motores")) conseguido = tonelajeHoy >= 2000.0;
            else if (n.equals("dedicación inicial") || n.equals("dedicacion inicial")) conseguido = totalEntrenos >= 5;
            else if (n.equals("fuerza base: sentadilla")) conseguido = max1RMSentadilla >= 60.0;
            else if (n.equals("fuerza base: peso muerto")) conseguido = max1RMPesoMuerto >= 60.0;
            else if (n.equals("volumen principiante")) conseguido = repsTotalVida >= 500;

                // PLATA
            else if (n.equals("hábito formado") || n.equals("habito formado")) conseguido = rachaSemanas >= 4;
            else if (n.equals("centurión diario") || n.equals("centurion diario")) conseguido = totalEntrenos >= 50;
            else if (n.equals("el primer disco")) conseguido = max1RMBanca >= 60.0;
            else if (n.equals("fuerza intermedia")) conseguido = max1RMSentadilla >= 100.0;
            else if (n.equals("máquina de trabajo") || n.equals("maquina de trabajo")) conseguido = tonelajeHoy >= 5000.0;
            else if (n.equals("mil repeticiones")) conseguido = repsTotalVida >= 1000;
            else if (n.equals("espalda de hierro")) conseguido = max1RMPesoMuerto >= 100.0;
                // Cuerpo Completo (Asumimos que si hizo pecho, espalda y pierna hoy o en la semana lo damos por válido para simplificar)
            else if (n.equals("cuerpo completo")) conseguido = hizoPecho && hizoEspalda && hizoPierna;

                // ORO
            else if (n.equals("estilo de vida")) conseguido = rachaSemanas >= 12;
            else if (n.equals("el muro de los 100")) conseguido = max1RMBanca >= 100.0;
            else if (n.equals("levantador pesado")) conseguido = max1RMPesoMuerto >= 140.0;
            else if (n.equals("bestia del volumen")) conseguido = tonelajeHoy >= 12000.0;

                // DIAMANTE Y ÉLITE
            else if (n.equals("un año de acero") || n.equals("un ano de acero")) conseguido = rachaSemanas >= 52;
            else if (n.equals("club de los 3 platos")) conseguido = max1RMBanca >= 140.0 || max1RMSentadilla >= 180.0 || max1RMPesoMuerto >= 220.0;
            else if (n.equals("atlas")) conseguido = tonelajeTotalVida >= 100000.0;
            else if (n.equals("el hombre simétrico") || n.equals("el hombre simetrico")) conseguido = totalEntrenos >= 500;

            if (conseguido) nuevosLogros.add(desbloquearLogro(usuario, logro));
        }
        return nuevosLogros;
    }

    // ====================================================================
    // 2. EVALUAR LOGRO AL CREAR RUTINA ("El Arquitecto")
    // ====================================================================
    public List<LogroCatalogo> evaluarLogroArquitecto(Usuario usuario) {
        if (usuario.getRol() != Rol.CLIENTE) return new ArrayList<>();
        List<LogroCatalogo> nuevosLogros = new ArrayList<>();
        List<LogroCatalogo> pendientes = obtenerLogrosPendientes(usuario);

        for (LogroCatalogo logro : pendientes) {
            if (logro.getNombre().equalsIgnoreCase("El Arquitecto")) {
                nuevosLogros.add(desbloquearLogro(usuario, logro));
                break;
            }
        }
        return nuevosLogros;
    }

    // ====================================================================
    // 3. EVALUAR LOGROS DEL AVATAR Y MEDIDAS (Se llama desde MedidasController)
    // ====================================================================
    public List<LogroCatalogo> evaluarLogrosMedidas(Usuario usuario) {
        if (usuario.getRol() != Rol.CLIENTE) return new ArrayList<>();
        List<LogroCatalogo> nuevosLogros = new ArrayList<>();
        List<LogroCatalogo> pendientes = obtenerLogrosPendientes(usuario);

        List<MedidaCorporal> misMedidas = medidaRepo.findByUsuarioOrderByFechaAsc(usuario);
        if (misMedidas.isEmpty()) return nuevosLogros;

        int totalMedidas = misMedidas.size();
        long zonasDistintas = misMedidas.stream().map(MedidaCorporal::getZona).distinct().count();
        long diasDistintos = misMedidas.stream().map(m -> m.getFecha().toLocalDate()).distinct().count();

        for (LogroCatalogo logro : pendientes) {
            boolean conseguido = false;
            String n = logro.getNombre().toLowerCase().trim();

            if (n.equals("punto de partida")) conseguido = totalMedidas >= 1;
            else if (n.equals("conociendo tu cuerpo")) conseguido = zonasDistintas >= 3;
            else if (n.equals("simetría básica") || n.equals("simetria basica")) conseguido = zonasDistintas >= 5;
            else if (n.equals("el metódico") || n.equals("el metodico")) conseguido = diasDistintos >= 5;
                // Para el logro Culturista (simplificado: si tiene más de 10 medidas, asumimos que está creciendo)
            else if (n.equals("culturista")) conseguido = totalMedidas >= 10;

            if (conseguido) nuevosLogros.add(desbloquearLogro(usuario, logro));
        }
        return nuevosLogros;
    }


    // ====================================================================
    // --- HERRAMIENTAS INTERNAS MATEMÁTICAS ---
    // ====================================================================
    private List<LogroCatalogo> obtenerLogrosPendientes(Usuario usuario) {
        List<Long> idsDesbloqueados = desbloqueadoRepo.findByUsuario(usuario).stream()
                .map(d -> d.getLogro().getIdLogro()).collect(Collectors.toList());
        return catalogoRepo.findAll().stream()
                .filter(l -> !idsDesbloqueados.contains(l.getIdLogro())).collect(Collectors.toList());
    }

    private LogroCatalogo desbloquearLogro(Usuario u, LogroCatalogo l) {
        LogroDesbloqueado d = new LogroDesbloqueado();
        d.setUsuario(u); d.setLogro(l); d.setFechaDesbloqueo(LocalDateTime.now());
        desbloqueadoRepo.save(d);
        System.out.println("🏆 LOGRO DESBLOQUEADO: " + l.getNombre());
        return l;
    }

    private double calcularTonelaje(HistorialEntrenamiento h) {
        if (h.getSetsRealizados() == null) return 0;
        return h.getSetsRealizados().stream().mapToDouble(s -> (s.getPesoKg() != null ? s.getPesoKg() : 0) * (s.getRepeticiones() != null ? s.getRepeticiones() : 0)).sum();
    }

    private int calcularReps(HistorialEntrenamiento h) {
        if (h.getSetsRealizados() == null) return 0;
        return h.getSetsRealizados().stream().mapToInt(s -> s.getRepeticiones() != null ? s.getRepeticiones() : 0).sum();
    }

    private boolean esMusculo(SetRealizado s, String palabraEn) {
        if (s.getEjercicio() == null || s.getEjercicio().getGrupoMuscular() == null) return false;
        return s.getEjercicio().getGrupoMuscular().toLowerCase().contains(palabraEn);
    }

    private double calcularMax1RMHistórico(List<HistorialEntrenamiento> historial, String... palabrasMusculo) {
        double max1RM = 0;
        for (HistorialEntrenamiento h : historial) {
            if (h.getSetsRealizados() == null) continue;
            for (SetRealizado s : h.getSetsRealizados()) {
                if (s.getEjercicio() != null && s.getEjercicio().getGrupoMuscular() != null) {
                    String musc = s.getEjercicio().getGrupoMuscular().toLowerCase();
                    if (Arrays.stream(palabrasMusculo).anyMatch(musc::contains)) {
                        double p = s.getPesoKg() != null ? s.getPesoKg() : 0;
                        int r = s.getRepeticiones() != null ? s.getRepeticiones() : 0;
                        double epley = p * (1 + (r / 30.0));
                        if (epley > max1RM) max1RM = epley;
                    }
                }
            }
        }
        return max1RM;
    }

    private long entrenosEnUltimos7Dias(List<HistorialEntrenamiento> historial) {
        LocalDate hace7 = LocalDate.now().minusDays(7);
        return historial.stream().filter(h -> h.getFecha().isAfter(hace7)).count();
    }

    private int calcularRachaSemanas(List<HistorialEntrenamiento> historial) {
        if (historial.isEmpty()) return 0;
        List<LocalDate> fechas = historial.stream().map(HistorialEntrenamiento::getFecha).distinct().sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        LocalDate semanaActual = LocalDate.now().with(WeekFields.ISO.dayOfWeek(), 1);
        int racha = 0;
        for (int i = 0; i < 52; i++) {
            LocalDate inicioSemanaBuscar = semanaActual.minusWeeks(i);
            boolean huboEntreno = fechas.stream().anyMatch(f -> !f.isBefore(inicioSemanaBuscar) && f.isBefore(inicioSemanaBuscar.plusWeeks(1)));
            if (huboEntreno) racha++;
            else if (i > 0) break; // Rompe la racha si falla una semana (ignorando la semana actual si aún no ha entrenado)
        }
        return racha;
    }
}
