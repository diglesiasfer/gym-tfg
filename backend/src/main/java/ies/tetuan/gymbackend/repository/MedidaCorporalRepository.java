package ies.tetuan.gymbackend.repository;

import ies.tetuan.gymbackend.entity.MedidaCorporal;
import ies.tetuan.gymbackend.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedidaCorporalRepository extends JpaRepository<MedidaCorporal, Long> {
    // Spring nos regala este método solo con nombrarlo bien. Nos devuelve las medidas ordenadas de más vieja a más nueva.
    List<MedidaCorporal> findByUsuarioOrderByFechaAsc(Usuario usuario);
}