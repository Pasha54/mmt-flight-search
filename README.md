# Flight Search Tool

A Spring Boot application that finds the fastest flight routes between airports with both traditional API and natural language search capabilities.

## Features

- **Traditional API**: Search flights using airport codes (GET /api/flights/search)
- **Natural Language Search**: Search flights using plain English queries (POST /api/flights/search-nl)
- **Multi-stop Routes**: Supports direct flights and routes with multiple layovers
- **Minimum Connection Time**: Enforces 120-minute minimum connection time
- **LLM Integration**: Uses local Ollama/Mistral currently for natural language processing


## Prerequisites

- **Java 17** or higher
- **Maven 3.6** or higher  
- **Ollama** running locally with Mistral model for natural language processing

### Setting up Ollama

1. **Install Ollama**:
   ```bash
   # macOS
   brew install ollama
   
   # Linux
   curl -fsSL https://ollama.ai/install.sh | sh
   ```

2. **Pull and run Mistral model**:
   ```bash
   ollama pull mistral
   ollama run mistral
   ```

3. **Verify Ollama is running**:
   ```bash
   curl http://localhost:11434/api/generate -d '{
     "model": "mistral",
     "prompt": "Hello",
     "stream": false
   }'
   ```

## API Endpoints

### 1. Traditional Flight Search
```
GET /api/flights/search?from=ATQ&to=BLR
```

### 2. Natural Language Flight Search
```
POST /api/flights/search-nl
Content-Type: application/json

{
  "query": "fastest way from Delhi to Mumbai"
}
```

**Example Response (both endpoints):**
```json
[
  {"ATQ_BLR": {"6845": 185}},
  {"ATQ_DEL_BLR": {"2057_819": 365}},
  {"ATQ_BOM_BLR": {"6261_283": 475}},
  {"ATQ_CCU_BLR": {"5926_932": 555}},
  {"ATQ_PNQ_BLR": {"286_954": 1120}}
]
```

### 3. Reload Flight Data
```
POST /api/flights/reload
```

## Response Format

Both endpoints return the same format:
```json
[
  {"DEL_BOM": {"2035": 110}},
  {"DEL_BOM": {"148": 125}}
]
```

Where:
- `DEL_BOM`: Route (direct) or `DEL_CCU_BOM`: Route (via CCU)
- `2035`: Flight number(s) 
- `110`: Total travel time in minutes

## Building and Running

### 1. Start Ollama
```bash
ollama run mistral
```

### 2. Build and Run the Application
```bash
mvn clean install
mvn spring-boot:run
```

### 3. Test the Application
```bash
# Test traditional API
curl "http://localhost:8080/api/flights/search?from=ATQ&to=BLR"

# Test natural language API
curl -X POST "http://localhost:8080/api/flights/search-nl" \
     -H "Content-Type: application/json" \
     -d '{"query": "fastest way from Delhi to Mumbai"}'

# Run unit tests
mvn test
```

## Example Usage

### Natural Language Queries

```bash
# Various ways to ask the same question
curl -X POST "http://localhost:8080/api/flights/search-nl" \
     -H "Content-Type: application/json" \
     -d '{"query": "fastest way from Delhi to Mumbai"}'

curl -X POST "http://localhost:8080/api/flights/search-nl" \
     -H "Content-Type: application/json" \
     -d '{"query": "I want to go from Amritsar to Bangalore"}'

curl -X POST "http://localhost:8080/api/flights/search-nl" \
     -H "Content-Type: application/json" \
     -d '{"query": "How to travel from Chandigarh to Cochin?"}'
```

### Traditional API

```bash
# Direct airport code queries
curl "http://localhost:8080/api/flights/search?from=ATQ&to=BLR"
curl "http://localhost:8080/api/flights/search?from=IXC&to=COK"
curl "http://localhost:8080/api/flights/search?from=IXC&to=GAU"
```

## Natural Language Processing

The application uses **Ollama with Mistral model** to process natural language queries:

1. **Query Processing**: User's natural language query is sent to local Mistral model
2. **Airport Extraction**: LLM extracts departure and arrival airports in IATA format
3. **Route Search**: Extracted codes are passed to existing flight search logic
4. **Response**: Same JSON format as traditional API

### Supported Query Formats

- "fastest way from [city/airport] to [city/airport]"
- "I want to go from [city/airport] to [city/airport]"  
- "How to travel from [city/airport] to [city/airport]?"
- "routes from [city/airport] to [city/airport]"

### Error Handling

```bash
# Invalid query example
curl -X POST "http://localhost:8080/api/flights/search-nl" \
     -H "Content-Type: application/json" \
     -d '{"query": "hello world"}'

# Response:
{
  "error": "Could not extract valid airport codes from LLM response",
  "originalQuery": "hello world"
}
```

## Troubleshooting

- **Ollama not running**: Ensure `ollama run mistral` is active
- **Slow responses**: First LLM call may be slow, subsequent calls are faster
- **Airport not recognized**: Add mapping to `NaturalLanguageProcessingService.java` 