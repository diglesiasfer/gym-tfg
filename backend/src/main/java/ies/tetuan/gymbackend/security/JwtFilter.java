package ies.tetuan.gymbackend.security;

import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import ies.tetuan.gymbackend.entity.EstadoPago;
import ies.tetuan.gymbackend.entity.Usuario;
import ies.tetuan.gymbackend.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Optional;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UsuarioRepository usuarioRepository; // <-- EL PORTERO AHORA TIENE ACCESO A LA BD

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            if (jwtUtil.validarToken(token)) {
                String email = jwtUtil.extraerEmail(token);

                // 👇 COMPROBACIÓN SÚPER LIMPIA CON EL NUEVO ENUM 👇
                Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);

                if (usuarioOpt.isPresent()) {
                    EstadoPago estado = usuarioOpt.get().getEstadoPago();

                    // Si paga su cuota O es un trabajador del gimnasio, le abrimos la puerta
                    if (estado == EstadoPago.AL_DIA || estado == EstadoPago.TRABAJADOR) {

                        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(email, null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + usuarioOpt.get().getRol().name())));
                        SecurityContextHolder.getContext().setAuthentication(auth);

                    } else {
                        // ❌ Recibo impagado
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN); // 403
                        response.getWriter().write("Acceso denegado: Recibo impagado");
                        return; // Cortamos la petición
                    }
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}