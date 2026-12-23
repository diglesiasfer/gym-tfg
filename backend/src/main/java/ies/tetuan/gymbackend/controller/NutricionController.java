package ies.tetuan.gymbackend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import ies.tetuan.gymbackend.entity.Comida;
import ies.tetuan.gymbackend.entity.Usuario;
import ies.tetuan.gymbackend.repository.ComidaRepository;
import ies.tetuan.gymbackend.repository.UsuarioRepository;
import ies.tetuan.gymbackend.security.AccesoService;
import ies.tetuan.gymbackend.service.BuscadorAlimentosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/nutricion")
public class NutricionController {

    @Autowired private ComidaRepository comidaRepo;
    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private AccesoService acceso;
    @Autowired private BuscadorAlimentosService buscador;

    @PostMapping("/buscar")
    public JsonNode buscar(@RequestBody Map<String, String> body) {
        return buscador.buscar(body.getOrDefault("consulta", ""));
    }

    @PostMapping("/guardar")
    public ResponseEntity<?> guardarComida(@RequestBody Comida comida, Authentication auth) {
        comida.setId(null); // Siempre crea una nueva: no se puede pisar la de otra persona
        comida.setUsuario(acceso.actual(auth));
        comida.setFecha(LocalDate.now());
        return ResponseEntity.ok(comidaRepo.save(comida));
    }

    @GetMapping("/diario")
    public List<Comida> getDiario(Authentication auth) {
        return comidaRepo.findByUsuario_IdUsuarioAndFecha(acceso.actual(auth).getIdUsuario(), LocalDate.now());
    }

    @DeleteMapping("/borrar/{id}")
    public ResponseEntity<?> borrarComida(@PathVariable Long id, Authentication auth) {
        Comida comida = comidaRepo.findById(id).orElse(null);
        if (comida == null) return ResponseEntity.notFound().build();
        acceso.exigir(comida.getUsuario() != null
                && acceso.esMio(comida.getUsuario().getIdUsuario(), acceso.actual(auth)));
        comidaRepo.delete(comida);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/semanal")
    public List<Object[]> getSemanal(Authentication auth) {
        LocalDate hace7dias = LocalDate.now().minusDays(6);
        return comidaRepo.caloriasUltimos7Dias(acceso.actual(auth).getIdUsuario(), hace7dias);
    }

    @PostMapping("/objetivo")
    public ResponseEntity<?> guardarObjetivo(@RequestBody Map<String, Double> body, Authentication auth) {
        Usuario usuario = acceso.actual(auth);
        usuario.setObjetivoCalorias(body.get("objetivo"));
        usuarioRepo.save(usuario);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/objetivo")
    public ResponseEntity<?> getObjetivo(Authentication auth) {
        Usuario usuario = acceso.actual(auth);
        double objetivo = usuario.getObjetivoCalorias() != null ? usuario.getObjetivoCalorias() : 2000.0;
        return ResponseEntity.ok(Map.of("objetivo", objetivo));
    }
}
