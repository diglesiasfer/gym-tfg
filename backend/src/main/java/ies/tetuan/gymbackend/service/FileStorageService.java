package ies.tetuan.gymbackend.service;

import java.util.Locale;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final String CARPETA = "uploads/";
    private static final String PRIVADAS = "fotos/"; // Análisis físico: no se sirven por web
    private static final Set<String> EXTENSIONES = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif", ".heic");

    private final String uploadDir = CARPETA + PRIVADAS;

    public String guardarArchivo(MultipartFile archivo) throws IOException {
        return guardar(archivo, PRIVADAS);
    }

    public String guardarFotoMuro(MultipartFile archivo) throws IOException {
        return guardar(archivo, "");
    }

    /** El nombre lo ponemos nosotros: el original podría apuntar a otra carpeta o no ser una imagen. */
    private String guardar(MultipartFile archivo, String subcarpeta) throws IOException {
        String original = archivo.getOriginalFilename() == null ? "" : archivo.getOriginalFilename();
        int punto = original.lastIndexOf('.');
        String extension = punto < 0 ? "" : original.substring(punto).toLowerCase(Locale.ROOT);
        if (!EXTENSIONES.contains(extension)) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Solo se admiten imágenes");
        }
        Path carpeta = Paths.get(CARPETA + subcarpeta);
        Files.createDirectories(carpeta);
        String nombre = UUID.randomUUID() + extension;
        Files.copy(archivo.getInputStream(), carpeta.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        return "/" + CARPETA + subcarpeta + nombre;
    }

    // NUEVO: Método para decodificar texto a imagen y guardarlo
    public String guardarArchivoBase64(String base64) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generamos un nombre único terminado en "_ia.jpg" para saber que está pintada
        String nombreUnico = UUID.randomUUID().toString() + "_ia.jpg";
        Path rutaDestino = uploadPath.resolve(nombreUnico);

        // Decodificamos el texto gigante y lo transformamos de nuevo en un archivo JPG real
        byte[] imageBytes = java.util.Base64.getDecoder().decode(base64);
        Files.write(rutaDestino, imageBytes);

        return "/uploads/fotos/" + nombreUnico;
    }
}