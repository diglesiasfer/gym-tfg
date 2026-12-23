package ies.tetuan.gymbackend.repository;

import ies.tetuan.gymbackend.entity.Rol;
import ies.tetuan.gymbackend.entity.Usuario; // Asegúrate de que coincida con tu paquete
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Al extender JpaRepository, Spring ya nos regala métodos como:
    // save(), findAll(), findById(), deleteById()... ¡Sin programar nada!
    Optional<Usuario> findByEmail(String email);
    boolean existsByRol(Rol rol);
}