package ies.tetuan.gymbackend.repository;

import ies.tetuan.gymbackend.entity.ObjetivoVolumen;
import ies.tetuan.gymbackend.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ObjetivoVolumenRepository extends JpaRepository<ObjetivoVolumen, Long> {
    List<ObjetivoVolumen> findByUsuario(Usuario usuario);
    Optional<ObjetivoVolumen> findByUsuarioAndMusculo(Usuario usuario, String musculo);
}