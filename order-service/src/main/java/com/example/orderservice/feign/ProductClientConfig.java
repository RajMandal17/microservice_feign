package com.example.orderservice.feign;

import feign.*;
import feign.codec.Decoder;
import feign.codec.Encoder;
import feign.codec.ErrorDecoder;
import feign.jackson.JacksonDecoder;
import feign.jackson.JacksonEncoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.concurrent.TimeUnit;

/**
 * 🔧 CUSTOM FEIGN CONFIGURATION CLASS
 * 
 * Interview Points:
 * 1. This configuration applies ONLY to ProductClient (specified in @FeignClient)
 * 2. You can have different configs for different FeignClients
 * 3. Each component (Encoder, Decoder, ErrorDecoder, etc.) can be customized
 * 4. This gives you fine-grained control over HTTP behavior
 */
@Configuration
public class ProductClientConfig {
    
    /**
     * 🎨 CUSTOM ENCODER - Converts Java objects to HTTP request body
     * 
     * Interview Points:
     * - Default encoder uses Jackson for JSON serialization
     * - You can create custom encoder for XML, protobuf, or other formats
     * - Encoder is called when you use @RequestBody annotation
     */
    @Bean
    public Encoder feignEncoder() {
        return new CustomEncoder();
    }
    
    /**
     * 🎭 CUSTOM DECODER - Converts HTTP response body to Java objects
     * 
     * Interview Points:
     * - Default decoder uses Jackson for JSON deserialization
     * - You can create custom decoder for XML, CSV, or other formats
     * - Decoder is called for method return types
     */
    @Bean
    public Decoder feignDecoder() {
        return new CustomDecoder();
    }
    
    /**
     * ❌ CUSTOM ERROR DECODER - Handles non-2xx HTTP status codes
     * 
     * Interview Points:
     * - Default throws FeignException for 4xx/5xx status codes
     * - Custom ErrorDecoder allows you to throw specific exceptions
     * - Can parse error response body and create meaningful exceptions
     */
    @Bean
    public ErrorDecoder errorDecoder() {
        return new CustomErrorDecoder();
    }
    
    /**
     * 🔄 CUSTOM RETRYER - Handles retry logic for failed requests
     * 
     * Interview Points:
     * - Default retries 5 times with exponential backoff
     * - Only retries on IOException (connection issues)
     * - Does NOT retry on 4xx/5xx (those go to ErrorDecoder)
     * - You can customize retry attempts, intervals, and conditions
     */
    @Bean
    public Retryer retryer() {
        // Custom retryer: 3 attempts, start with 1000ms, max 3000ms
        return new CustomRetryer(1000, 3000, 3);
    }
    
    /**
     * 📊 FEIGN LOGGER LEVEL - Controls request/response logging
     * 
     * Interview Points:
     * - NONE: No logging
     * - BASIC: Request method, URL, response status, execution time
     * - HEADERS: Basic + headers
     * - FULL: Everything including request/response bodies
     */
    @Bean
    Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }
    
    /**
     * 🕐 REQUEST OPTIONS - Timeout and connection settings
     * 
     * Interview Points:
     * - connectTimeout: Time to establish connection
     * - readTimeout: Time to read response after connection established
     * - Can also be configured in application.properties
     */
    @Bean
    public Request.Options requestOptions() {
        return new Request.Options(
            5000,  // connectTimeoutMillis
            10000, // readTimeoutMillis
            true   // followRedirects
        );
    }
}

/**
 * 🎨 CUSTOM ENCODER IMPLEMENTATION
 */
class CustomEncoder extends JacksonEncoder {
    
    @Override
    public void encode(Object object, Type bodyType, RequestTemplate template) {
        System.out.println("🎨 CustomEncoder: Encoding request body of type: " + bodyType);
        System.out.println("📝 CustomEncoder: Request body content: " + object);
        
        // Add custom header to all requests
        template.header("X-Encoded-By", "CustomEncoder");
        template.header("X-Timestamp", String.valueOf(System.currentTimeMillis()));
        
        // Call parent implementation for actual JSON encoding
        super.encode(object, bodyType, template);
        
        System.out.println("✅ CustomEncoder: Encoding completed");
    }
}

