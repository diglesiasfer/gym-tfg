package ies.tetuan.gymbackend.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // 👈 NUEVO
import org.springframework.security.crypto.password.PasswordEncoder; // 👈 NUEVO
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    // 👇 1. CREAMOS LA HERRAMIENTA QUE ENCRIPTARÁ LAS CONTRASEÑAS
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Sin iniciar sesión
                        .requestMatchers("/api/usuarios/login", "/error").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // Las fotos del análisis físico son privadas; las del muro no
                        .requestMatchers("/uploads/fotos/**").denyAll()
                        .requestMatchers("/uploads/**").permitAll()

                        // Dueño del gimnasio
                        .requestMatchers("/api/usuarios/admin/**", "/api/logros/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/usuarios", "/api/historial", "/api/evaluaciones", "/api/logros/desbloquear").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/ejercicios/**", "/api/social").hasRole("ADMIN")
                        // Recepción
                        .requestMatchers("/api/usuarios/staff/**", "/api/clases/staff/**").hasAnyRole("STAFF", "ADMIN")
                        // Entrenadores: además, solo con sus propios clientes (ver AccesoService)
                        .requestMatchers("/api/coach/**", "/api/entrenamientos/coach/**", "/api/usuarios/mis-clientes").hasRole("ENTRENADOR")
                        // Clientes
                        .requestMatchers("/api/usuarios/contratar/**").hasRole("CLIENTE")

                        .anyRequest().authenticated()
                )
                // 401 sin sesión válida; 403 queda para quien ha entrado pero no tiene permiso
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}