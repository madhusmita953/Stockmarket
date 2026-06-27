# Stock Market Broker Application

A broker application for traders registered with the stock market. This application integrates with a stock market API to fetch real-time stock prices.

## Features

✅ Register broker with stock market app  
✅ Receive authorization token  
✅ Fetch stock prices every 30 seconds  
✅ Convert XML to JSON  
✅ Log prices in JSON format  
✅ Expose endpoint to view last prices  
✅ Automatic scheduler for continuous price updates  

## Prerequisites

- JDK 21 or higher
- Maven 3.6 or higher
- Stock Market App running on port 8081

## Configuration

Edit `src/main/resources/application.yml` to configure:

```yaml
stock-market:
  app:
    url: http://localhost:8081
    reply-url: http://localhost:8082/api/v1/broker/reply
    token-url: http://localhost:8082/api/v1/broker/token

broker:
  schedule:
    interval-seconds: 30
```

## Building

```bash
mvn clean install
```

## Running

### Start Stock Market App (Port 8081)
```bash
java -jar stock-market-app-1.0-SNAPSHOT.jar
```
When prompted, enter the system date in `yyyyMMdd` format.

### Start Broker App (Port 8082)
```bash
mvn spring-boot:run
```

Or after building:
```bash
java -jar target/stock-market-broker-1.0-SNAPSHOT.jar
```

## API Endpoints

### Initialize Broker
```bash
POST http://localhost:8082/api/v1/broker/init
```

### Get Last Prices
```bash
GET http://localhost:8082/api/v1/broker/prices
```

Response (JSON):
```json
{
  "stocks": [
    {
      "symbol": "AAPL",
      "name": "Apple Inc.",
      "price": 150.25,
      "timestamp": "2026-06-27T10:30:00Z"
    }
  ]
}
```

### Token Endpoint (Used by Stock Market App)
```bash
POST http://localhost:8082/api/v1/broker/token?token=<authorization-token>
```

### Reply Endpoint (Used by Stock Market App)
```bash
POST http://localhost:8082/api/v1/broker/reply
Body: <any payload>
```

## Architecture

### Components

1. **StockMarketClientService**: Handles HTTP communication with the stock market app
2. **BrokerService**: Business logic, token management, and scheduled price fetching
3. **BrokerController**: REST endpoints for interaction
4. **ApplicationEventListener**: Initializes broker on application startup
5. **AppConfig**: Spring configuration beans

### Data Flow

1. Application starts and initializes broker
2. Stock Market App sends authorization token via `/api/v1/broker/token`
3. BrokerService stores the token
4. Every 30 seconds, BrokerService fetches prices from Stock Market App
5. XML response is converted to JSON and logged
6. Latest prices are stored in memory
7. Prices can be retrieved via `/api/v1/broker/prices` endpoint

## Logging

Logs are written to:
- Console: Standard Spring Boot output
- File: `logs/broker.log`

Log level can be configured in `application.yml`:
```yaml
logging:
  level:
    root: INFO
    com.broker: DEBUG
```

## Technologies Used

- **Spring Boot 3.2.0**: Web framework
- **Spring Scheduling**: For periodic price fetching
- **Jackson XML**: For XML to JSON conversion
- **RestTemplate**: For HTTP client communication
- **Lombok**: For reducing boilerplate code
- **SLF4J + Logback**: For logging

## Troubleshooting

### Connection refused on port 8081
- Ensure Stock Market App is running on port 8081

### No authorization token received
- Check that Stock Market App can reach `http://localhost:8082/api/v1/broker/token`
- Verify firewall settings

### No prices being logged
- Ensure authorization token is set (check logs)
- Verify Stock Market App is responding with valid XML

## License

MIT