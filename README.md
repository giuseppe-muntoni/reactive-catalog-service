# Reactive Catalog Service

A reactive microservice for managing product catalogs with multi-currency support. Products can be created with a specific currency and retrieved with real-time currency conversion.

## Running the Project

Make sure Docker is running, then:

```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

The API swagger is available at:
```
http://localhost:8080/catalog/swagger-ui/index.html
```

## Testing

```bash
./gradlew test
```

Tests use Testcontainers with PostgreSQL.

## Technologies

- Kotlin with coroutines for async operations
- Spring Boot 4 with WebFlux (reactive stack)
- PostgreSQL with R2DBC for reactive database access
- Arrow for functional error handling with Either
- Resilience4J for circuit breaker, retry, and time limiter patterns
- OpenAPI/Swagger for API documentation

## Project Structure

```
src/main/kotlin/com/muntoni/reactive/demo/catalog/
├── config/          # Configuration classes (router, R2DBC, resilience)
├── domain/          # Domain models with value classes
├── dto/             # Data transfer objects with validation
├── error/           # Error types and handlers
├── handler/         # HTTP handlers (request/response mapping)
├── repository/      # R2DBC repositories
└── service/         # Business logic and external API integration
```

## Code Style

The project follows functional programming patterns:

- Arrow's `Either` type for error handling instead of exceptions
- Value classes for domain primitives (ProductName, ProductPrice, Currency)
- Extension functions for transformations (Product.toOutputDto, OutputProductDto.convertTo)
- Coroutines with suspend functions for async operations
- Streaming with Kotlin Flow for reactive data processing