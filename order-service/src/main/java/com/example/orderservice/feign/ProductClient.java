package com.example.orderservice.feign;

import com.example.orderservice.model.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 🎯 FEIGN CLIENT INTERFACE - This is the HEART of FeignClient
 * 
 * Key Points for Interview:
 * 1. This is a DECLARATIVE HTTP client - we declare WHAT to call, not HOW
 * 2. No implementation needed - Spring creates proxy implementation at runtime
 * 3. Uses annotations to map HTTP operations
 * 4. Can be autowired and used like any Spring bean
 * 
 * @FeignClient annotation parameters:
 * - name: Logical name for the client (used for configuration)
 * - url: Base URL of the target service
 * - configuration: Custom configuration class (optional)
 */
@FeignClient(
    name = "product-service",                    // 📛 Logical name (used in application.properties)
    url = "http://localhost:8081",              // 🌐 Base URL of ProductService
    configuration = ProductClientConfig.class   // ⚙️ Custom configuration (we'll create this)
)
public interface ProductClient {
    
    /**
     * 🔍 GET single product by ID
     * Maps to: GET http://localhost:8081/products/{id}
     * 
     * Interview Points:
     * - @GetMapping creates GET HTTP request
     * - @PathVariable maps method parameter to URL path variable
     * - Return type defines response deserialization target
     */
    @GetMapping("/products/{id}")
    ResponseEntity<Product> getProductById(@PathVariable("id") Long productId);
    
    /**
     * 📋 GET all products with query parameters
     * Maps to: GET http://localhost:8081/products?category=Electronics&minPrice=100
     * 
     * Interview Points:
     * - @RequestParam creates query parameters
     * - Parameters are optional (required = false)
     * - Multiple query params are supported
     */
    @GetMapping("/products")
    ResponseEntity<List<Product>> getAllProducts(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "minPrice", required = false) Double minPrice,
            @RequestParam(value = "maxPrice", required = false) Double maxPrice
    );
    
    /**
     * 🔄 PUT request to update product
     * Maps to: PUT http://localhost:8081/products/update/{id}?sendMail=true
     * 
     * Interview Points:
     * - @PutMapping creates PUT HTTP request
     * - @RequestBody serializes object to JSON in request body
     * - @RequestParam adds query parameters
     * - @RequestHeader adds custom headers
     * - Method can combine path variables, query params, headers, and body
     */
    @PutMapping("/products/update/{id}")
    ResponseEntity<Product> updateProduct(
            @PathVariable("id") Long productId,
            @RequestParam(value = "sendMail", defaultValue = "false") boolean sendMail,
            @RequestHeader("X-User-ID") String userId,
            @RequestBody Product product
    );
    
    /**
     * ➕ POST request to create new product
     * Maps to: POST http://localhost:8081/products
     * 
     * Interview Points:
     * - @PostMapping creates POST HTTP request
     * - @RequestBody automatically serializes Product to JSON
     * - Content-Type: application/json header added automatically
     */
    @PostMapping("/products")
    ResponseEntity<Product> createProduct(@RequestBody Product product);
    
    /**
     * 🗑️ DELETE request to remove product
     * Maps to: DELETE http://localhost:8081/products/{id}
     * 
     * Interview Points:
     * - @DeleteMapping creates DELETE HTTP request
     * - ResponseEntity<Void> for operations that don't return data
     */
    @DeleteMapping("/products/{id}")
    ResponseEntity<Void> deleteProduct(@PathVariable("id") Long productId);
    
    /**
     * 🏥 Simple GET request for health check
     * Maps to: GET http://localhost:8081/products/health
     * 
     * Interview Points:
     * - Simple endpoint without parameters
     * - String return type for plain text responses
     */
    @GetMapping("/products/health")
    String getProductServiceHealth();
}

/**
 * 📚 INTERVIEW EXPLANATION:
 * 
 * Q: How does FeignClient work internally?
 * A: 
 * 1. At application startup, Spring scans for @FeignClient interfaces
 * 2. For each interface, it creates a DYNAMIC PROXY using Java's Proxy API
 * 3. The proxy implements InvocationHandler interface
 * 4. When you call a method, it goes to invoke() method of the proxy
 * 5. The proxy parses method annotations to build HTTP request
 * 6. It uses configured HTTP client (default: HttpURLConnection) to make the call
 * 7. Response is deserialized using configured decoder (default: Jackson)
 * 
 * Q: What happens if target service is down?
 * A: 
 * 1. Connection timeout → Retryer attempts retries
 * 2. After retries exhausted → ErrorDecoder handles the exception
 * 3. FeignException is thrown with HTTP status and response details
 * 
 * Q: How to handle different response types?
 * A: 
 * 1. Use different return types: ResponseEntity<T>, T, List<T>
 * 2. Configure custom Decoder for special formats
 * 3. Use @RequestMapping with consumes/produces for content negotiation
 */