# FeignClient Microservices Example

This project demonstrates the use of Spring Cloud OpenFeign for inter-service communication between microservices.

## Architecture
```
Order Service (8082) ---> Product Service (8081)
```

## 🏗️ Class-Level Flow Diagram

### **Complete Request Flow: OrderService → ProductService via FeignClient**

```mermaid
sequenceDiagram
    participant Client as External Client
    participant OC as OrderController
    participant OS as OrderService
    participant PC as ProductClient (FeignClient Proxy)
    participant CE as CustomEncoder
    participant HTTP as HTTP Client
    participant PS as ProductService
    participant CD as CustomDecoder
    participant CED as CustomErrorDecoder

    Note over Client,CED: Order Creation Flow with FeignClient

    Client->>+OC: POST /orders {customerId, productIds, quantity}
    OC->>+OS: createOrder(orderRequest)
    
    Note over OS: Business Logic: Need to validate products
    OS->>+PC: getProductById(productId)
    
    Note over PC: FeignClient Dynamic Proxy
    PC->>+CE: encode(request, bodyType)
    CE-->>PC: encoded request + custom headers
    
    PC->>+HTTP: HTTP GET /products/{id}
    Note over HTTP,PS: Actual Network Call
    HTTP->>+PS: GET localhost:8081/products/{id}
    
    alt Product Found (200 OK)
        PS-->>-HTTP: 200 OK + Product JSON
        HTTP-->>-PC: HTTP Response (200)
        PC->>+CD: decode(response, returnType)
        CD-->>-PC: Product object
        PC-->>-OS: Product object
        
    else Product Not Found (404)
        PS-->>HTTP: 404 Not Found
        HTTP-->>PC: HTTP Response (404)
        PC->>+CED: decode(methodKey, response)
        CED-->>-PC: ProductNotFoundException
        PC-->>OS: throws ProductNotFoundException
        OS-->>OC: Error handled gracefully
    end
    
    OS->>OS: Calculate total amount
    OS->>OS: Create Order entity
    OS-->>-OC: Order object
    OC-->>-Client: 201 Created + Order JSON

    Note over Client,CED: All custom components (Encoder/Decoder/ErrorDecoder) are invoked automatically
```

### **Class Interaction Details**

```
┌─────────────────────┐    ┌─────────────────────┐    ┌─────────────────────┐
│   OrderController   │    │    OrderService     │    │   ProductClient     │
│                     │    │                     │    │   (FeignClient)     │
├─────────────────────┤    ├─────────────────────┤    ├─────────────────────┤
│ + createOrder()     │───→│ + createOrder()     │───→│ + getProductById()  │
│ + getAllOrders()    │    │ + getAllOrders()    │    │ + getAllProducts()  │
│ + getOrderById()    │    │ + getOrderById()    │    │ + createProduct()   │
└─────────────────────┘    └─────────────────────┘    │ + updateProduct()   │
                                                      │ + deleteProduct()   │
                                                      └─────────┬───────────┘
                                                                │
                           ┌─────────────────────┐              │ Dynamic Proxy
                           │ ProductClientConfig │              │ Implementation
                           │                     │              │
                           ├─────────────────────┤              ▼
                           │ + encoder()         │    ┌─────────────────────┐
                           │ + decoder()         │    │   Spring Cloud      │
                           │ + errorDecoder()    │    │   FeignClient       │
                           │ + retryer()         │    │   Runtime Proxy     │
                           └─────────────────────┘    └─────────────────────┘
                                     │                          │
                         ┌───────────┼──────────┬───────────────┤
                         │           │          │               │
                         ▼           ▼          ▼               ▼
               ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐
               │CustomEncoder│ │CustomDecoder│ │CustomError  │ │CustomRetryer│
               │             │ │             │ │Decoder      │ │             │
               │Adds headers │ │Logs response│ │Handles 404  │ │Retry logic  │
               │Logs requests│ │Parses JSON  │ │Creates exc  │ │Exponential  │
               └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘
```

### **Step-by-Step Class Interactions**

1. **📞 Client Request**: `POST /orders` → `OrderController.createOrder()`

2. **🏪 Business Logic**: `OrderController` → `OrderService.createOrder()`

3. **🔍 Product Validation**: `OrderService` needs product details
   ```java
   // This triggers FeignClient magic
   Product product = productClient.getProductById(productId);
   ```

4. **🎭 FeignClient Proxy**: Spring creates dynamic proxy for `ProductClient`

5. **📦 Custom Encoding**: `CustomEncoder.encode()` 
   - Adds custom headers (`X-Request-Source: order-service`)
   - Logs request details

6. **🌐 HTTP Call**: Proxy converts method call to HTTP request
   ```
   GET http://localhost:8081/products/1 HTTP/1.1
   X-Request-Source: order-service
   ```

7. **🎯 Product Service**: Receives and processes the request

8. **📥 Response Processing**: 
   - **Success (200)**: `CustomDecoder.decode()` → Product object
   - **Error (404)**: `CustomErrorDecoder.decode()` → ProductNotFoundException

9. **🔄 Business Completion**: `OrderService` continues with order creation

## Services
1. **Product Service** (Port 8081): Provides product information
2. **Order Service** (Port 8082): Creates orders and fetches product details using FeignClient

## Running the Services
1. Start Product Service: `cd product-service && ./mvnw spring-boot:run`
2. Start Order Service: `cd order-service && ./mvnw spring-boot:run`

## Key FeignClient Features Demonstrated
- Basic HTTP client calls
- Custom Encoder/Decoder
- Error handling with ErrorDecoder
- Retry mechanisms with custom Retryer
- Configuration management
- Request/Response logging

## Interview Preparation
This project covers all major FeignClient concepts commonly asked in interviews.


1) What is FeignClient?

Declarative HTTP client by Netflix
"WHAT to call" not "HOW to call"
Available via Spring Cloud OpenFeign

2) How it Works Internally:
@EnableFeignClients → Scans interfaces → Creates Dynamic Proxy → 
InvocationHandler → Parses annotations → Builds HTTP request → 
Makes call → Decoder converts response