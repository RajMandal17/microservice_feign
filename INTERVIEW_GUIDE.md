# 🎯 FeignClient Interview Preparation Guide

## 📚 Core Concepts You MUST Know

### 1. What is FeignClient? ⭐⭐⭐
**Answer:** 
- FeignClient is a **declarative HTTP client** developed by Netflix
- **Declarative** means we tell "WHAT to do", not "HOW to do"
- It's available in Spring Boot via **Spring Cloud OpenFeign** library
- It simplifies HTTP calls between microservices by using annotations

### 2. How does FeignClient work internally? ⭐⭐⭐
**Answer:**
```
1. Application Startup:
   └── @EnableFeignClients scans for @FeignClient interfaces
   └── For each interface, Spring creates Dynamic Proxy
   └── Proxy implements InvocationHandler

2. Method Invocation:
   └── When you call productClient.getProduct(1)
   └── Goes to InvocationHandler.invoke()
   └── Parses annotations to build HTTP request
   └── Uses HTTP client to make actual call
   └── Uses Decoder to convert response to Java object
```

### 3. Key Components of FeignClient ⭐⭐⭐

| Component | Purpose | Default Implementation |
|-----------|---------|----------------------|
| **Encoder** | Java Object → HTTP Request Body | JacksonEncoder (JSON) |
| **Decoder** | HTTP Response Body → Java Object | JacksonDecoder (JSON) |
| **ErrorDecoder** | Handle 4xx/5xx status codes | Default (throws FeignException) |
| **Retryer** | Retry logic for failed requests | Retryer.Default (5 attempts) |
| **HTTP Client** | Actual HTTP communication | HttpURLConnection |
| **Logger** | Request/Response logging | Slf4jLogger |

## 🔥 Common Interview Questions & Answers

### Q1: What's the difference between FeignClient and RestTemplate? ⭐⭐⭐
**Answer:**
```java
// RestTemplate (Imperative)
@Autowired
private RestTemplate restTemplate;

public Product getProduct(Long id) {
    String url = "http://product-service/products/" + id;
    return restTemplate.getForObject(url, Product.class);
}

// FeignClient (Declarative) 
@FeignClient(name = "product-service", url = "http://localhost:8081")
public interface ProductClient {
    @GetMapping("/products/{id}")
    Product getProduct(@PathVariable Long id);
}
```

**Key Differences:**
- **Code Style**: FeignClient is declarative, RestTemplate is imperative
- **Boilerplate**: FeignClient reduces boilerplate code significantly
- **Error Handling**: FeignClient has built-in error handling via ErrorDecoder
- **Retry Logic**: FeignClient has built-in retry mechanism
- **Load Balancing**: FeignClient integrates better with Spring Cloud LoadBalancer

### Q2: How to handle timeouts in FeignClient? ⭐⭐⭐
**Answer:**
```properties
# Global timeout for all FeignClients
feign.client.config.default.connect-timeout=5000
feign.client.config.default.read-timeout=10000

# Specific timeout for particular client
feign.client.config.product-service.connect-timeout=3000
feign.client.config.product-service.read-timeout=8000
```

```java
// Or via Configuration class
@Bean
public Request.Options requestOptions() {
    return new Request.Options(
        5000,  // connectTimeoutMillis
        10000, // readTimeoutMillis
        true   // followRedirects
    );
}
```

### Q3: How does retry mechanism work? ⭐⭐⭐
**Answer:**
- **When it retries**: Only on IOException (network issues), NOT on 4xx/5xx
- **Default behavior**: 5 attempts with exponential backoff
- **Initial delay**: 100ms
- **Max delay**: 1 second
- **Flow**: Try → IOException → Retryer → Try → ... → ErrorDecoder (after retries exhausted)

```java
// Custom Retryer
@Bean
public Retryer retryer() {
    return new Retryer.Default(1000, 3000, 3); // period, maxPeriod, maxAttempts
}

// No retry
@Bean 
public Retryer retryer() {
    return Retryer.NEVER_RETRY;
}
```

