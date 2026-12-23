package ies.tetuan.gymbackend.service;

import ies.tetuan.gymbackend.dto.RespuestaIADto;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PythonApiClient {

    public RespuestaIADto analizarFisicoEnPython(MultipartFile foto, Double peso, Double altura, Double grasa) throws Exception {
        RestTemplate restTemplate = new RestTemplate();
        String pythonUrl = "http://localhost:8000/analizar-fisico";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        body.add("foto", new ByteArrayResource(foto.getBytes()) {
            @Override
            public String getFilename() {
                return foto.getOriginalFilename();
            }
        });

        // --- SOLUCIÓN: Solo enviamos a Python las variables si NO son nulas ---
        if (peso != null) {
            body.add("peso_kg", peso);
        }
        if (altura != null) {
            body.add("altura_cm", altura);
        }
        if (grasa != null) {
            body.add("porcentaje_grasa", grasa);
        }

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<RespuestaIADto> response = restTemplate.postForEntity(pythonUrl, requestEntity, RespuestaIADto.class);

        return response.getBody();
    }
}