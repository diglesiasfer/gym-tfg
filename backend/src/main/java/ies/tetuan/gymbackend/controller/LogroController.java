package ies.tetuan.gymbackend.controller;

import ies.tetuan.gymbackend.entity.LogroCatalogo;
import ies.tetuan.gymbackend.entity.LogroDesbloqueado;
import ies.tetuan.gymbackend.entity.Usuario;
import ies.tetuan.gymbackend.repository.LogroCatalogoRepository;
import ies.tetuan.gymbackend.repository.LogroDesbloqueadoRepository;
import ies.tetuan.gymbackend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logros")
public class LogroController {

    @Autowired private LogroCatalogoRepository catalogoRepository;
    @Autowired private LogroDesbloqueadoRepository desbloqueadoRepository;
    @Autowired private UsuarioRepository usuarioRepo;

    // 1. OBTENER CATÁLOGO (Usado por Cliente y Admin)
    @GetMapping("/catalogo")
    public List<LogroCatalogo> obtenerCatalogo() {
        return catalogoRepository.findAll();
    }

    // 2. CREAR NUEVO LOGRO (Solo Admin)
    @PostMapping("/admin/crear")
    public ResponseEntity<LogroCatalogo> crearLogroAdmin(@RequestBody LogroCatalogo nuevoLogro) {
        return ResponseEntity.ok(catalogoRepository.save(nuevoLogro));
    }

    // 3. DESBLOQUEAR LOGRO (Para Cliente internamente)
    @PostMapping("/desbloquear")
    public LogroDesbloqueado desbloquearLogro(@RequestBody LogroDesbloqueado desbloqueo) {
        return desbloqueadoRepository.save(desbloqueo);
    }

    // 4. VER MIS LOGROS (Para Cliente)
    @GetMapping("/mis-logros")
    public ResponseEntity<List<LogroDesbloqueado>> obtenerMisLogros(Authentication auth) {
        Usuario usuario = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
        return ResponseEntity.ok(desbloqueadoRepository.findByUsuario(usuario));
    }
}