package ies.tetuan.gymbackend.controller;

import ies.tetuan.gymbackend.security.AccesoService;
import org.springframework.http.HttpStatus;
import ies.tetuan.gymbackend.entity.EstadoPago;
import ies.tetuan.gymbackend.entity.HistorialEntrenamiento;
import ies.tetuan.gymbackend.entity.Rol;
import ies.tetuan.gymbackend.entity.Usuario;
import ies.tetuan.gymbackend.repository.EvaluacionIARepository;
import ies.tetuan.gymbackend.repository.HistorialEntrenamientoRepository;
import ies.tetuan.gymbackend.repository.MedidaCorporalRepository;
import ies.tetuan.gymbackend.repository.UsuarioRepository;
import ies.tetuan.gymbackend.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final JwtUtil jwtUtil;
    private final MedidaCorporalRepository medidaRepo;
    private final EvaluacionIARepository evaluacionRepo;
    private final HistorialEntrenamientoRepository historialRepo;
    private final PasswordEncoder passwordEncoder; // 👈 NUEVO
    private final AccesoService acceso;

    // 👇 ACTUALIZA EL CONSTRUCTOR
    public UsuarioController(UsuarioRepository usuarioRepository, JwtUtil jwtUtil, MedidaCorporalRepository medidaRepo, EvaluacionIARepository evaluacionRepo, HistorialEntrenamientoRepository historialRepo, PasswordEncoder passwordEncoder, AccesoService acceso) {
        this.usuarioRepository = usuarioRepository;
        this.jwtUtil = jwtUtil;
        this.medidaRepo = medidaRepo;
        this.evaluacionRepo = evaluacionRepo;
        this.historialRepo = historialRepo;
        this.passwordEncoder = passwordEncoder; // 👈 NUEVO
        this.acceso = acceso;
    }

    @GetMapping
    public List<Usuario> obtenerUsuarios() {
        return usuarioRepository.findAll();
    }

    // --- NUEVO ENDPOINT DE LOGIN INTELIGENTE ---
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody ies.tetuan.gymbackend.dto.LoginDto loginDto) {
        Usuario usuario = usuarioRepository.findByEmail(loginDto.getEmail()).orElse(null);

        // La misma respuesta en los dos casos, para no revelar qué correos existen
        if (usuario == null || !passwordEncoder.matches(loginDto.getPassword(), usuario.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Correo o contraseña incorrectos"));
        }

        String token = jwtUtil.generarToken(usuario.getEmail(), usuario.getRol().name());
        Map<String, String> respuesta = new java.util.HashMap<>();
        respuesta.put("token", token);
        respuesta.put("rol", usuario.getRol().name().toLowerCase());
        respuesta.put("idUsuario", String.valueOf(usuario.getIdUsuario()));
        respuesta.put("tieneEntrenador", String.valueOf(usuario.getEntrenadorAsignado() != null));

        return ResponseEntity.ok(respuesta);
    }
    // 1. OBTENER MI PERFIL (GET)
    @GetMapping("/me")
    public ResponseEntity<Usuario> obtenerMiPerfil(Authentication auth) {
        // Buscamos al usuario por el email del token
        Usuario usuario = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        return ResponseEntity.ok(usuario);
    }
    // 👇 NUEVO: Inyectamos el repositorio de medidas (Pon esto arriba junto a los otros @Autowired)
    @PutMapping("/me")
    public ResponseEntity<?> actualizarMiPerfil(@RequestBody Map<String, Object> updates, org.springframework.security.core.Authentication auth) {
        Usuario usuario = usuarioRepository.findByEmail(auth.getName()).orElseThrow();

        if (updates.containsKey("nombre")) usuario.setNombre((String) updates.get("nombre"));
        if (updates.containsKey("peso") && updates.get("peso") != null) usuario.setPeso(Double.parseDouble(updates.get("peso").toString()));
        if (updates.containsKey("altura") && updates.get("altura") != null) usuario.setAltura(Double.parseDouble(updates.get("altura").toString()));

        // 👇 ESTO ES LO QUE FALTABA PARA QUE EL GÉNERO SE GUARDE DE VERDAD
        if (updates.containsKey("genero") && updates.get("genero") != null) {
            usuario.setGenero(ies.tetuan.gymbackend.entity.Genero.valueOf(updates.get("genero").toString().toUpperCase()));
        }

        // 👇 Y esto para el currículum del entrenador
        if (updates.containsKey("especialidad") && updates.get("especialidad") != null) {
            usuario.setEspecialidad(updates.get("especialidad").toString());
        }
        if (updates.containsKey("biografia") && updates.get("biografia") != null) {
            usuario.setBiografia(updates.get("biografia").toString());
        }

        usuarioRepository.save(usuario);
        return ResponseEntity.ok(usuario);
    }
    @GetMapping("/ranking")
    public ResponseEntity<List<Map<String, Object>>> obtenerRanking() {
        List<Usuario> usuariosVisibles = usuarioRepository.findAll().stream()
                .filter(u -> u.getOcultoEnRanking() == null || !u.getOcultoEnRanking())
                .collect(Collectors.toList());

        List<Map<String, Object>> rankingReal = new ArrayList<>();

        for (Usuario u : usuariosVisibles) {
            List<ies.tetuan.gymbackend.entity.EvaluacionIA> evaluaciones = evaluacionRepo.findByUsuarioOrderByFechaEvaluacionDesc(u);
            int puntuacionIA = 0;
            if (!evaluaciones.isEmpty() && evaluaciones.get(0).getPuntuacionGlobal() != null) {
                puntuacionIA = evaluaciones.get(0).getPuntuacionGlobal();
            }

            Map<String, Object> usuarioRanking = new java.util.HashMap<>();
            usuarioRanking.put("idUsuario", u.getIdUsuario());
            usuarioRanking.put("nombre", u.getNombre());
            usuarioRanking.put("puntuacion", puntuacionIA);

            // 👇 NUEVO: Añadimos el nombre del entrenador al JSON
            if (u.getEntrenadorAsignado() != null) {
                usuarioRanking.put("nombreEntrenador", u.getEntrenadorAsignado().getNombre());
            } else {
                usuarioRanking.put("nombreEntrenador", "Entrena por libre");
            }

            rankingReal.add(usuarioRanking);
        }

        rankingReal.sort((m1, m2) -> Integer.compare((Integer) m2.get("puntuacion"), (Integer) m1.get("puntuacion")));
        return ResponseEntity.ok(rankingReal);
    }
    // 👇 NUEVO: PANEL DEL ENTRENADOR (MIS CLIENTES)
    @GetMapping("/mis-clientes")
    public ResponseEntity<List<Map<String, Object>>> obtenerMisClientes(Authentication auth) {
        Usuario coach = usuarioRepository.findByEmail(auth.getName()).orElseThrow();

        List<Usuario> misClientes = usuarioRepository.findAll().stream()
                .filter(u -> u.getEntrenadorAsignado() != null &&
                        u.getEntrenadorAsignado().getIdUsuario().equals(coach.getIdUsuario()))
                .collect(Collectors.toList());

        List<Map<String, Object>> clientesConInactividad = new ArrayList<>();
        for (Usuario cliente : misClientes) {
            Map<String, Object> mapaCliente = new java.util.HashMap<>();
            mapaCliente.put("idUsuario", cliente.getIdUsuario());
            mapaCliente.put("nombre", cliente.getNombre());
            mapaCliente.put("email", cliente.getEmail());
            mapaCliente.put("fotoPerfilUrl", cliente.getFotoPerfilUrl());

            Optional<HistorialEntrenamiento> ultimoEntreno = historialRepo.findFirstByClienteOrderByFechaDesc(cliente);
            long diasInactivo = -1;

            if (ultimoEntreno.isPresent()) {
                LocalDate fechaUltimo = ultimoEntreno.get().getFecha();
                diasInactivo = ChronoUnit.DAYS.between(fechaUltimo, LocalDate.now());
            }
            mapaCliente.put("diasInactivo", diasInactivo);
            clientesConInactividad.add(mapaCliente);
        }

        return ResponseEntity.ok(clientesConInactividad);
    }
    // 👇 NUEVO: Endpoint directo para saber con quién chatear
    @GetMapping("/mi-entrenador")
    public ResponseEntity<Map<String, Object>> obtenerMiEntrenador(Authentication auth) {
        Usuario usuario = usuarioRepository.findByEmail(auth.getName()).orElseThrow();

        if (usuario.getEntrenadorAsignado() != null) {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("idUsuario", usuario.getEntrenadorAsignado().getIdUsuario());
            map.put("nombre", usuario.getEntrenadorAsignado().getNombre());
            return ResponseEntity.ok(map);
        }

        return ResponseEntity.notFound().build();
    }
    // 👇 1. ENDPOINT PARA EL CATÁLOGO (Devuelve solo a los entrenadores)
    @GetMapping("/entrenadores")
    public ResponseEntity<List<Map<String, Object>>> obtenerEntrenadores() {
        // Solo el perfil profesional: ni correo, ni peso, ni fecha de nacimiento
        List<Map<String, Object>> entrenadores = new ArrayList<>();
        for (Usuario u : usuarioRepository.findAll()) {
            if (u.getRol() != Rol.ENTRENADOR) continue;
            Map<String, Object> mapa = new java.util.HashMap<>();
            mapa.put("idUsuario", u.getIdUsuario());
            mapa.put("nombre", u.getNombre());
            mapa.put("especialidad", u.getEspecialidad());
            mapa.put("biografia", u.getBiografia());
            mapa.put("fotoPerfilUrl", u.getFotoPerfilUrl());
            entrenadores.add(mapa);
        }
        return ResponseEntity.ok(entrenadores);
    }

    // 👇 2. ENDPOINT PARA CONTRATAR A UN ENTRENADOR
    @PostMapping("/contratar/{idEntrenador}")
    public ResponseEntity<?> contratarEntrenador(@PathVariable Long idEntrenador, Authentication auth) {
        Usuario cliente = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        Usuario entrenador = usuarioRepository.findById(idEntrenador).orElseThrow();

        if (entrenador.getRol() != Rol.ENTRENADOR) {
            return ResponseEntity.badRequest().body("El usuario no es un entrenador.");
        }

        // Le asignamos el entrenador al cliente y guardamos
        cliente.setEntrenadorAsignado(entrenador);
        usuarioRepository.save(cliente);

        return ResponseEntity.ok(java.util.Collections.singletonMap("mensaje", "Entrenador contratado con éxito"));
    }

    // =========================================================
    // 👇 NUEVOS ENDPOINTS PARA EL ROL STAFF (RECEPCIÓN) 👇
    // =========================================================

    @GetMapping("/staff/clientes")
    public ResponseEntity<List<Map<String, Object>>> obtenerClientesParaStaff() {
        // 1. Buscamos solo a los usuarios que sean CLIENTES
        List<Usuario> clientes = usuarioRepository.findAll().stream()
                .filter(u -> u.getRol() == Rol.CLIENTE)
                .collect(Collectors.toList());

        List<Map<String, Object>> clientesDto = new ArrayList<>();

        for (Usuario cliente : clientes) {
            Map<String, Object> mapaCliente = new java.util.HashMap<>();
            mapaCliente.put("idUsuario", cliente.getIdUsuario());
            mapaCliente.put("nombre", cliente.getNombre());
            mapaCliente.put("email", cliente.getEmail());

            // Protegemos el estado de pago por si acaso es null en BD
            String estado = cliente.getEstadoPago() != null ? cliente.getEstadoPago().name() : "AL_DIA";
            mapaCliente.put("estadoPago", estado);

            // 2. Calculamos los días inactivos cruzando con el historial
            Optional<HistorialEntrenamiento> ultimoEntreno = historialRepo.findFirstByClienteOrderByFechaDesc(cliente);
            long diasInactivo = -1;

            if (ultimoEntreno.isPresent()) {
                LocalDate fechaUltimo = ultimoEntreno.get().getFecha();
                diasInactivo = ChronoUnit.DAYS.between(fechaUltimo, LocalDate.now());
            }
            mapaCliente.put("diasInactivo", diasInactivo);

            if (cliente.getEntrenadorAsignado() != null) {
                mapaCliente.put("nombreEntrenador", cliente.getEntrenadorAsignado().getNombre());
            } else {
                mapaCliente.put("nombreEntrenador", "Sin asignar");
            }

            clientesDto.add(mapaCliente);
        }
        return ResponseEntity.ok(clientesDto);
    }

    @PutMapping("/staff/clientes/{id}/estado-pago")
    public ResponseEntity<?> actualizarEstadoPago(@PathVariable Long id, @RequestBody Map<String, String> body, Authentication auth) {
        Usuario cliente = acceso.gestionable(id, auth);

        String nuevoEstadoStr = body.get("estadoPago");

        if (nuevoEstadoStr != null) {
            cliente.setEstadoPago(ies.tetuan.gymbackend.entity.EstadoPago.valueOf(nuevoEstadoStr));
            usuarioRepository.save(cliente);
        }

        return ResponseEntity.ok().build();
    }

    @PutMapping("/staff/clientes/{idCliente}/asignar-coach/{idCoach}")
    public ResponseEntity<?> asignarCoachDesdeStaff(@PathVariable Long idCliente, @PathVariable Long idCoach) {
        Usuario cliente = acceso.usuario(idCliente);
        Usuario coach = acceso.usuario(idCoach);
        if (cliente.getRol() != Rol.CLIENTE || coach.getRol() != Rol.ENTRENADOR) {
            return ResponseEntity.badRequest().body("Hace falta un cliente y un entrenador");
        }
        cliente.setEntrenadorAsignado(coach);
        usuarioRepository.save(cliente);
        return ResponseEntity.ok().build();
    }
    // =========================================================
    // 👇 ACTUALIZACIÓN TOTAL ENDPOINTS ADMIN (DUEÑO) 👇
    // =========================================================

    // 1. DASHBOARD REAL (No Mock)
    @GetMapping("/admin/dashboard/stats")
    public ResponseEntity<Map<String, Object>> obtenerStatsDashboardAdmin() {
        List<Usuario> todos = usuarioRepository.findAll();
        
        long totalClientes = todos.stream().filter(u -> u.getRol() == Rol.CLIENTE).count();
        long activos = todos.stream().filter(u -> u.getRol() == Rol.CLIENTE && u.getEstadoPago() == EstadoPago.AL_DIA).count();
        long impagados = todos.stream().filter(u -> u.getRol() == Rol.CLIENTE && u.getEstadoPago() == EstadoPago.IMPAGADO).count();
        long empleados = todos.stream().filter(u -> u.getRol() == Rol.STAFF || u.getRol() == Rol.ENTRENADOR).count();
        
        // Simulación ingresos: 50€ por cada cliente AL_DIA
        double ingresosSimulados = activos * 50.0;
        // Simulación gastos TFG fijo (Alquiler + Luz + Sueldos simulados)
        double gastosFijosTFG = 1200.0; 

        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalClientes", totalClientes);
        stats.put("clientesActivos", activos);
        stats.put("clientesImpagados", impagados);
        stats.put("totalEmpleados", empleados);
        stats.put("ingresosBrutos", ingresosSimulados);
        stats.put("gastosSimulados", gastosFijosTFG);
        stats.put("beneficio", ingresosSimulados - gastosFijosTFG);
        
        return ResponseEntity.ok(stats);
    }
    // 👇 ESTE ES EL ENDPOINT QUE FALTABA PARA QUE EL ADMIN VEA A LOS USUARIOS
    @GetMapping("/admin/usuarios")
    public ResponseEntity<List<Map<String, Object>>> obtenerTodosLosUsuariosAdmin() {
        List<Usuario> todos = usuarioRepository.findAll();
        List<Map<String, Object>> lista = new ArrayList<>();

        for (Usuario u : todos) {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("idUsuario", u.getIdUsuario());
            map.put("nombre", u.getNombre() != null ? u.getNombre() : "Sin nombre");
            map.put("email", u.getEmail());
            map.put("rol", u.getRol().name());
            map.put("estadoPago", u.getEstadoPago() != null ? u.getEstadoPago().name() : "AL_DIA");
            lista.add(map);
        }
        return ResponseEntity.ok(lista);
    }
    // 2. CREACIÓN COMPLETA DE USUARIO (Basado en tu imagen DB)
    @PostMapping("/admin/usuarios")
    public ResponseEntity<?> crearUsuarioCompletoAdmin(@RequestBody Map<String, Object> body) {
        String email = (String) body.get("email");
        if (usuarioRepository.findByEmail(email).isPresent()) {
            return ResponseEntity.badRequest().body("El email ya existe");
        }

        Usuario nuevo = new Usuario();
        nuevo.setNombre((String) body.get("nombre"));
        nuevo.setEmail(email);
        
        // 👇 ENCRIPTAMOS LA CONTRASEÑA QUE PUSO EL ADMIN
        nuevo.setPasswordHash(passwordEncoder.encode((String) body.get("password")));
        
        // Mapeo de Rol Seguro
        String rolStr = (String) body.get("rol");
        nuevo.setRol(Rol.valueOf(rolStr.toUpperCase()));

        // Mapeo Estado Pago Seguro (Defecto AL_DIA para TFG)
        nuevo.setEstadoPago(EstadoPago.AL_DIA);

        // 👇 NUEVOS CAMPOS OBLIGATORIOS PARA CLIENTE (Basado en imagen DB)
        if (nuevo.getRol() == Rol.CLIENTE) {
            try {
                // Parseo de Peso y Altura (pueden venir como int o double desde JSON)
                nuevo.setPeso(Double.parseDouble(body.get("peso").toString()));
                nuevo.setAltura(Double.parseDouble(body.get("altura").toString()));
                
                // Parseo Género Seguro
                String generoStr = (String) body.get("genero");
                nuevo.setGenero(ies.tetuan.gymbackend.entity.Genero.valueOf(generoStr.toUpperCase()));
                
                // Parseo Fecha Nacimiento (Asumimos formato YYYY-MM-DD desde Flutter)
                String fechaNacStr = (String) body.get("fechaNacimiento");
                nuevo.setFechaNacimiento(LocalDate.parse(fechaNacStr));
                
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("Error en datos físicos/personales: " + e.getMessage());
            }
        }
        
        // Campos por defecto TFG
        nuevo.setRachaActualDias(0);
        nuevo.setNotificacionesPush(true);
        nuevo.setOcultoEnRanking(nuevo.getRol() != Rol.CLIENTE); // Ocultar staff/admin del ranking

        usuarioRepository.save(nuevo);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/admin/usuarios/{id}")
    public ResponseEntity<?> eliminarUsuarioAdmin(@PathVariable Long id) {
        if (usuarioRepository.existsById(id)) {
            usuarioRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    // 👇 NUEVO: STAFF - REGISTRAR CLIENTE RÁPIDO
    @PostMapping("/staff/clientes")
    public ResponseEntity<?> crearClienteDesdeStaff(@RequestBody Map<String, String> body) {
        if (usuarioRepository.findByEmail(body.get("email")).isPresent()) {
            return ResponseEntity.badRequest().body("El email ya existe");
        }
        Usuario nuevo = new Usuario();
        nuevo.setNombre(body.get("nombre"));
        nuevo.setEmail(body.get("email"));
        
        // 👇 ENCRIPTAMOS LA CONTRASEÑA QUE PUSO EL STAFF
        nuevo.setPasswordHash(passwordEncoder.encode(body.get("password")));
        
        nuevo.setRol(Rol.CLIENTE);
        nuevo.setEstadoPago(ies.tetuan.gymbackend.entity.EstadoPago.AL_DIA);
        usuarioRepository.save(nuevo);
        return ResponseEntity.ok().build();
    }

    // 👇 NUEVO: STAFF - CAMBIAR CONTRASEÑA A UN CLIENTE
    @PutMapping("/staff/clientes/{id}/password")
    public ResponseEntity<?> cambiarPasswordCliente(@PathVariable Long id, @RequestBody Map<String, String> body, Authentication auth) {
        Usuario cliente = acceso.gestionable(id, auth);
        
        // 👇 ENCRIPTAMOS LA NUEVA CONTRASEÑA
        cliente.setPasswordHash(passwordEncoder.encode(body.get("nuevaPassword")));

        usuarioRepository.save(cliente);
        return ResponseEntity.ok().build();
    }
}