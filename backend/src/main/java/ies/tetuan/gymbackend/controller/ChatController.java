package ies.tetuan.gymbackend.controller;

import ies.tetuan.gymbackend.entity.MensajeChat;
import ies.tetuan.gymbackend.entity.Usuario;
import ies.tetuan.gymbackend.repository.MensajeChatRepository;
import ies.tetuan.gymbackend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    @Autowired private MensajeChatRepository chatRepo;
    @Autowired private UsuarioRepository usuarioRepo;

    @GetMapping("/historial/{idCoach}")
    public List<MensajeChat> obtenerHistorial(@PathVariable Long idCoach, Authentication auth) {
        Usuario yo = usuarioRepo.findByEmail(auth.getName()).orElseThrow();

        return chatRepo.findAll().stream()
                .filter(m -> (m.getEmisor().getIdUsuario().equals(yo.getIdUsuario()) && m.getReceptor().getIdUsuario().equals(idCoach)) ||
                        (m.getEmisor().getIdUsuario().equals(idCoach) && m.getReceptor().getIdUsuario().equals(yo.getIdUsuario())))
                .sorted((m1, m2) -> m1.getFechaEnvio().compareTo(m2.getFechaEnvio()))
                .collect(Collectors.toList());
    }
}