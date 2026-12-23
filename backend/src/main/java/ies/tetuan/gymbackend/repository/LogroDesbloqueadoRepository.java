package ies.tetuan.gymbackend.repository;

import ies.tetuan.gymbackend.entity.LogroDesbloqueado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogroDesbloqueadoRepository extends JpaRepository<LogroDesbloqueado, Long> {
    // Spring busca automáticamente los logros de un usuario específico
    List<LogroDesbloqueado> findByUsuario(ies.tetuan.gymbackend.entity.Usuario usuario);
}