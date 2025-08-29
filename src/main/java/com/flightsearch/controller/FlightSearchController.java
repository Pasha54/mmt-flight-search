package com.flightsearch.controller;

import com.flightsearch.dto.FlightSearchRequest;
import com.flightsearch.dto.FlightSearchResponse;
import com.flightsearch.repository.FlightDataRepository;
import com.flightsearch.service.FlightSearchService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/flights")
public class FlightSearchController {
    
    @Autowired
    private FlightSearchService flightSearchService;

    @Autowired
    private FlightDataRepository dataRepository;
    
    @GetMapping("/search")
    public ResponseEntity<FlightSearchResponse> searchFlights(
            @Valid FlightSearchRequest request) {
        
        List<Map<String, Map<String, Integer>>> routes = 
            flightSearchService.findFastestRoutes(request.getFrom(), request.getTo());

        // we are wrapping result to FlightSearchResponse, but we could directly return to match the exact response structure
        return ResponseEntity.ok(new FlightSearchResponse(routes));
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