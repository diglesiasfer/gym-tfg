package ies.tetuan.gymbackend.config;

import ies.tetuan.gymbackend.entity.CategoriaDificultad;
import ies.tetuan.gymbackend.entity.LogroCatalogo;
import ies.tetuan.gymbackend.repository.LogroCatalogoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class LogrosInitializer implements CommandLineRunner {

    @Autowired
    private LogroCatalogoRepository logroRepo;

    @Override
    public void run(String... args) throws Exception {
        // Solo inyectamos si la tabla está completamente vacía
        if (logroRepo.count() == 0) {
            System.out.println("💎 INYECTANDO CATÁLOGO DE LOGROS EN LA BASE DE DATOS...");

            List<LogroCatalogo> logrosIniciales = Arrays.asList(
                    // ==========================================
                    // 🟤 GEMAS DE BRONCE (15 Logros - Fáciles)
                    // ==========================================
                    crearLogro("El Primer Paso", "Completa tu primer entrenamiento en la app.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("Día de Piernas", "Registra tu primer entrenamiento donde el músculo principal sea la pierna.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("Sesión Sólida", "Entrena durante más de 30 minutos seguidos.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("Semana Perfecta", "Entrena al menos 3 días en una misma semana.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("La Barra Vacía", "Registra tu primer Press de Banca, Sentadilla o Peso Muerto.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("Peso Pluma", "Alcanza 40 kg de 1RM en Press de Banca.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("Calentando Motores", "Mueve 2.000 kg de tonelaje en una sola sesión.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("El Arquitecto", "Crea y guarda tu primera plantilla de rutina personalizada.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("Punto de Partida", "Registra tu primera medida corporal en el Avatar.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("Conociendo tu Cuerpo", "Registra medidas en 3 partes distintas del cuerpo.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("Dedicación Inicial", "Completa 5 entrenamientos en total.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("Fuerza Base: Sentadilla", "Alcanza 60 kg de 1RM en Sentadilla libre.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("Fuerza Base: Peso Muerto", "Alcanza 60 kg de 1RM en Peso Muerto.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("Volumen Principiante", "Acumula 500 repeticiones totales en tu historial.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),
                    crearLogro("Simetría Básica", "Registra medidas en 5 partes del cuerpo distintas.", CategoriaDificultad.BRONCE, "rango_gema_bronce.png"),

                    // ==========================================
                    // ⚪ GEMAS DE PLATA (9 Logros - Medios)
                    // ==========================================
                    crearLogro("Hábito Formado", "Mantén una racha de 4 semanas seguidas entrenando.", CategoriaDificultad.PLATA, "rango_gema_plata.png"),
                    crearLogro("Centurión Diario", "Completa 50 entrenamientos en total.", CategoriaDificultad.PLATA, "rango_gema_plata.png"),
                    crearLogro("El Primer Disco", "Alcanza 60 kg de 1RM en Press de Banca.", CategoriaDificultad.PLATA, "rango_gema_plata.png"),
                    crearLogro("Fuerza Intermedia", "Alcanza 100 kg de 1RM en Sentadilla.", CategoriaDificultad.PLATA, "rango_gema_plata.png"),
                    crearLogro("Máquina de Trabajo", "Mueve 5.000 kg de tonelaje en una sola sesión.", CategoriaDificultad.PLATA, "rango_gema_plata.png"),
                    crearLogro("Mil Repeticiones", "Acumula 1.000 repeticiones totales en tu historial.", CategoriaDificultad.PLATA, "rango_gema_plata.png"),
                    crearLogro("Cuerpo Completo", "Registra ejercicios de pecho, espalda, piernas y brazos en la misma semana.", CategoriaDificultad.PLATA, "rango_gema_plata.png"),
                    crearLogro("El Metódico", "Actualiza tus medidas corporales en 5 días distintos.", CategoriaDificultad.PLATA, "rango_gema_plata.png"),
                    crearLogro("Espalda de Hierro", "Alcanza 100 kg de 1RM en Peso Muerto.", CategoriaDificultad.PLATA, "rango_gema_plata.png"),

                    // ==========================================
                    // 🟡 GEMAS DE ORO (5 Logros - Difíciles)
                    // ==========================================
                    crearLogro("Estilo de Vida", "Mantén una racha de 12 semanas (3 meses) seguidas.", CategoriaDificultad.ORO, "rango_gema_oro.png"),
                    crearLogro("El Muro de los 100", "Alcanza los míticos 100 kg de 1RM en Press de Banca.", CategoriaDificultad.ORO, "rango_gema_oro.png"),
                    crearLogro("Levantador Pesado", "Alcanza 140 kg de 1RM en Peso Muerto.", CategoriaDificultad.ORO, "rango_gema_oro.png"),
                    crearLogro("Bestia del Volumen", "Mueve 12.000 kg en una sola sesión.", CategoriaDificultad.ORO, "rango_gema_oro.png"),
                    crearLogro("Culturista", "Demuestra crecimiento (aumento de cm) en al menos 2 zonas musculares respecto a tu Día 1.", CategoriaDificultad.ORO, "rango_gema_oro.png"),

                    // ==========================================
                    // 💎 GEMAS DE DIAMANTE (3 Logros - Muy Difíciles)
                    // ==========================================
                    crearLogro("Un Año de Acero", "Mantén una racha de 52 semanas seguidas sin fallar.", CategoriaDificultad.DIAMANTE, "rango_gema_diamante.png"),
                    crearLogro("Club de los 3 Platos", "Alcanza 140 kg en Banca, 180 kg en Sentadilla o 220 kg en Peso Muerto.", CategoriaDificultad.DIAMANTE, "rango_gema_diamante.png"),
                    crearLogro("Atlas", "Mueve 100.000 kg acumulados a lo largo de tu vida en la app.", CategoriaDificultad.DIAMANTE, "rango_gema_diamante.png"),

                    // ==========================================
                    // 🌌 GEMA ÉLITE (1 Logro - El 1%)
                    // ==========================================
                    crearLogro("El Hombre Simétrico", "Completa 500 entrenos, supera marcas avanzadas y actualiza proporciones durante un año.", CategoriaDificultad.ELITE, "rango_gema_elite.png")
            );

            logroRepo.saveAll(logrosIniciales);
            System.out.println("✅ ¡Catálogo de logros inyectado con éxito!");
        } else {
            System.out.println("⚡ El catálogo de logros ya existe. Saltando inyección.");
        }
    }

    // Función auxiliar para no escribir tanto código arriba
    private LogroCatalogo crearLogro(String nombre, String descripcion, CategoriaDificultad dificultad, String iconoUrl) {
        LogroCatalogo l = new LogroCatalogo();
        l.setNombre(nombre);
        l.setDescripcion(descripcion);
        l.setDificultad(dificultad);
        l.setIconoUrl(iconoUrl);
        return l;
    }
}