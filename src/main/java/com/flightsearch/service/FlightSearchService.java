package com.flightsearch.service;

import com.flightsearch.model.Flight;
import com.flightsearch.model.FlightRoute;
import com.flightsearch.repository.FlightDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FlightSearchService {
    
    private static final int MIN_CONNECTION_TIME_MINUTES = 120;
    private static final int MAX_ROUTES_TO_RETURN = 5;
    private static final int MAX_LAYOVERS = 10; // Reasonable limit for multi-layover routes
    
    @Autowired
    private FlightDataRepository flightDataRepository;
    
    public List<Map<String, Map<String, Integer>>> findFastestRoutes(String fromAirport, String toAirport) {
        List<Flight> allFlights = flightDataRepository.getAllFlights();
        
        // Group flights by from airport for easier lookup
        Map<String, List<Flight>> flightsByFrom = allFlights.stream()
                .collect(Collectors.groupingBy(Flight::getFromAirport));
        
        // Group flights by to airport for easier lookup
        Map<String, List<Flight>> flightsByTo = allFlights.stream()
                .collect(Collectors.groupingBy(Flight::getToAirport));
        
        List<FlightRoute> allRoutes = new ArrayList<>();
        
        // Phase 1: Quick search for 0-1 layovers (most common scenarios)
        findQuickRoutes(fromAirport, toAirport, flightsByFrom, flightsByTo, allRoutes);
        
        // Phase 2: If we don't have enough routes, use Priority Queue for multi-layover routes
        if (allRoutes.size() < MAX_ROUTES_TO_RETURN) {
            findRoutesWithPriorityQueue(fromAirport, toAirport, flightsByFrom, flightsByTo, allRoutes);
        }
        
        // Sort by duration and take top 5
        return allRoutes.stream()
                .sorted(Comparator.comparingInt(FlightRoute::getTotalDurationMinutes))
                .limit(MAX_ROUTES_TO_RETURN)
                .map(this::convertToResponseFormat)
                .collect(Collectors.toList());
    }
    
    private void findQuickRoutes(String fromAirport, String toAirport,
                                  Map<String, List<Flight>> flightsByFrom, 
                                  Map<String, List<Flight>> flightsByTo, 
                                  List<FlightRoute> allRoutes) {
        
        // Find direct flights (0 layovers)
        List<Flight> directFlights = flightsByFrom.getOrDefault(fromAirport, new ArrayList<>())
                .stream()
                .filter(flight -> flight.getToAirport().equals(toAirport))
                .toList();
        for (Flight flight : directFlights) {
            allRoutes.add(new FlightRoute(Arrays.asList(flight)));
        }
        
        // Find one-stop flights (1 layover)
        List<Flight> fromFlights = flightsByFrom.getOrDefault(fromAirport, new ArrayList<>());
        
        // Group flights by via airport to consider all combinations
        Map<String, List<Flight>> flightsByViaAirport = fromFlights.stream()
                .filter(flight -> !flight.getToAirport().equals(toAirport))
                .collect(Collectors.groupingBy(Flight::getToAirport));
        
        for (Map.Entry<String, List<Flight>> entry : flightsByViaAirport.entrySet()) {
            String viaAirport = entry.getKey();
            
            List<Flight> firstFlights = entry.getValue();
            List<Flight> toFlights = flightsByTo.getOrDefault(toAirport, new ArrayList<>())
                    .stream()
                    .filter(flight -> flight.getFromAirport().equals(viaAirport))
                    .toList();
            
            // Find the best connection for this via airport
            FlightRoute bestRoute = null;
            int bestDuration = Integer.MAX_VALUE;
            
            for (Flight firstFlight : firstFlights) {
                for (Flight secondFlight : toFlights) {
                    FlightRoute route = new FlightRoute(Arrays.asList(firstFlight, secondFlight));
                    
                    if (route.isValid(MIN_CONNECTION_TIME_MINUTES) && route.getTotalDurationMinutes() < bestDuration) {
                        bestRoute = route;
                        bestDuration = route.getTotalDurationMinutes();
                    }
                }
            }
            
            if (bestRoute != null) {
                allRoutes.add(bestRoute);
            }
        }
    }
    
    private void findRoutesWithPriorityQueue(String fromAirport, String toAirport,
                                           Map<String, List<Flight>> flightsByFrom,
                                           Map<String, List<Flight>> flightsByTo,
                                           List<FlightRoute> allRoutes) {
        
        List<FlightRoute> foundRoutes = new ArrayList<>();
        
        // Recursively search for multi-layover routes (3+ flights)
        searchMultiLayoverRoutes(fromAirport, toAirport, flightsByFrom, new ArrayList<>(), 
                                new HashSet<>(), foundRoutes);
        
        // Add the best routes found to allRoutes (up to the remaining needed)
        int routesToAdd = MAX_ROUTES_TO_RETURN - allRoutes.size();
        foundRoutes.stream()
                .sorted(Comparator.comparingInt(FlightRoute::getTotalDurationMinutes))
                .limit(routesToAdd)
                .forEach(allRoutes::add);
    }
    
    private void searchMultiLayoverRoutes(String currentAirport, String targetAirport,
                                        Map<String, List<Flight>> flightsByFrom,
                                        List<Flight> currentPath, Set<String> visitedAirports,
                                        List<FlightRoute> foundRoutes) {
        
        // Don't explore routes that are too long
        if (currentPath.size() >= MAX_LAYOVERS) {
            return;
        }
        
        // Get all flights from current airport
        List<Flight> nextFlights = flightsByFrom.getOrDefault(currentAirport, new ArrayList<>());
        
        for (Flight nextFlight : nextFlights) {
            // Avoid circular routes
            if (visitedAirports.contains(nextFlight.getToAirport())) {
                continue;
            }
            
            // Create new path with this flight
            List<Flight> newPath = new ArrayList<>(currentPath);
            newPath.add(nextFlight);
            
            // Check if this partial route is valid
            if (newPath.size() > 1) {
                FlightRoute partialRoute = new FlightRoute(newPath);
                if (!partialRoute.isValid(MIN_CONNECTION_TIME_MINUTES)) {
                    continue; // Invalid connection, skip this path
                }
            }
            
            // If we reached the target and have 2+ layovers (3+ flights), add to results
            if (nextFlight.getToAirport().equals(targetAirport) && newPath.size() >= 3) {
                FlightRoute completeRoute = new FlightRoute(newPath);
                if (completeRoute.isValid(MIN_CONNECTION_TIME_MINUTES)) {
                    foundRoutes.add(completeRoute);
                }
            } else if (!nextFlight.getToAirport().equals(targetAirport)) {
                // Continue searching from the next airport
                Set<String> newVisited = new HashSet<>(visitedAirports);
                newVisited.add(currentAirport);
                searchMultiLayoverRoutes(nextFlight.getToAirport(), targetAirport, flightsByFrom,
                                       newPath, newVisited, foundRoutes);
            }
        }
    }
    
    private Map<String, Map<String, Integer>> convertToResponseFormat(FlightRoute route) {
        Map<String, Map<String, Integer>> result = new HashMap<>();
        Map<String, Integer> flightInfo = new HashMap<>();
        
        flightInfo.put(route.getFlightNumbers(), route.getTotalDurationMinutes());
        result.put(route.getRouteKey(), flightInfo);
        
        return result;
    }
} 