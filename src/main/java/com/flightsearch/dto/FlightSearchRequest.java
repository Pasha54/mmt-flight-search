package com.flightsearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class FlightSearchRequest {
    
    @NotBlank(message = "From airport code is required")
    @Pattern(regexp = "^[A-Z]{3}$", message = "From airport code must be 3 uppercase letters")
    private String from;
    
    @NotBlank(message = "To airport code is required")
    @Pattern(regexp = "^[A-Z]{3}$", message = "To airport code must be 3 uppercase letters")
    private String to;

    public FlightSearchRequest() {}

    public FlightSearchRequest(String from, String to) {
        this.from = from;
        this.to = to;
    }

    public String getFrom() { return from; }
    public void setFrom(String from) { this.from = from; }
    
    public String getTo() { return to; }
    public void setTo(String to) { this.to = to; }
} 