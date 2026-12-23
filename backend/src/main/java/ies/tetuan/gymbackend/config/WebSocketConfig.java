package ies.tetuan.gymbackend.config;

import ies.tetuan.gymbackend.websocket.ChatWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // Abrimos la ruta "ws://localhost:8080/ws/chat"
        // Exige haber iniciado sesión: el token va en la cabecera Authorization
        registry.addHandler(chatWebSocketHandler, "/ws/chat");
    }
}