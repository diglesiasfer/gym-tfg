package ies.tetuan.gymbackend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ies.tetuan.gymbackend.entity.*;
import ies.tetuan.gymbackend.repository.*;
import ies.tetuan.gymbackend.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** Arranca el servidor de verdad, con una base de datos en memoria, y prueba quién puede hacer qué. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class PermisosTest {

    private static final String CLAVE = "clave-prueba";

    @Autowired TestRestTemplate http;
    @Autowired ObjectMapper json;
    @Autowired UsuarioRepository usuarios;
    @Autowired RutinaRepository rutinas;
    @Autowired ComidaRepository comidas;
    @Autowired RegistroSuenoRepository suenos;
    @Autowired MensajeChatRepository mensajes;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwt;
    @LocalServerPort int puerto;

    Usuario ana, luis, coach, otroCoach, recepcion;

    @BeforeEach
    void datos() {
        coach = crear("coach", Rol.ENTRENADOR, null);
        otroCoach = crear("otro", Rol.ENTRENADOR, null);
        recepcion = crear("recepcion", Rol.STAFF, null);
        ana = crear("ana", Rol.CLIENTE, coach);
        luis = crear("luis", Rol.CLIENTE, otroCoach);
    }

    private Usuario crear(String nombre, Rol rol, Usuario entrenador) {
        String email = nombre + "@example.com";
        Usuario u = usuarios.findByEmail(email).orElseGet(Usuario::new);
        u.setNombre(nombre);
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(CLAVE));
        u.setRol(rol);
        u.setEstadoPago(rol == Rol.CLIENTE ? EstadoPago.AL_DIA : EstadoPago.TRABAJADOR);
        u.setEntrenadorAsignado(entrenador);
        return usuarios.save(u);
    }

    private ResponseEntity<String> pedir(HttpMethod metodo, String ruta, Usuario quien, Object cuerpo) {
        HttpHeaders cabeceras = new HttpHeaders();
        if (quien != null) cabeceras.setBearerAuth(jwt.generarToken(quien.getEmail(), quien.getRol().name()));
        return http.exchange(ruta, metodo, new HttpEntity<>(cuerpo, cabeceras), String.class);
    }

    private int estado(HttpMethod metodo, String ruta, Usuario quien, Object cuerpo) {
        return pedir(metodo, ruta, quien, cuerpo).getStatusCode().value();
    }

    private int ver(String ruta, Usuario quien) {
        return estado(HttpMethod.GET, ruta, quien, null);
    }

    private Usuario admin() {
        return usuarios.findByEmail("admin@example.com").orElseThrow();
    }

    @Test
    void sinSesionNoSeVeNada() {
        for (String ruta : List.of("/api/usuarios", "/api/usuarios/me", "/api/usuarios/ranking", "/api/nutricion/diario",
                "/api/sueno/hoy", "/api/social", "/api/usuarios/admin/usuarios", "/api/ejercicios")) {
            assertEquals(401, ver(ruta, null), ruta);
        }
    }

    @Test
    void nadieSeCreaUnaCuentaDeAdministrador() {
        Map<String, String> intruso = Map.of("nombre", "x", "email", "intruso@example.com", "password", "x", "passwordHash", "x", "rol", "ADMIN");
        assertEquals(401, estado(HttpMethod.POST, "/api/usuarios", null, intruso));
        assertEquals(403, estado(HttpMethod.POST, "/api/usuarios/admin/usuarios", ana, intruso));
        assertEquals(403, estado(HttpMethod.POST, "/api/usuarios/admin/usuarios", recepcion, intruso));
        assertTrue(usuarios.findByEmail("intruso@example.com").isEmpty());
    }

    @Test
    void cadaRolEntraSoloEnLoSuyo() {
        assertEquals(200, ver("/api/usuarios/admin/dashboard/stats", admin()));
        assertEquals(403, ver("/api/usuarios/admin/dashboard/stats", recepcion));
        assertEquals(200, ver("/api/usuarios/staff/clientes", recepcion));
        assertEquals(200, ver("/api/usuarios/staff/clientes", admin()));
        assertEquals(403, ver("/api/usuarios/staff/clientes", ana));
        assertEquals(403, ver("/api/usuarios/staff/clientes", coach));
        assertEquals(200, ver("/api/usuarios/mis-clientes", coach));
        assertEquals(403, ver("/api/usuarios/mis-clientes", ana));
        assertEquals(403, ver("/api/historial", ana));
        assertEquals(403, ver("/api/evaluaciones", ana));
        assertEquals(403, estado(HttpMethod.POST, "/api/logros/desbloquear", ana, Map.of()));
        for (String ruta : List.of("/api/usuarios/me", "/api/usuarios/ranking", "/api/social", "/api/clases", "/api/ejercicios",
                "/api/rutinas", "/api/logros/catalogo", "/api/logros/mis-logros", "/api/medidas", "/api/evaluaciones/progreso",
                "/api/entrenamientos/historial", "/api/entrenamientos/mapa-calor", "/api/usuarios/mi-entrenador", "/api/usuarios/entrenadores")) {
            assertEquals(200, ver(ruta, ana), ruta);
        }
    }

    @Test
    void elLoginFuncionaYNoRevelaQueCorreosExisten() throws Exception {
        var bien = pedir(HttpMethod.POST, "/api/usuarios/login", null, Map.of("email", "ana@example.com", "password", CLAVE));
        assertEquals(200, bien.getStatusCode().value());
        assertEquals("cliente", json.readTree(bien.getBody()).get("rol").asText());
        var mal = pedir(HttpMethod.POST, "/api/usuarios/login", null, Map.of("email", "ana@example.com", "password", "no"));
        var nadie = pedir(HttpMethod.POST, "/api/usuarios/login", null, Map.of("email", "nadie@example.com", "password", "no"));
        assertEquals(401, mal.getStatusCode().value());
        assertEquals(mal.getStatusCode(), nadie.getStatusCode());
        assertEquals(mal.getBody(), nadie.getBody());
    }

    @Test
    void lasRespuestasNoLlevanDatosPrivados() {
        pedir(HttpMethod.POST, "/api/rutinas", ana, Map.of("nombre", "Pierna", "ejerciciosIds", List.of()));
        publicar(ana, "hola.jpg");
        for (String ruta : List.of("/api/usuarios/me", "/api/usuarios/admin/usuarios", "/api/usuarios")) {
            assertFalse(pedir(HttpMethod.GET, ruta, admin(), null).getBody().toLowerCase().contains("password"), ruta);
        }
        for (String ruta : List.of("/api/social", "/api/usuarios/entrenadores", "/api/rutinas", "/api/usuarios/ranking")) {
            String cuerpo = pedir(HttpMethod.GET, ruta, ana, null).getBody();
            assertFalse(cuerpo.contains("@example.com") || cuerpo.contains("fechaNacimiento") || cuerpo.contains("\"peso\""), ruta + cuerpo);
        }
    }

    @Test
    void recepcionNoPuedeTocarCuentasDelPersonal() {
        String ruta = "/api/usuarios/staff/clientes/%d/password";
        assertEquals(200, estado(HttpMethod.PUT, ruta.formatted(luis.getIdUsuario()), recepcion, Map.of("nuevaPassword", "nueva")));
        assertEquals(403, estado(HttpMethod.PUT, ruta.formatted(admin().getIdUsuario()), recepcion, Map.of("nuevaPassword", "nueva")));
        assertEquals(200, estado(HttpMethod.PUT, ruta.formatted(coach.getIdUsuario()), admin(), Map.of("nuevaPassword", "nueva")));
        assertEquals(403, estado(HttpMethod.PUT, "/api/usuarios/staff/clientes/%d/estado-pago".formatted(admin().getIdUsuario()), recepcion, Map.of("estadoPago", "IMPAGADO")));
    }

    @Test
    void elEntrenadorSoloVeASusClientes() {
        for (String ruta : List.of("/api/coach/cliente/%d/medidas", "/api/coach/cliente/%d/logros", "/api/coach/cliente/%d/rutinas",
                "/api/coach/cliente/%d/entrenamientos/resumen", "/api/entrenamientos/coach/cliente/%d/historial", "/api/entrenamientos/coach/cliente/%d/mapa-calor")) {
            assertEquals(200, ver(ruta.formatted(ana.getIdUsuario()), coach), ruta);
            assertEquals(403, ver(ruta.formatted(luis.getIdUsuario()), coach), ruta);
            assertEquals(403, ver(ruta.formatted(ana.getIdUsuario()), luis), ruta);
        }
    }

    @Test
    void elEntrenadorSoloCopiaRutinasQueLeTocan() {
        Rutina deAna = rutina(ana), deLuis = rutina(luis), mia = rutina(coach);
        assertEquals(200, estado(HttpMethod.POST, "/api/coach/importar-rutina/" + deAna.getIdRutina(), coach, null));
        assertEquals(403, estado(HttpMethod.POST, "/api/coach/importar-rutina/" + deLuis.getIdRutina(), coach, null));
        String asignar = "/api/coach/cliente/%d/asignar-rutina/%d";
        assertEquals(200, estado(HttpMethod.POST, asignar.formatted(ana.getIdUsuario(), mia.getIdRutina()), coach, null));
        assertEquals(403, estado(HttpMethod.POST, asignar.formatted(luis.getIdUsuario(), mia.getIdRutina()), coach, null));
        assertEquals(403, estado(HttpMethod.POST, asignar.formatted(ana.getIdUsuario(), deLuis.getIdRutina()), coach, null));
    }

    private Rutina rutina(Usuario creador) {
        Rutina r = new Rutina();
        r.setNombre("Rutina de " + creador.getNombre());
        r.setCreador(creador);
        return rutinas.save(r);
    }

    @Test
    void cadaUnoTieneSuDiarioDeComidas() throws Exception {
        // Intenta apuntársela a Luis: se guarda a nombre de quien la envía
        var r = pedir(HttpMethod.POST, "/api/nutricion/guardar", ana, Map.of("nombre", "Arroz", "calorias", 200,
                "usuario", Map.of("idUsuario", luis.getIdUsuario())));
        assertEquals(200, r.getStatusCode().value());
        long id = json.readTree(r.getBody()).get("id").asLong();
        assertTrue(pedir(HttpMethod.GET, "/api/nutricion/diario", ana, null).getBody().contains("Arroz"));
        assertEquals("[]", pedir(HttpMethod.GET, "/api/nutricion/diario", luis, null).getBody());
        // Ni pisarla ni borrarla desde otra cuenta
        pedir(HttpMethod.POST, "/api/nutricion/guardar", luis, Map.of("id", id, "nombre", "Cambiada", "calorias", 1));
        assertEquals("Arroz", comidas.findById(id).orElseThrow().getNombre());
        assertEquals(403, estado(HttpMethod.DELETE, "/api/nutricion/borrar/" + id, luis, null));
        assertEquals(200, estado(HttpMethod.DELETE, "/api/nutricion/borrar/" + id, ana, null));
        assertEquals(200, estado(HttpMethod.POST, "/api/nutricion/objetivo", ana, Map.of("objetivo", 1800.0)));
        assertTrue(pedir(HttpMethod.GET, "/api/nutricion/objetivo", ana, null).getBody().contains("1800"));
        assertTrue(pedir(HttpMethod.GET, "/api/nutricion/objetivo", luis, null).getBody().contains("2000"));
        assertEquals(200, ver("/api/nutricion/semanal", ana));
    }

    @Test
    void cadaUnoTieneSuRegistroDeSueno() throws Exception {
        var r = pedir(HttpMethod.POST, "/api/sueno/guardar", ana, Map.of("usuarioId", luis.getIdUsuario(), "horaInicio", "23:00", "horaFin", "07:00"));
        JsonNode registro = json.readTree(r.getBody());
        assertEquals(8.0, registro.get("horasDormidas").asDouble());
        assertEquals(ana.getIdUsuario(), registro.get("usuarioId").asLong());
        assertEquals("[]", pedir(HttpMethod.GET, "/api/sueno/hoy", luis, null).getBody());
        assertEquals(403, estado(HttpMethod.DELETE, "/api/sueno/borrar/" + registro.get("id"), luis, null));
        assertEquals(200, estado(HttpMethod.DELETE, "/api/sueno/borrar/" + registro.get("id"), ana, null));
    }

    private ResponseEntity<String> publicar(Usuario quien, String archivo) {
        var formulario = new LinkedMultiValueMap<String, Object>();
        formulario.add("texto", "Hola");
        formulario.add("foto", new ByteArrayResource(new byte[]{1, 2, 3}) {
            @Override public String getFilename() { return archivo; }
        });
        return pedir(HttpMethod.POST, "/api/social/publicar", quien, formulario);
    }

    @Test
    void soloSeSubenImagenesConNombrePropio() throws Exception {
        assertEquals(415, publicar(ana, "pagina.html").getStatusCode().value());
        var r = publicar(ana, "../../fuera.jpg");
        assertEquals(200, r.getStatusCode().value());
        String url = json.readTree(r.getBody()).get("urlImagen").asText();
        assertTrue(url.matches("/uploads/[0-9a-f-]{36}\\.jpg"), url);
        assertEquals(200, ver(url, null));
        assertEquals(401, ver("/uploads/fotos/x.jpg", null));
        assertEquals(403, ver("/uploads/fotos/x.jpg", ana));
    }

    @Test
    void sinClaveDeIaAvisaEnVezDeFallar() {
        assertEquals(503, estado(HttpMethod.POST, "/api/nutricion/buscar", ana, Map.of("consulta", "manzana")));
        assertEquals(400, estado(HttpMethod.POST, "/api/nutricion/buscar", ana, Map.of("consulta", "")));
    }

    @Test
    void quienNoPagaNoEntra() {
        ana.setEstadoPago(EstadoPago.IMPAGADO);
        usuarios.save(ana);
        assertEquals(403, ver("/api/usuarios/me", ana));
    }

    @Test
    void elTokenNecesitaUnaClaveLarga() {
        assertThrows(IllegalStateException.class, () -> new JwtUtil("", 1));
        assertFalse(new JwtUtil("otra-clave-distinta-0123456789abcdef", 1).validarToken(jwt.generarToken("a@example.com", "ADMIN")));
        assertFalse(jwt.validarToken(new JwtUtil("clave-solo-para-pruebas-0123456789abcdef", -1).generarToken("a@example.com", "ADMIN")));
    }

    private WebSocketSession chat(Usuario quien, BlockingQueue<String> recibidos) throws Exception {
        WebSocketHttpHeaders cabeceras = new WebSocketHttpHeaders();
        if (quien != null) cabeceras.setBearerAuth(jwt.generarToken(quien.getEmail(), quien.getRol().name()));
        return new StandardWebSocketClient().execute(new TextWebSocketHandler() {
            @Override protected void handleTextMessage(WebSocketSession s, TextMessage m) { recibidos.add(m.getPayload()); }
        }, cabeceras, URI.create("ws://localhost:" + puerto + "/ws/chat?userId=1")).get(5, TimeUnit.SECONDS);
    }

    @Test
    void enElChatNadieSeHacePasarPorOtro() throws Exception {
        assertThrows(Exception.class, () -> chat(null, new ArrayBlockingQueue<>(1)));
        var delCoach = new ArrayBlockingQueue<String>(5);
        try (var c = chat(coach, delCoach); var a = chat(ana, new ArrayBlockingQueue<>(5)); var l = chat(luis, new ArrayBlockingQueue<>(5))) {
            TimeUnit.MILLISECONDS.sleep(300);
            // Luis dice ser Ana: se descarta, porque ese entrenador no es el suyo
            l.sendMessage(new TextMessage(mensaje(ana, coach, "falso")));
            a.sendMessage(new TextMessage(mensaje(ana, coach, "hola")));
            String recibido = delCoach.poll(5, TimeUnit.SECONDS);
            assertNotNull(recibido);
            assertEquals("hola", json.readTree(recibido).get("contenido").asText());
            assertEquals(ana.getIdUsuario(), json.readTree(recibido).at("/emisor/idUsuario").asLong());
            assertNull(delCoach.poll(500, TimeUnit.MILLISECONDS));
        }
        assertTrue(mensajes.findAll().stream().noneMatch(m -> m.getContenido().equals("falso")));
    }

    private String mensaje(Usuario de, Usuario para, String texto) throws Exception {
        return json.writeValueAsString(Map.of("emisorId", de.getIdUsuario(), "receptorId", para.getIdUsuario(), "contenido", texto));
    }
}
