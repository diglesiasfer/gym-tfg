package ies.tetuan.gymbackend.repository;

import ies.tetuan.gymbackend.entity.HistorialEntrenamiento;
import ies.tetuan.gymbackend.entity.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface HistorialEntrenamientoRepository extends JpaRepository<HistorialEntrenamiento, Long> {

    // SOLUCIÓN AL N+1: Le decimos a Hibernate que traiga el historial, las series y los ejercicios en 1 sola consulta SQL
    @EntityGraph(attributePaths = {"setsRealizados", "setsRealizados.ejercicio"})
    List<HistorialEntrenamiento> findByClienteOrderByFechaDesc(Usuario cliente);

    @EntityGraph(attributePaths = {"setsRealizados", "setsRealizados.ejercicio"})
    Optional<HistorialEntrenamiento> findFirstByClienteOrderByFechaDesc(Usuario cliente);

    // SOLUCIÓN AL "Full Table Scan": Filtramos directamente en MySQL por email
    @EntityGraph(attributePaths = {"setsRealizados", "setsRealizados.ejercicio"})
    @Query("SELECT h FROM HistorialEntrenamiento h WHERE h.cliente.email = :email ORDER BY h.fecha DESC")
    List<HistorialEntrenamiento> findByClienteEmailEager(@Param("email") String email);

    // SOLUCIÓN AL "Full Table Scan": Filtramos directamente en MySQL por el ID del usuario
    @EntityGraph(attributePaths = {"setsRealizados", "setsRealizados.ejercicio"})
    @Query("SELECT h FROM HistorialEntrenamiento h WHERE h.cliente.idUsuario = :id ORDER BY h.fecha DESC")
    List<HistorialEntrenamiento> findByClienteIdEager(@Param("id") Long id);

    // Consulta específica ultra-rápida para el Mapa de Calor (Filtrada por fecha en BD)
    @EntityGraph(attributePaths = {"setsRealizados", "setsRealizados.ejercicio"})
    @Query("SELECT h FROM HistorialEntrenamiento h WHERE h.cliente = :cliente AND h.fecha >= :fechaInicio")
    List<HistorialEntrenamiento> findByClienteAndFechaAfterEager(@Param("cliente") Usuario cliente, @Param("fechaInicio") LocalDate fechaInicio);
}