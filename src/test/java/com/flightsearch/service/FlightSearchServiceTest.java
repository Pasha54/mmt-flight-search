package com.flightsearch.service;

import com.flightsearch.model.Flight;
import com.flightsearch.repository.FlightDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class FlightSearchServiceTest {

    @Mock
    private FlightDataRepository flightDataRepository;

    @InjectMocks
    private FlightSearchService flightSearchService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFindFastestRoutes_ATQ_to_BLR() {
        // Test data based on the example: ATQ to BLR
        List<Flight> mockFlights = Arrays.asList(
            new Flight("6845", "ATQ", "BLR", "1110", "1415"), // Direct flight
            new Flight("2057", "ATQ", "DEL", "1050", "1205"), // ATQ to DEL
            new Flight("819", "DEL", "BLR", "1410", "1655"),  // DEL to BLR
            new Flight("6261", "ATQ", "BOM", "1010", "1245"), // ATQ to BOM
            new Flight("283", "BOM", "BLR", "1620", "1805"),  // BOM to BLR
            new Flight("5926", "ATQ", "CCU", "940", "1215"),  // ATQ to CCU
            new Flight("932", "CCU", "BLR", "1610", "1855"),  // CCU to BLR
            new Flight("286", "ATQ", "PNQ", "1545", "1935"),  // ATQ to PNQ
            new Flight("954", "PNQ", "BLR", "900", "1025")    // PNQ to BLR
        );

        when(flightDataRepository.getAllFlights()).thenReturn(mockFlights);

        List<Map<String, Map<String, Integer>>> result = 
            flightSearchService.findFastestRoutes("ATQ", "BLR");

        assertNotNull(result);
        assertFalse(result.isEmpty());
        
        // Should have at least the direct flight
        boolean hasDirectFlight = result.stream()
            .anyMatch(route -> route.containsKey("ATQ_BLR"));
        assertTrue(hasDirectFlight);
    }

    @Test
    void testFindFastestRoutes_IXC_to_COK() {
        // Test data based on the example: IXC to COK
        List<Flight> mockFlights = Arrays.asList(
            new Flight("2409", "IXC", "DEL", "1535", "1630"), // IXC to DEL
            new Flight("2123", "DEL", "COK", "2010", "2315"), // DEL to COK
            new Flight("593", "IXC", "BLR", "1440", "1750"),  // IXC to BLR
            new Flight("463", "BLR", "COK", "2015", "2130"),  // BLR to COK
            new Flight("264", "IXC", "BOM", "1205", "1450"),  // IXC to BOM
            new Flight("832", "BOM", "COK", "2015", "2215"),  // BOM to COK
            new Flight("376", "IXC", "CCU", "800", "1050"),   // IXC to CCU
            new Flight("6162", "CCU", "COK", "700", "955"),   // CCU to COK
            new Flight("549", "IXC", "MAA", "1800", "2110"),  // IXC to MAA
            new Flight("327", "MAA", "COK", "845", "1005")    // MAA to COK
        );

        when(flightDataRepository.getAllFlights()).thenReturn(mockFlights);

        List<Map<String, Map<String, Integer>>> result = 
            flightSearchService.findFastestRoutes("IXC", "COK");

        assertNotNull(result);
        assertFalse(result.isEmpty());
        
        // Should have one-stop routes
        boolean hasOneStopRoute = result.stream()
            .anyMatch(route -> route.containsKey("IXC_DEL_COK"));
        assertTrue(hasOneStopRoute);
    }

    @Test
    void testFindFastestRoutes_NoRoutesFound() {
        List<Flight> mockFlights = Arrays.asList(
            new Flight("123", "AAA", "BBB", "1000", "1100"),
            new Flight("456", "CCC", "DDD", "1200", "1300")
        );

        when(flightDataRepository.getAllFlights()).thenReturn(mockFlights);

        List<Map<String, Map<String, Integer>>> result = 
            flightSearchService.findFastestRoutes("AAA", "DDD");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
} 