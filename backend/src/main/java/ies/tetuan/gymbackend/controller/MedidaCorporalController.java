package ies.tetuan.gymbackend.controller;

import ies.tetuan.gymbackend.entity.MedidaCorporal;
import ies.tetuan.gymbackend.entity.Usuario;
import ies.tetuan.gymbackend.repository.MedidaCorporalRepository;
import ies.tetuan.gymbackend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/medidas")
public class MedidaCorporalController {

    @Autowired private MedidaCorporalRepository medidaRepo;
    @Autowired private UsuarioRepository usuarioRepo;

    // 👇 INYECTAMOS AL JUEZ AQUÍ
    @Autowired private ies.tetuan.gymbackend.service.LogroEvaluatorService logroService;

    @GetMapping
    public ResponseEntity<List<MedidaCorporal>> obtenerMisMedidas(Authentication auth) {
        Usuario usuario = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
        return ResponseEntity.ok(medidaRepo.findByUsuarioOrderByFechaAsc(usuario));
    }

    @PostMapping
    public ResponseEntity<?> guardarMedida(@RequestBody MedidaCorporal peticion, Authentication auth) {
        Usuario usuario = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
        peticion.setIdMedida(null);
        peticion.setUsuario(usuario);

        if (peticion.getFecha() == null) {
            peticion.setFecha(java.time.LocalDateTime.now());
        }

        // 👇 LA SOLUCIÓN AL BUG DEL PESO 👇
        // Si la zona es el Peso Corporal, actualizamos la ficha maestra del usuario
        if (peticion.getZona() != null && peticion.getZona().equalsIgnoreCase("Peso Corporal")) {
            usuario.setPeso(peticion.getMedidaCm());
            usuarioRepo.save(usuario); // Guardamos la ficha actualizada
        }

        MedidaCorporal guardada = medidaRepo.save(peticion);

        // EL JUEZ EVALÚA LAS MEDIDAS AL GUARDAR
        List<ies.tetuan.gymbackend.entity.LogroCatalogo> nuevosLogros = logroService.evaluarLogrosMedidas(usuario);

        Map<String, Object> respuesta = new java.util.HashMap<>();
        respuesta.put("medida", guardada);
        respuesta.put("nuevosLogros", nuevosLogros);

        return ResponseEntity.ok(respuesta);
    }}