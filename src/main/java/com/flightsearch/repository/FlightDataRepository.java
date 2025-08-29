package com.flightsearch.repository;

import com.flightsearch.model.Flight;
import java.util.List;

public interface FlightDataRepository {
    List<Flight> getAllFlights();
    void reloadData();
} 