/**
 * 🎭 CUSTOM DECODER IMPLEMENTATION
 */
class CustomDecoder extends JacksonDecoder {
    
    @Override
    public Object decode(Response response, Type type) throws IOException {
        System.out.println("🎭 CustomDecoder: Decoding response for type: " + type);
        System.out.println("📊 CustomDecoder: Response status: " + response.status());
        System.out.println("🔗 CustomDecoder: Response headers: " + response.headers());
        
        // Call parent implementation for actual JSON decoding
        Object result = super.decode(response, type);
        
        System.out.println("✅ CustomDecoder: Decoding completed, result: " + result);
        return result;
    }
}

/**
 * ❌ CUSTOM ERROR DECODER IMPLEMENTATION
 */
class CustomErrorDecoder implements ErrorDecoder {
    
    private final ErrorDecoder defaultErrorDecoder = new Default();
    
    @Override
    public Exception decode(String methodKey, Response response) {
        System.out.println("❌ CustomErrorDecoder: Handling error for method: " + methodKey);
        System.out.println("📊 CustomErrorDecoder: Response status: " + response.status());
        
        try {
            // Read response body for custom error handling
            String errorBody = response.body() != null ? 
                new String(response.body().asInputStream().readAllBytes()) : "No response body";
            
            System.out.println("📝 CustomErrorDecoder: Error response body: " + errorBody);
            
            // Handle different status codes with custom exceptions
            switch (response.status()) {
                case 400:
                    return new ProductValidationException("Bad Request: " + errorBody);
                case 404:
                    return new ProductNotFoundException("Product not found: " + errorBody);
                case 500:
                    return new ProductServiceException("Internal server error: " + errorBody);
                default:
                    return defaultErrorDecoder.decode(methodKey, response);
            }
        } catch (IOException e) {
            System.err.println("❌ CustomErrorDecoder: Error reading response body: " + e.getMessage());
            return defaultErrorDecoder.decode(methodKey, response);
        }
    }
}

/**
 * 🔄 CUSTOM RETRYER IMPLEMENTATION
 */
class CustomRetryer implements Retryer {
    
    private final long period;
    private final long maxPeriod;
    private final int maxAttempts;
    private int attempt;
    private long sleptForMillis;
    
    public CustomRetryer(long period, long maxPeriod, int maxAttempts) {
        this.period = period;
        this.maxPeriod = maxPeriod;
        this.maxAttempts = maxAttempts;
        this.attempt = 1;
        this.sleptForMillis = 0;
    }
    
    @Override
    public void continueOrPropagate(RetryableException e) {
        System.out.println("🔄 CustomRetryer: Retry attempt " + attempt + " of " + maxAttempts);
        System.out.println("⏰ CustomRetryer: Exception occurred: " + e.getMessage());
        
        if (attempt++ >= maxAttempts) {
            System.out.println("❌ CustomRetryer: Max attempts reached, propagating exception");
            throw e;
        }
        
        long interval = nextMaxInterval();
        System.out.println("⏳ CustomRetryer: Waiting " + interval + "ms before next attempt");
        
        try {
            Thread.sleep(interval);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
            throw e;
        }
        
        sleptForMillis += interval;
    }
    
    long nextMaxInterval() {
        long interval = (long) (period * Math.pow(1.5, attempt - 1));
        return Math.min(interval, maxPeriod);
    }
    
    @Override
    public Retryer clone() {
        return new CustomRetryer(period, maxPeriod, maxAttempts);
    }
}

/**
 * 🚨 CUSTOM EXCEPTION CLASSES
 */
class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String message) {
        super(message);
    }
}

class ProductValidationException extends RuntimeException {
    public ProductValidationException(String message) {
        super(message);
    }
}

class ProductServiceException extends RuntimeException {
    public ProductServiceException(String message) {
        super(message);
    }
}