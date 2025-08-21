# Shopping Cart Implementation - Spring Boot

A Spring Boot implementation of a shopping cart system that integrates with the Price API to provide basic shopping cart capabilities.

## Features

- Add products to the cart with specified quantities
- Automatic price retrieval from the Price API using RestTemplate
- Cart state calculations (subtotal, tax at 12.5%, total)
- Proper rounding to two decimal places using `RoundingMode.CEILING`
- Thread-safe operations using ConcurrentHashMap
- Comprehensive unit and integration tests
- Dependency injection and Spring Boot best practices

## Project Structure

```
src/
├── main/
│   ├── java/com/example/shoppingcart/
│   │   ├── ShoppingCartApplication.java       # Main Spring Boot application
│   │   ├── config/
│   │   │   └── AppConfig.java                 # Application configuration
│   │   ├── exception/
│   │   │   └── PriceApiException.java         # Custom exception for API errors
│   │   ├── model/
│   │   │   ├── CartItem.java                  # Cart item model
│   │   │   ├── CartState.java                 # Cart state model
│   │   │   └── ProductPriceResponse.java      # API response model
│   │   └── service/
│   │       ├── PriceApiClient.java            # Price API client
│   │       └── ShoppingCartService.java       # Main cart service
│   └── resources/
│       ├── application.properties             # Main configuration
│       └── application-test.properties        # Test configuration
└── test/
    └── java/com/example/shoppingcart/
        ├── model/
        │   └── CartItemTest.java              # Cart item unit tests
        └── service/
            ├── PriceApiClientTest.java        # API client unit tests
            ├── ShoppingCartServiceTest.java   # Service unit tests
            └── ShoppingCartIntegrationTest.java # Integration tests
```

## Usage

### Basic Usage Example

```java
@Autowired
private ShoppingCartService cartService;

// Add products to the cart
cartService.addProduct("cornflakes", 1);
cartService.addProduct("weetabix", 2);

// Get current cart state
CartState state = cartService.calculateState();
System.out.println("Subtotal: £" + state.getSubtotal());
System.out.println("Tax: £" + state.getTax());
System.out.println("Total: £" + state.getTotal());

// View cart items
Map<String, CartItem> items = cartService.getItems();
for (CartItem item : items.values()) {
    System.out.println(item.getQuantity() + " x " + item.getName() + 
                      " @ £" + item.getUnitPrice() + " each");
}
```

## Running the Application

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Build and Run

```bash
# Build the project
mvn clean compile

# Run tests
mvn test

# Run with verbose test output
mvn test -Dtest=ShoppingCartServiceTest

# Run integration tests (requires internet)
mvn test -Dtest=ShoppingCartIntegrationTest

# Package the application
mvn package

# Run the application
mvn spring-boot:run
```

## Key Design Decisions

### 1. **Spring Boot Architecture**
- Used `@Service` for business logic layer
- `@Component` for API client with dependency injection
- `@Configuration` for bean definitions
- Proper separation of concerns across layers

### 2. **Thread Safety**
- Used `ConcurrentHashMap` for thread-safe cart operations
- Atomic operations using `compute()` method for adding items

### 3. **BigDecimal for Precision**
- All monetary calculations use `BigDecimal` to avoid floating-point precision issues
- Proper rounding using `RoundingMode.CEILING` as specified

### 4. **Exception Handling**
- Custom `PriceApiException` for API-related errors
- Proper validation with `IllegalArgumentException` for invalid inputs


### 5. **Dependency Injection**
- Constructor injection for better testability
- Configurable base URL via `application.properties`
- Mockable dependencies for unit testing

### 6. **Comprehensive Testing**
- Unit tests with Mockito for isolated testing
- Integration tests with real API calls
- Test coverage for all major scenarios and edge cases

## Configuration

### Application Properties

```properties
# Price API Configuration
price.api.base-url=https://equalexperts.github.io

# Logging Configuration
logging.level.com.example.shoppingcart=INFO
```

## Implementation Details

### Classes

- **`ShoppingCartService`**: Main service class with cart operations
- **`PriceApiClient`**: Handles HTTP communication with Price API
- **`CartItem`**: Immutable model representing cart items
- **`CartState`**: Immutable model for calculated cart totals
- **`ProductPriceResponse`**: JSON response model for API calls

### Key Features

1. **Proper Validation**: Input validation for product names and quantities
2. **Error Handling**: Comprehensive exception handling for API failures
3. **Thread Safety**: Safe for concurrent access using ConcurrentHashMap
4. **Immutability**: Models are designed to be immutable where appropriate
5. **Testability**: High test coverage with both unit and integration tests

## Assumptions

1. **Product Quantities**: Only positive integer quantities are allowed
2. **Currency**: All prices assumed to be in same currency (£)
3. **Tax Rate**: Fixed at 12.5% as specified
4. **API Availability**: Price API assumed to be available and return valid responses
5. **Product Names**: Must match API endpoints exactly (case-sensitive)
6. **Rounding**: Always round up using CEILING mode as specified

## Trade-offs

1. **Simplicity vs Features**: Kept minimal as requested, avoided:
    - Persistent storage (in-memory only)
    - User management
    - Complex pricing rules
    - Product catalogs

2. **Performance vs Simplicity**:
    - No caching of API responses (could be added for frequent lookups)
    - Synchronous API calls (could be made async for better performance)

3. **Error Handling**: Basic error handling implemented, could be enhanced with:
    - Retry mechanisms with exponential backoff
    - Circuit breaker pattern for API resilience
    - More granular exception types

4. **Validation**: Minimal validation, could be extended with:
    - Bean validation annotations
    - Product catalog validation
    - Price reasonableness checks

## Dependencies

- **Spring Boot Starter**: Core Spring Boot functionality
- **Spring Boot Starter Web**: For RestTemplate and web components
- **Spring Boot Starter Test**: Testing framework with JUnit 5 and Mockito
- **Jackson**: JSON serialization/deserialization
- **Spring Boot Starter Validation**: For input validation

## Available Products

The API supports the following products:
- `cheerios`
- `cornflakes`
- `frosties`
- `shreddies`
- `weetabix`

## Testing

### Unit Tests
- `CartItemTest`: Tests for cart item model
- `PriceApiClientTest`: Tests for API client with mocked HTTP calls
- `ShoppingCartServiceTest`: Tests for main service logic with mocked dependencies

### Integration Tests
- `ShoppingCartIntegrationTest`: End-to-end tests with real API calls

Run specific test categories:
```bash
# Unit tests only
mvn test -Dtest="**/*Test"

# Integration tests only  
mvn test -Dtest="**/*IntegrationTest"
```