package ies.tetuan.gymbackend.config;

import ies.tetuan.gymbackend.entity.EstadoPago;
import ies.tetuan.gymbackend.entity.Rol;
import ies.tetuan.gymbackend.entity.Usuario;
import ies.tetuan.gymbackend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Crea el primer administrador, ya que nadie puede registrarse sin haber entrado. */
@Component
public class AdminInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminInitializer(UsuarioRepository usuarioRepo, PasswordEncoder passwordEncoder,
                            @Value("${admin.email}") String email, @Value("${admin.password}") String password) {
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (email.isBlank() || password.isBlank() || usuarioRepo.existsByRol(Rol.ADMIN)) return;
        Usuario admin = new Usuario();
        admin.setNombre("Administrador");
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRol(Rol.ADMIN);
        admin.setEstadoPago(EstadoPago.TRABAJADOR);
        admin.setOcultoEnRanking(true);
        usuarioRepo.save(admin);
    }
}
