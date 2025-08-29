package com.flightsearch.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

@Service
public class NaturalLanguageProcessingService {
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private static final String OLLAMA_API_URL = "http://localhost:11434/api/generate";
    
    public NaturalLanguageProcessingService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }
    
    public static class FlightQuery {
        private String fromAirport;
        private String toAirport;
        private String originalQuery;
        private boolean valid;
        private String error;
        
        public FlightQuery(String fromAirport, String toAirport, String originalQuery, boolean valid, String error) {
            this.fromAirport = fromAirport;
            this.toAirport = toAirport;
            this.originalQuery = originalQuery;
            this.valid = valid;
            this.error = error;
        }
        
        public String getFromAirport() { return fromAirport; }
        public String getToAirport() { return toAirport; }
        public String getOriginalQuery() { return originalQuery; }
        public boolean isValid() { return valid; }
        public String getError() { return error; }
    }
    
    public FlightQuery parseNaturalLanguageQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new FlightQuery(null, null, query, false, "Query cannot be empty");
        }
        
        try {
            String prompt = buildPrompt(query);
            String llmResponse = callOllamaAPI(prompt);
            return parseAirportCodes(llmResponse, query);
        } catch (Exception e) {
            return new FlightQuery(null, null, query, false, "Failed to process query: " + e.getMessage());
        }
    }
    
    private String buildPrompt(String query) {
        return String.format(
            "Extract the departure and arrival airports from this flight search query and return only the 3-letter IATA airport codes.\n\n" +
            "Query: \"%s\"\n\n" +
            "Instructions:\n" +
            "- Return only in this exact format: FROM:XXX TO:YYY\n" +
            "- Use standard 3-letter IATA codes (e.g., DEL for Delhi, BOM for Mumbai)\n" +
            "- If you cannot identify both airports clearly, return: ERROR:Unable to identify airports\n" +
            "- Do not include any other text or explanation\n\n" +
            "Response:",
            query
        );
    }
    
    private String callOllamaAPI(String prompt) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "mistral");
        requestBody.put("prompt", prompt);
        requestBody.put("stream", false);
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        
        ResponseEntity<String> response = restTemplate.postForEntity(OLLAMA_API_URL, request, String.class);
        
        if (response.getStatusCode().is2xxSuccessful()) {
            JsonNode jsonResponse = objectMapper.readTree(response.getBody());
            return jsonResponse.get("response").asText().trim();
        } else {
            throw new RuntimeException("Failed to call Ollama API: " + response.getStatusCode());
        }
    }
    
    private FlightQuery parseAirportCodes(String llmResponse, String originalQuery) {
        if (llmResponse.startsWith("ERROR:")) {
            return new FlightQuery(null, null, originalQuery, false, llmResponse.substring(6));
        }
        
        // Parse the expected format: FROM:XXX TO:YYY
        String[] parts = llmResponse.split("\\s+");
        String fromCode = null;
        String toCode = null;
        
        for (String part : parts) {
            if (part.startsWith("FROM:")) {
                fromCode = part.substring(5);
            } else if (part.startsWith("TO:")) {
                toCode = part.substring(3);
            }
        }
        
        if (fromCode != null && toCode != null && fromCode.length() == 3 && toCode.length() == 3) {
            if (fromCode.equalsIgnoreCase(toCode)) {
                return new FlightQuery(null, null, originalQuery, false, "Source and destination cannot be the same");
            }
            return new FlightQuery(fromCode.toUpperCase(), toCode.toUpperCase(), originalQuery, true, null);
        } else {
            return new FlightQuery(null, null, originalQuery, false, "Could not extract valid airport codes from LLM response: " + llmResponse);
        }
    }
}