package com.flightsearch.repository;

import com.flightsearch.model.Flight;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CsvFlightDataRepository implements FlightDataRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(CsvFlightDataRepository.class);
    
    @Value("${flight.data.csv.path:ivtest-sched.csv}")
    private String csvFilePath;
    
    private List<Flight> flights = new ArrayList<>();

    @Override
    public List<Flight> getAllFlights() {
        if (flights.isEmpty()) {
            loadFlightsFromCsv();
        }
        return new ArrayList<>(flights);
    }

    @Override
    public void reloadData() {
        flights.clear();
        loadFlightsFromCsv();
    }

    private void loadFlightsFromCsv() {
        try (CSVReader reader = new CSVReader(new FileReader(csvFilePath))) {
            List<String[]> rows = reader.readAll();
            
            for (String[] row : rows) {
                if (row.length >= 5) {
                    try {
                        Flight flight = new Flight(
                            row[0].trim(), // flight number
                            row[1].trim(), // from airport
                            row[2].trim(), // to airport
                            row[3].trim(), // departure time
                            row[4].trim()  // arrival time
                        );
                        flights.add(flight);
                    } catch (NumberFormatException e) {
                        logger.warn("Skipping invalid flight data: {}", String.join(",", row));
                    }
                }
            }
            
            logger.info("Loaded {} flights from CSV file: {}", flights.size(), csvFilePath);
            
        } catch (IOException | CsvException e) {
            logger.error("Error loading flights from CSV file: {}", csvFilePath, e);
            throw new RuntimeException("Failed to load flight data", e);
        }
    }
} 