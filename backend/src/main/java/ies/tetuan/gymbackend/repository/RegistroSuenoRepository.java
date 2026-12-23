package ies.tetuan.gymbackend.repository;

import ies.tetuan.gymbackend.entity.RegistroSueno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegistroSuenoRepository extends JpaRepository<RegistroSueno, Long> {
    List<RegistroSueno> findByUsuarioIdAndFechaAfter(Long usuarioId, LocalDate desde);
    Optional<RegistroSueno> findByUsuarioIdAndFecha(Long usuarioId, LocalDate fecha);
    List<RegistroSueno> findAllByUsuarioIdAndFecha(Long usuarioId, LocalDate fecha);
}