### Q4: What is @FeignClient name parameter used for? ⭐⭐
**Answer:**
The `name` parameter serves multiple purposes:
1. **Logical identifier** for the client
2. **Configuration key** in application.properties
3. **Service discovery** (when using Eureka/Consul)
4. **Load balancing** (when multiple instances exist)

```java
@FeignClient(name = "product-service", url = "http://localhost:8081")
public interface ProductClient {
    // methods...
}
```

```properties
# Configuration using the name
feign.client.config.product-service.connect-timeout=5000
feign.client.config.product-service.read-timeout=10000
```

### Q5: How to handle different HTTP methods? ⭐⭐
**Answer:**
```java
@FeignClient(name = "product-service", url = "http://localhost:8081")
public interface ProductClient {
    
    // GET with path variable
    @GetMapping("/products/{id}")
    Product getProduct(@PathVariable Long id);
    
    // GET with query parameters
    @GetMapping("/products")
    List<Product> getProducts(@RequestParam String category,
                              @RequestParam Double minPrice);
    
    // POST with request body
    @PostMapping("/products")
    Product createProduct(@RequestBody Product product);
    
    // PUT with path variable, query param, header, and body
    @PutMapping("/products/{id}")
    Product updateProduct(@PathVariable Long id,
                          @RequestParam boolean sendMail,
                          @RequestHeader("X-User-ID") String userId,
                          @RequestBody Product product);
    
    // DELETE
    @DeleteMapping("/products/{id}")
    void deleteProduct(@PathVariable Long id);
}
```

### Q6: How to create custom ErrorDecoder? ⭐⭐⭐
**Answer:**
```java
@Component
public class CustomErrorDecoder implements ErrorDecoder {
    
    @Override
    public Exception decode(String methodKey, Response response) {
        switch (response.status()) {
            case 400:
                return new BadRequestException("Bad request");
            case 404:
                return new NotFoundException("Resource not found");
            case 500:
                return new InternalServerException("Internal server error");
            default:
                return new FeignException.Default(response.status(), 
                    "Unexpected error", response.request(), null, null);
        }
    }
}

@Configuration
public class FeignConfig {
    @Bean
    public ErrorDecoder errorDecoder() {
        return new CustomErrorDecoder();
    }
}
```

### Q7: What happens if target service is down? ⭐⭐
**Answer:**
```
1. Connection attempt → Connection timeout
2. Retryer kicks in → Retries based on configuration
3. All retries exhausted → ErrorDecoder handles the exception
4. Either custom exception (if ErrorDecoder) or FeignException thrown
5. Calling service needs to handle the exception
```

### Q8: How to enable request/response logging? ⭐⭐
**Answer:**
```properties
# Application properties
feign.client.config.product-service.logger-level=FULL
logging.level.com.example.orderservice.feign.ProductClient=DEBUG
```

```java
// Configuration class
@Bean
Logger.Level feignLoggerLevel() {
    return Logger.Level.FULL; // NONE, BASIC, HEADERS, FULL
}
```

**Log Levels:**
- **NONE**: No logging (default)
- **BASIC**: Request method, URL, response status, execution time
- **HEADERS**: Basic + request/response headers  
- **FULL**: Everything including request/response bodies

### Q9: Can we use FeignClient with Service Discovery? ⭐⭐
**Answer:**
Yes! When using Eureka or Consul:

```java
// No URL needed - resolved via service discovery
@FeignClient(name = "product-service") 
public interface ProductClient {
    @GetMapping("/products/{id}")
    Product getProduct(@PathVariable Long id);
}
```

Add dependency:
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

### Q10: How to configure different HTTP clients? ⭐⭐
**Answer:**
```xml
<!-- For OkHttp -->
<dependency>
    <groupId>io.github.openfeign</groupId>
    <artifactId>feign-okhttp</artifactId>
</dependency>

<!-- For Apache HttpClient -->
<dependency>
    <groupId>io.github.openfeign</groupId>
    <artifactId>feign-httpclient</artifactId>
</dependency>
```

```properties
# Use OkHttp
feign.okhttp.enabled=true

# Use Apache HttpClient  
feign.httpclient.enabled=true
```

## 🚨 Common Pitfalls & How to Avoid Them

