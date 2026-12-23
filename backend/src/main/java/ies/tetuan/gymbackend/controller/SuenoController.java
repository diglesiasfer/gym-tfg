package ies.tetuan.gymbackend.controller;

import ies.tetuan.gymbackend.security.AccesoService;
import org.springframework.security.core.Authentication;
import ies.tetuan.gymbackend.entity.RegistroSueno;
import ies.tetuan.gymbackend.repository.RegistroSuenoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/sueno")
public class SuenoController {

    @Autowired
    private RegistroSuenoRepository suenoRepo;
    @Autowired
    private AccesoService acceso;

    @PostMapping("/guardar")
    public ResponseEntity<?> guardar(@RequestBody RegistroSueno registro, Authentication auth) {
        registro.setId(null);
        registro.setUsuarioId(acceso.actual(auth).getIdUsuario());
        registro.setFecha(LocalDate.now());
        double horas = calcularHoras(registro.getHoraInicio(), registro.getHoraFin());
        registro.setHorasDormidas(horas);
        return ResponseEntity.ok(suenoRepo.save(registro));
    }

    @GetMapping("/semanal")
    public List<RegistroSueno> getSemanal(Authentication auth) {
        LocalDate hace7dias = LocalDate.now().minusDays(6);
        return suenoRepo.findByUsuarioIdAndFechaAfter(acceso.actual(auth).getIdUsuario(), hace7dias);
    }

    @GetMapping("/hoy")
    public List<RegistroSueno> getHoy(Authentication auth) {
        return suenoRepo.findAllByUsuarioIdAndFecha(acceso.actual(auth).getIdUsuario(), LocalDate.now());
    }

    private double calcularHoras(String inicio, String fin) {
        try {
            String[] i = inicio.split(":");
            String[] f = fin.split(":");
            int minInicio = Integer.parseInt(i[0]) * 60 + Integer.parseInt(i[1]);
            int minFin = Integer.parseInt(f[0]) * 60 + Integer.parseInt(f[1]);
            if (minFin < minInicio) minFin += 1440; // pasó medianoche
            return Math.round((minFin - minInicio) / 60.0 * 10.0) / 10.0;
        } catch (Exception e) {
            return 0;
        }
    }

    @DeleteMapping("/borrar/{id}")
    public ResponseEntity<?> borrar(@PathVariable Long id, Authentication auth) {
        RegistroSueno registro = suenoRepo.findById(id).orElse(null);
        if (registro == null) return ResponseEntity.notFound().build();
        acceso.exigir(acceso.esMio(registro.getUsuarioId(), acceso.actual(auth)));
        suenoRepo.delete(registro);
        return ResponseEntity.ok().build();
    }
}