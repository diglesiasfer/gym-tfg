package ies.tetuan.gymbackend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ies.tetuan.gymbackend.dto.RespuestaIADto;
import ies.tetuan.gymbackend.entity.Usuario;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Base64;

@Service
public class GeminiApiService {

    private final String clave;
    private final String url;

    public GeminiApiService(@Value("${gemini.api-key}") String clave, @Value("${gemini.modelo}") String modelo) {
        this.clave = clave;
        this.url = "https://generativelanguage.googleapis.com/v1beta/models/" + modelo + ":generateContent";
    }

    public RespuestaIADto analizarFisicoConGemini(MultipartFile foto, Usuario usuario) throws Exception {
        if (clave.isBlank()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Falta GEMINI_API_KEY");
        RestTemplate restTemplate = new RestTemplate();
        ObjectMapper mapper = new ObjectMapper();

        // 1. Convertir la foto a Base64
        String imagenBase64 = Base64.getEncoder().encodeToString(foto.getBytes());

        // 👇 LA SOLUCIÓN AL ERROR 400
        String mimeType = foto.getContentType();
        if (mimeType == null || !mimeType.matches("image/[a-z0-9.+-]+")) {
            mimeType = "image/jpeg";
        }

        // 2. Preparar los datos médicos del usuario (sacados directamente de la BD)
        String pesoInfo = usuario.getPeso() != null ? usuario.getPeso() + " kg" : "desconocido";
        String alturaInfo = usuario.getAltura() != null ? usuario.getAltura() + " cm" : "desconocida";
        String generoInfo = usuario.getGenero() != null ? usuario.getGenero().name() : "desconocido";

        // 3. Crear el Prompt maestro (Instrucciones para Gemini)
        String prompt = "Eres un juez experto de culturismo y fitness. Analiza la imagen de este usuario. " +
                "Datos médicos registrados: Género: " + generoInfo + ", Peso: " + pesoInfo + ", Altura: " + alturaInfo + ". " +
                "Evalúa su simetría, volumen y definición muscular. " +
                "Debes devolver ÚNICAMENTE un objeto JSON válido con esta estructura exacta, sin markdown ni texto extra:\n" +
                "{\n" +
                "  \"puntuacionGlobal\": (int de 0 a 100),\n" +
                "  \"esNatural\": (boolean true o false),\n" +
                "  \"ffmi\": (float o null),\n" +
                "  \"detalles\": [\n" +
                "    {\"grupoMuscular\": \"Dorsal\", \"categoria\": \"BRONCE|PLATA|ORO|DIAMANTE|ELITE\", \"puntuacionEspecifica\": (int 0 a 100)},\n" +
                "    {\"grupoMuscular\": \"Pectoral\", \"categoria\": \"BRONCE|PLATA|ORO|DIAMANTE|ELITE\", \"puntuacionEspecifica\": (int 0 a 100)},\n" +
                "    {\"grupoMuscular\": \"Brazos\", \"categoria\": \"BRONCE|PLATA|ORO|DIAMANTE|ELITE\", \"puntuacionEspecifica\": (int 0 a 100)},\n" +
                "    {\"grupoMuscular\": \"Piernas\", \"categoria\": \"BRONCE|PLATA|ORO|DIAMANTE|ELITE\", \"puntuacionEspecifica\": (int 0 a 100)}\n" +
                "  ]\n" +
                "}";

        // 4. Construir el JSON de la petición para la API de Gemini
        String requestJson = "{\n" +
                "  \"contents\": [\n" +
                "    {\n" +
                "      \"parts\": [\n" +
                "        {\"text\": \"" + prompt.replace("\"", "\\\"").replace("\n", "\\n") + "\"},\n" +
                "        {\n" +
                "          \"inline_data\": {\n" +
                "            \"mime_type\": \"" + mimeType + "\",\n" +
                "            \"data\": \"" + imagenBase64 + "\"\n" +
                "          }\n" +
                "        }\n" +
                "      ]\n" +
                "    }\n" +
                "  ],\n" +
                "  \"generationConfig\": {\n" +
                "    \"response_mime_type\": \"application/json\"\n" +
                "  }\n" +
                "}";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-goog-api-key", clave); // En la cabecera, para que no quede en registros de URL
        HttpEntity<String> requestEntity = new HttpEntity<>(requestJson, headers);

        // 5. Llamar a la API
        ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);

        // 6. Extraer y parsear la respuesta JSON de Gemini
        JsonNode rootNode = mapper.readTree(response.getBody());
        String geminiRespuestaTexto = rootNode.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();

        // Limpiar por si Gemini mete bloques de código Markdown ```json ... ```
        geminiRespuestaTexto = geminiRespuestaTexto.replace("```json", "").replace("```", "").trim();

        // 7. Convertir la respuesta de Gemini a nuestro DTO
        return mapper.readValue(geminiRespuestaTexto, RespuestaIADto.class);
    }
}