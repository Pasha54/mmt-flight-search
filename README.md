# Flight Search Tool

A Spring Boot application that finds the fastest flight routes between airports, supporting both direct and one-stop connections.

## Features

- **Direct Flights**: Find direct flights between airports
- **One-Stop Connections**: Find routes with one intermediate stop
- **Minimum Connection Time**: Enforces 120-minute minimum connection time
- **Extensible Architecture**: Easy to add new data sources
- **RESTful API**: Clean REST endpoints for flight searches
- **Comprehensive Testing**: Unit tests for core functionality

## Design Patterns Used

1. **Strategy Pattern**: `FlightDataRepository` interface allows different data source implementations
2. **Repository Pattern**: Clean separation of data access logic
3. **Service Layer Pattern**: Business logic separated from controllers
4. **DTO Pattern**: Clean data transfer objects for API requests/responses
5. **Factory Pattern**: Flight objects created with proper time parsing

## Architecture

```
src/main/java/com/flightsearch/
├── FlightSearchApplication.java          # Main Spring Boot application
├── controller/
│   └── FlightSearchController.java       # REST API endpoints
├── service/
│   └── FlightSearchService.java          # Core business logic
├── repository/
│   ├── FlightDataRepository.java         # Repository interface
│   └── CsvFlightDataRepository.java      # CSV implementation
├── model/
│   ├── Flight.java                       # Flight entity
│   └── FlightRoute.java                  # Route entity
├── dto/
│   ├── FlightSearchRequest.java          # Request DTO
│   └── FlightSearchResponse.java         # Response DTO
└── exception/
    └── GlobalExceptionHandler.java       # Global error handling
```

## API Endpoints

### Search Flights
```
GET /api/flights/search?from=ATQ&to=BLR
```

**Example Response:**
```json
{
  "routes": [
    {"ATQ_BLR": {"6845": 185}},
    {"ATQ_DEL_BLR": {"2057_819": 365}},
    {"ATQ_BOM_BLR": {"6261_283": 475}},
    {"ATQ_CCU_BLR": {"5926_932": 555}},
    {"ATQ_PNQ_BLR": {"286_954": 1120}}
  ]
}
```

### Reload Flight Data
```
POST /api/flights/reload
```

## Configuration

The application can be configured via `application.properties`:

```properties
# Server port
server.port=8080

# CSV file path
flight.data.csv.path=ivtest-sched.csv

# Logging levels
logging.level.com.flightsearch=INFO
```

## CSV Format

The application expects CSV files with the following format:
```
FlightNumber,FromAirport,ToAirport,DepartureTime,ArrivalTime
502,AJL,CCU,1500,1610
459,AJL,GAU,1130,1235
```

- **FlightNumber**: Unique flight identifier
- **FromAirport**: 3-letter airport code (departure)
- **ToAirport**: 3-letter airport code (arrival)
- **DepartureTime**: Time in HHMM format (e.g., 1500 = 3:00 PM)
- **ArrivalTime**: Time in HHMM format (e.g., 55 = 12:55 AM)

## Time Handling

The application properly handles:
- **24-hour format**: Times like "1500" (3:00 PM)
- **Midnight crossing**: Times like "55" (12:55 AM)
- **Flight duration**: Calculates actual flying time
- **Connection time**: Includes 120-minute minimum connection time

## Building and Running

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Build
```bash
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

### Test
```bash
mvn test
```

## Example Usage

### Test Cases from Problem Statement

1. **ATQ to BLR**:
   ```
   GET /api/flights/search?from=ATQ&to=BLR
   ```

2. **IXC to COK**:
   ```
   GET /api/flights/search?from=IXC&to=COK
   ```

3. **IXC to GAU**:
   ```
   GET /api/flights/search?from=IXC&to=GAU
   ```

## Extensibility

### Adding New Data Sources

To add support for new data sources (e.g., database, API):

1. Implement the `FlightDataRepository` interface
2. Create a new implementation class
3. Use Spring's `@Primary` or `@Qualifier` to select the implementation

### Example Database Implementation:
```java
@Repository
@Primary
public class DatabaseFlightDataRepository implements FlightDataRepository {
    // Implementation for database
}
```

## Error Handling

The application includes comprehensive error handling:
- **Validation errors**: Invalid airport codes, missing parameters
- **Data loading errors**: CSV parsing issues
- **Runtime errors**: Unexpected exceptions
- **Global exception handler**: Consistent error responses

## Performance Considerations

- **In-memory data**: Flight data loaded once at startup
- **Efficient algorithms**: Optimized route finding algorithms
- **Streaming operations**: Uses Java streams for data processing
- **Caching**: Repository caches flight data

## Future Enhancements

1. **Database Integration**: Support for persistent storage
2. **Real-time Updates**: WebSocket support for live flight updates
3. **Advanced Routing**: Support for multiple stops
4. **Price Integration**: Include pricing information
5. **Authentication**: User authentication and authorization
6. **Rate Limiting**: API rate limiting
7. **Monitoring**: Health checks and metrics 