### 1. Forgetting @EnableFeignClients ❌
```java
@SpringBootApplication
// @EnableFeignClients  ← Missing this!
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```
**Result**: `No qualifying bean of type 'ProductClient'`

### 2. Incorrect parameter mapping ❌
```java
// Wrong
@GetMapping("/products/{id}")
Product getProduct(@PathVariable String productId); // Parameter name mismatch

// Correct  
@GetMapping("/products/{id}")
Product getProduct(@PathVariable("id") String productId);
```

### 3. Not handling exceptions ❌
```java
// Wrong - no exception handling
public Order createOrder(Order order) {
    Product product = productClient.getProduct(order.getProductId());
    return processOrder(order, product);
}

// Correct - with exception handling
public Order createOrder(Order order) {
    try {
        Product product = productClient.getProduct(order.getProductId());
        return processOrder(order, product);
    } catch (FeignException.NotFound e) {
        throw new ProductNotFoundException("Product not found");
    } catch (FeignException e) {
        throw new ServiceUnavailableException("Product service unavailable");
    }
}
```

## 🎯 Advanced Topics for Senior Interviews

### 1. Circuit Breaker Integration
```java
@FeignClient(name = "product-service", 
             fallback = ProductClientFallback.class)
public interface ProductClient {
    @GetMapping("/products/{id}")
    Product getProduct(@PathVariable Long id);
}

@Component
public class ProductClientFallback implements ProductClient {
    @Override
    public Product getProduct(Long id) {
        return new Product(id, "Fallback Product", 0.0, "Service unavailable", "Unknown", 0);
    }
}
```

### 2. Custom Interceptors
```java
@Component
public class FeignInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate template) {
        template.header("Authorization", "Bearer " + getToken());
        template.header("X-Request-ID", UUID.randomUUID().toString());
    }
}
```

### 3. Conditional FeignClient
```java
@FeignClient(name = "product-service", 
             url = "${product-service.url:http://localhost:8081}")
public interface ProductClient {
    // This allows different URLs for different environments
}
```

## 🧪 Testing FeignClient

### 1. Unit Testing with Mockito
```java
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    
    @Mock
    private ProductClient productClient;
    
    @InjectMocks
    private OrderService orderService;
    
    @Test
    void testCreateOrder() {
        // Given
        Product mockProduct = new Product(1L, "Test Product", 99.99, "Description", "Category", 10);
        when(productClient.getProductById(1L)).thenReturn(ResponseEntity.ok(mockProduct));
        
        // When
        Order order = new Order("customer1", List.of(1L), 2);
        Order result = orderService.createOrder(order);
        
        // Then
        assertEquals("CONFIRMED", result.getStatus());
        assertEquals(199.98, result.getTotalAmount());
    }
}
```

### 2. Integration Testing with WireMock
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductClientIntegrationTest {
    
    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().port(8081))
            .build();
    
    @Autowired
    private ProductClient productClient;
    
    @Test
    void testGetProduct() {
        // Given
        wireMock.stubFor(get(urlEqualTo("/products/1"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":1,\"name\":\"Test Product\"}")));
        
        // When
        ResponseEntity<Product> response = productClient.getProductById(1L);
        
        // Then
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Test Product", response.getBody().getName());
    }
}
```

## 📝 Quick Reference Cheat Sheet

| Annotation | Purpose | Example |
|------------|---------|---------|
| `@EnableFeignClients` | Enable FeignClient scanning | On main class |
| `@FeignClient` | Mark interface as Feign client | `@FeignClient(name="service")` |
| `@GetMapping` | HTTP GET request | `@GetMapping("/products/{id}")` |
| `@PostMapping` | HTTP POST request | `@PostMapping("/products")` |
| `@PathVariable` | URL path parameter | `@PathVariable("id") Long id` |
| `@RequestParam` | Query parameter | `@RequestParam String category` |
| `@RequestHeader` | HTTP header | `@RequestHeader("Auth") String token` |
| `@RequestBody` | Request body | `@RequestBody Product product` |

Remember: **Practice explaining these concepts out loud!** The key to interview success is being able to explain complex concepts in simple terms with real examples. 🚀