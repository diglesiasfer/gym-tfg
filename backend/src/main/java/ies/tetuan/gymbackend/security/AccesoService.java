package ies.tetuan.gymbackend.security;

import ies.tetuan.gymbackend.entity.Rol;
import ies.tetuan.gymbackend.entity.Rutina;
import ies.tetuan.gymbackend.entity.Usuario;
import ies.tetuan.gymbackend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Comprueba de quién son los datos. El rol se comprueba antes, en SecurityConfig. */
@Service
public class AccesoService {

    private final UsuarioRepository usuarioRepo;

    public AccesoService(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    public Usuario actual(Authentication auth) {
        return usuarioRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    public Usuario usuario(Long id) {
        return usuarioRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public boolean esMio(Long idPropietario, Usuario yo) {
        return yo.getIdUsuario().equals(idPropietario);
    }

    public void exigir(boolean permitido) {
        if (!permitido) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    public boolean esClienteDe(Usuario cliente, Usuario coach) {
        return cliente != null && cliente.getEntrenadorAsignado() != null
                && esMio(cliente.getEntrenadorAsignado().getIdUsuario(), coach);
    }

    /** Devuelve el cliente solo si quien pregunta es su entrenador. */
    public Usuario clienteDe(Long idCliente, Authentication auth) {
        Usuario cliente = usuario(idCliente);
        exigir(esClienteDe(cliente, actual(auth)));
        return cliente;
    }

    /** Un entrenador puede copiar sus rutinas y las de sus clientes. */
    public boolean puedeCopiar(Rutina rutina, Usuario coach) {
        return esMio(rutina.getCreador().getIdUsuario(), coach)
                || esClienteDe(rutina.getCreador(), coach)
                || esClienteDe(rutina.getClienteAsignado(), coach);
    }

    /** El chat es entre un cliente y su entrenador. */
    public boolean puedenHablar(Usuario a, Usuario b) {
        return esClienteDe(a, b) || esClienteDe(b, a);
    }

    /** Recepción gestiona clientes; solo un administrador puede tocar otras cuentas. */
    public Usuario gestionable(Long id, Authentication auth) {
        Usuario objetivo = usuario(id);
        exigir(objetivo.getRol() == Rol.CLIENTE || actual(auth).getRol() == Rol.ADMIN);
        return objetivo;
    }
}
