package com.flightsearch.controller;

import com.flightsearch.dto.FlightSearchRequest;
import com.flightsearch.repository.FlightDataRepository;
import com.flightsearch.service.FlightSearchService;
import com.flightsearch.service.NaturalLanguageProcessingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/flights")
public class FlightSearchController {
    
    @Autowired
    private FlightSearchService flightSearchService;

    @Autowired
    private FlightDataRepository dataRepository;
    
    @Autowired
    private NaturalLanguageProcessingService nlpService;
    
    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Map<String, Integer>>>> searchFlights(
            @Valid FlightSearchRequest request) {
        
        List<Map<String, Map<String, Integer>>> routes = 
            flightSearchService.findFastestRoutes(request.getFrom(), request.getTo());

        return ResponseEntity.ok(routes);
    }
    
    @PostMapping("/search-nl")
    public ResponseEntity<?> searchFlightsNaturalLanguage(@RequestBody Map<String, String> request) {
        String query = request.get("query");
        
        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Query parameter is required");
        }
        
        NaturalLanguageProcessingService.FlightQuery parsedQuery = nlpService.parseNaturalLanguageQuery(query);
        
        if (!parsedQuery.isValid()) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", parsedQuery.getError());
            errorResponse.put("originalQuery", parsedQuery.getOriginalQuery());
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        List<Map<String, Map<String, Integer>>> routes = 
            flightSearchService.findFastestRoutes(parsedQuery.getFromAirport(), parsedQuery.getToAirport());

        return ResponseEntity.ok(routes);
    }


    // Option API
    @PostMapping("/reload")
    public ResponseEntity<String> reloadFlightData() {
        // This endpoint allows reloading flight data without downtime
        // should be authenticated in production scenarios
        try {
            dataRepository.reloadData();
            return ResponseEntity.ok("Flight data reload initiated successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to reload flight data: " + e.getMessage());
        }
    }
} 