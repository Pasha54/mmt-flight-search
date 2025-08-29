package com.flightsearch.model;

import java.util.List;
import java.util.stream.Collectors;

public class FlightRoute {
    private List<Flight> flights;
    private int totalDurationMinutes;
    private String routeKey;

    public FlightRoute(List<Flight> flights) {
        this.flights = flights;
        this.totalDurationMinutes = calculateTotalDuration();
        this.routeKey = generateRouteKey();
    }

    private int calculateTotalDuration() {
        if (flights.size() == 1) {
            return flights.get(0).getDurationInMinutes();
        }

        int totalDuration = 0;
        for (int i = 0; i < flights.size(); i++) {
            totalDuration += flights.get(i).getDurationInMinutes();
            
            // Add connection time between flights (except for the last flight)
            if (i < flights.size() - 1) {
                totalDuration += flights.get(i).getConnectionTimeInMinutes(flights.get(i + 1));
            }
        }
        return totalDuration;
    }

    private String generateRouteKey() {
        if (flights.size() == 1) {
            Flight flight = flights.get(0);
            return flight.getFromAirport() + "_" + flight.getToAirport();
        } else {
            return flights.stream()
                    .map(flight -> flight.getFromAirport())
                    .collect(Collectors.joining("_")) + "_" + 
                    flights.get(flights.size() - 1).getToAirport();
        }
    }

    public String getFlightNumbers() {
        return flights.stream()
                .map(Flight::getFlightNumber)
                .collect(Collectors.joining("_"));
    }

    public boolean isValid(int minConnectionTimeMinutes) {
        if (flights.size() == 1) {
            return true;
        }

        // Check if all connections have sufficient time
        for (int i = 0; i < flights.size() - 1; i++) {
            if (!flights.get(i).canConnectTo(flights.get(i + 1), minConnectionTimeMinutes)) {
                return false;
            }
        }
        return true;
    }

    // Getters
    public List<Flight> getFlights() { return flights; }
    public int getTotalDurationMinutes() { return totalDurationMinutes; }
    public String getRouteKey() { return routeKey; }

    @Override
    public String toString() {
        return String.format("FlightRoute{routeKey='%s', duration=%d, flights=%s}", 
                           routeKey, totalDurationMinutes, flights);
    }
} 