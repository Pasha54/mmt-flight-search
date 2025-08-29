package com.flightsearch.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Flight {
    private String flightNumber;
    private String fromAirport;
    private String toAirport;
    private LocalTime departureTime;
    private LocalTime arrivalTime;

    public Flight(String flightNumber, String fromAirport, String toAirport, 
                  String departureTimeStr, String arrivalTimeStr) {
        this.flightNumber = flightNumber;
        this.fromAirport = fromAirport;
        this.toAirport = toAirport;
        this.departureTime = parseTime(departureTimeStr);
        this.arrivalTime = parseTime(arrivalTimeStr);
    }

    private LocalTime parseTime(String timeStr) {
        int time = Integer.parseInt(timeStr);
        int hours = time / 100;
        int minutes = time % 100;
        return LocalTime.of(hours, minutes);
    }

    public int getDurationInMinutes() {
        int departureMinutes = departureTime.getHour() * 60 + departureTime.getMinute();
        int arrivalMinutes = arrivalTime.getHour() * 60 + arrivalTime.getMinute();
        
        // Handle flights that cross midnight
        if (arrivalMinutes < departureMinutes) {
            arrivalMinutes += 24 * 60; // Add 24 hours
        }
        
        return arrivalMinutes - departureMinutes;
    }

    public boolean canConnectTo(Flight nextFlight, int minConnectionTimeMinutes) {
        int connectionTime = getConnectionTimeInMinutes(nextFlight);
        return connectionTime >= minConnectionTimeMinutes;
    }

    public int getConnectionTimeInMinutes(Flight nextFlight) {
        int arrivalMinutes = arrivalTime.getHour() * 60 + arrivalTime.getMinute();
        int departureMinutes = nextFlight.getDepartureTime().getHour() * 60 + 
                              nextFlight.getDepartureTime().getMinute();
        
        // If next flight departs before current flight arrives, it's next day
        if (departureMinutes < arrivalMinutes) {
            departureMinutes += 24 * 60; // Add 24 hours
        }
        
        return departureMinutes - arrivalMinutes;
    }

    // Getters
    public String getFlightNumber() { return flightNumber; }
    public String getFromAirport() { return fromAirport; }
    public String getToAirport() { return toAirport; }
    public LocalTime getDepartureTime() { return departureTime; }
    public LocalTime getArrivalTime() { return arrivalTime; }

    @Override
    public String toString() {
        return String.format("Flight{number='%s', from='%s', to='%s', dep='%s', arr='%s'}", 
                           flightNumber, fromAirport, toAirport, departureTime, arrivalTime);
    }
} 