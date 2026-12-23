package ies.tetuan.gymbackend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/** Estima los nutrientes de un alimento con IA. Antes lo hacía la app, con la clave dentro. */
@Service
public class BuscadorAlimentosService {

    private static final String URL = "https://openrouter.ai/api/v1/chat/completions";
    private static final int CONSULTA_MAXIMA = 200;

    private final ObjectMapper mapper;
    private final String clave;
    private final String modelo;

    public BuscadorAlimentosService(ObjectMapper mapper, @Value("${openrouter.api-key}") String clave,
                                    @Value("${openrouter.modelo}") String modelo) {
        this.mapper = mapper;
        this.clave = clave;
        this.modelo = modelo;
    }

    public JsonNode buscar(String consulta) {
        if (consulta.isBlank() || consulta.length() > CONSULTA_MAXIMA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (clave.isBlank()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Falta OPENROUTER_API_KEY");

        HttpHeaders cabeceras = new HttpHeaders();
        cabeceras.setContentType(MediaType.APPLICATION_JSON);
        cabeceras.setBearerAuth(clave);
        String peticion = "Analiza: " + consulta + ". Devuelve solo un JSON array con este formato: "
                + "[{\"label\": \"nombre\", \"nutrients\": {\"ENERC_KCAL\": 100, \"PROCNT\": 10, \"CHOCDF\": 5, \"FAT\": 2}}]. "
                + "Sin texto extra, solo el JSON.";
        Map<String, Object> cuerpo = Map.of("model", modelo,
                "messages", List.of(Map.of("role", "user", "content", peticion)));
        try {
            JsonNode respuesta = new RestTemplate().postForObject(URL, new HttpEntity<>(cuerpo, cabeceras), JsonNode.class);
            String texto = respuesta == null ? "" : respuesta.at("/choices/0/message/content").asText();
            JsonNode alimentos = mapper.readTree(texto.replace("```json", "").replace("```", "").trim());
            if (alimentos.isArray()) return alimentos;
        } catch (RestClientException | JsonProcessingException e) {
            // La respuesta al usuario es la misma; el detalle no debe salir de aquí
        }
        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY);
    }
}
