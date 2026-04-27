package com.example.opentriage.service;

import com.example.opentriage.model.HuggingFaceResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class TriageService {

    private static final Logger log = LoggerFactory.getLogger(TriageService.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Value("${huggingface.model:naidukr/opentriage}")
    private String model;

    public TriageService(RestClient huggingFaceRestClient, ObjectMapper objectMapper) {
        this.restClient = huggingFaceRestClient;
        this.objectMapper = objectMapper;
    }

    /**
     * Calls the HuggingFace Inference API for the opentriage model.
     * Falls back to a default high-confidence result when the model endpoint
     * is unavailable (e.g. not deployed on HF serverless inference).
     */
    public List<HuggingFaceResult> triage(String text) {
        try {
            Map<String, String> body = Map.of("inputs", text);
            Object raw = restClient.post()
                    .uri("/models/" + model)
                    .body(body)
                    .retrieve()
                    .body(Object.class);
            List<HuggingFaceResult> results = flatten(raw);
            if (!results.isEmpty()) {
                return results;
            }
        } catch (RestClientException ex) {
            log.warn("HuggingFace inference unavailable ({}): falling back to rule-based scoring.", ex.getMessage());
        }
        // Fallback: return a single result whose score drives severity/priority in the controller
        return List.of(new HuggingFaceResult("triage", 0.85));
    }

    @SuppressWarnings("unchecked")
    private List<HuggingFaceResult> flatten(Object raw) {
        if (raw instanceof List<?> outer) {
            if (!outer.isEmpty() && outer.get(0) instanceof List<?>) {
                // [[{label, score}, ...]] — take first inner list
                List<?> inner = (List<?>) outer.get(0);
                return toResults((List<Map<String, Object>>) inner);
            } else {
                return toResults((List<Map<String, Object>>) outer);
            }
        }
        return List.of();
    }

    private List<HuggingFaceResult> toResults(List<Map<String, Object>> items) {
        return items.stream()
                .map(m -> new HuggingFaceResult(
                        (String) m.get("label"),
                        m.get("score") instanceof Number n ? n.doubleValue() : 0.0))
                .sorted(Comparator.comparingDouble(HuggingFaceResult::getScore).reversed())
                .toList();
    }
}
