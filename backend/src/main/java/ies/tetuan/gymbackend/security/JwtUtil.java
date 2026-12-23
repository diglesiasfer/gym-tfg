package ies.tetuan.gymbackend.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private static final int LONGITUD_MINIMA = 32;

    private final Key key;
    private final Duration duracion;

    public JwtUtil(@Value("${jwt.secret}") String secreto, @Value("${jwt.duracion-horas}") long horas) {
        if (secreto.length() < LONGITUD_MINIMA) {
            throw new IllegalStateException("Falta JWT_SECRET o tiene menos de " + LONGITUD_MINIMA + " caracteres. Mira .env.example");
        }
        this.key = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.duracion = Duration.ofHours(horas);
    }

    // Este método crea la pulsera VIP
    public String generarToken(String email, String rol) {
        return Jwts.builder()
                .setSubject(email) // ¿A quién le pertenece?
                .claim("rol", rol) // ¿Es admin, entrenador o cliente?
                .setIssuedAt(new Date()) // Fecha de creación
                .setExpiration(Date.from(Instant.now().plus(duracion)))
                .signWith(key, SignatureAlgorithm.HS256) // Firma criptográfica
                .compact();
    }
    // Lee la pulsera y saca el email del usuario
    public String extraerEmail(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getSubject();
    }

    // Comprueba que la pulsera es nuestra y no está caducada
    public boolean validarToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false; // Si falla la firma o está caducado, devuelve falso
        }
    }
}