package com.flightsearch.dto;

import java.util.List;
import java.util.Map;

public class FlightSearchResponse {
    private List<Map<String, Map<String, Integer>>> routes;

    public FlightSearchResponse() {}

    public FlightSearchResponse(List<Map<String, Map<String, Integer>>> routes) {
        this.routes = routes;
    }

    public List<Map<String, Map<String, Integer>>> getRoutes() { return routes; }
    public void setRoutes(List<Map<String, Map<String, Integer>>> routes) { this.routes = routes; }
} 