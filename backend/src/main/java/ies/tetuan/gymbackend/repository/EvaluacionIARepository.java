package ies.tetuan.gymbackend.repository;

import ies.tetuan.gymbackend.entity.EvaluacionIA;
import ies.tetuan.gymbackend.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvaluacionIARepository extends JpaRepository<EvaluacionIA, Long> {
    // 👇 NUEVO: Spring creará automáticamente la consulta SQL para traer la última foto primero
    List<EvaluacionIA> findByUsuarioOrderByFechaEvaluacionDesc(Usuario usuario);
}