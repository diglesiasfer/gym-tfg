package ies.tetuan.gymbackend.repository;

import ies.tetuan.gymbackend.entity.Comida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ComidaRepository extends JpaRepository<Comida, Long> {

    List<Comida> findByUsuario_IdUsuarioAndFecha(Long usuarioId, LocalDate fecha);

    @Query("SELECT c.fecha, SUM(c.calorias) FROM Comida c WHERE c.usuario.idUsuario = :usuarioId AND c.fecha >= :desde GROUP BY c.fecha ORDER BY c.fecha")
    List<Object[]> caloriasUltimos7Dias(@Param("usuarioId") Long usuarioId, @Param("desde") LocalDate desde);
}