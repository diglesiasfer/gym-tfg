package ies.tetuan.gymbackend.websocket;

import ies.tetuan.gymbackend.security.AccesoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import ies.tetuan.gymbackend.dto.MensajeChatDto;
import ies.tetuan.gymbackend.entity.MensajeChat;
import ies.tetuan.gymbackend.entity.Usuario;
import ies.tetuan.gymbackend.repository.MensajeChatRepository;
import ies.tetuan.gymbackend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private MensajeChatRepository mensajeRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AccesoService acceso;

    private final Map<Long, WebSocketSession> sesionesActivas = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // Quién es lo dice el token de la conexión, no un número en la URL
        Usuario usuario = usuarioDe(session);
        if (usuario == null) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        sesionesActivas.put(usuario.getIdUsuario(), session);
    }

    private Usuario usuarioDe(WebSocketSession session) {
        return session.getPrincipal() == null ? null
                : usuarioRepository.findByEmail(session.getPrincipal().getName()).orElse(null);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            // 1. Leemos el mensaje del cliente
            MensajeChatDto dto = objectMapper.readValue(message.getPayload(), MensajeChatDto.class);

            // 2. Buscamos a los usuarios
            Usuario emisor = usuarioDe(session);
            Usuario receptor = usuarioRepository.findById(dto.getReceptorId()).orElse(null);

            if (emisor != null && receptor != null && acceso.puedenHablar(emisor, receptor)) {
                // 3. Guardamos en Base de Datos
                MensajeChat nuevoMensaje = new MensajeChat();
                nuevoMensaje.setEmisor(emisor);
                nuevoMensaje.setReceptor(receptor);
                nuevoMensaje.setContenido(dto.getContenido());
                mensajeRepository.save(nuevoMensaje);

                // 4. Se lo enviamos al receptor si está conectado
                WebSocketSession sesionReceptor = sesionesActivas.get(dto.getReceptorId());
                if (sesionReceptor != null && sesionReceptor.isOpen()) {

                    // SOLUCIÓN: Creamos un "paquete" a medida en lugar de enviar toda la entidad JPA
                    Map<String, Object> emisorInfo = new HashMap<>();
                    emisorInfo.put("idUsuario", emisor.getIdUsuario());

                    Map<String, Object> paqueteRespuesta = new HashMap<>();
                    paqueteRespuesta.put("emisor", emisorInfo);
                    paqueteRespuesta.put("contenido", dto.getContenido());

                    String mensajeJson = objectMapper.writeValueAsString(paqueteRespuesta);
                    sesionReceptor.sendMessage(new TextMessage(mensajeJson));
                }
            } else {
                System.out.println("⚠️ Mensaje rechazado: el chat es solo entre un cliente y su entrenador.");
            }
        } catch (Exception e) {
            // Si algo falla, lo pintamos en la consola, pero ¡NO desconectamos al usuario!
            System.err.println("❌ Error procesando el mensaje del chat: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sesionesActivas.values().remove(session);
        System.out.println("🔴 Una sesión de chat se ha cerrado.");
    }
}