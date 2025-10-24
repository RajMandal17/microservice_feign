package com.example.orderservice.service;

import com.example.orderservice.feign.ProductClient;
import com.example.orderservice.model.Order;
import com.example.orderservice.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 🏪 ORDER SERVICE - Business logic that uses FeignClient
 * 
 * Interview Points:
 * 1. This service demonstrates how to use FeignClient in business logic
 * 2. ProductClient is injected like any other Spring bean
 * 3. Error handling with try-catch for FeignClient calls
 * 4. Combining data from multiple service calls
 */
@Service
public class OrderService {
    
    // In-memory storage for demo
    private final List<Order> orders = new ArrayList<>();
    private final AtomicLong orderIdGenerator = new AtomicLong(1);
    
    // 🎯 FEIGN CLIENT INJECTION - This is how we use FeignClient
    @Autowired
    private ProductClient productClient;
    
    /**
     * 📦 Create new order by fetching product details via FeignClient
     */
    public Order createOrder(Order orderRequest) {
        System.out.println("🏪 OrderService: Creating order for customer: " + orderRequest.getCustomerId());
        
        // Generate order ID
        orderRequest.setId(orderIdGenerator.getAndIncrement());
        
        try {
            // 🌐 FEIGN CLIENT CALL - Fetch product details
            List<Product> products = fetchProductDetails(orderRequest.getProductIds());
            orderRequest.setProducts(products);
            
            // Calculate total amount
            double totalAmount = products.stream()
                    .mapToDouble(Product::getPrice)
                    .sum() * orderRequest.getQuantity();
            orderRequest.setTotalAmount(totalAmount);
            orderRequest.setStatus("CONFIRMED");
            
            // Save order
            orders.add(orderRequest);
            
            System.out.println("✅ OrderService: Order created successfully with ID: " + orderRequest.getId());
            return orderRequest;
            
        } catch (Exception e) {
            System.err.println("❌ OrderService: Error creating order: " + e.getMessage());
            orderRequest.setStatus("FAILED");
            orderRequest.setProducts(new ArrayList<>());
            return orderRequest;
        }
    }
    
    /**
     * 🔍 Fetch product details using FeignClient
     */
    private List<Product> fetchProductDetails(List<Long> productIds) {
        System.out.println("🔍 OrderService: Fetching details for products: " + productIds);
        
        List<Product> products = new ArrayList<>();
        
        for (Long productId : productIds) {
            try {
                // 🌐 FEIGN CLIENT CALL - Individual product fetch
                ResponseEntity<Product> response = productClient.getProductById(productId);
                
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    products.add(response.getBody());
                    System.out.println("✅ OrderService: Fetched product: " + response.getBody().getName());
                } else {
                    System.out.println("⚠️ OrderService: Product not found: " + productId);
                }
                
            } catch (Exception e) {
                System.err.println("❌ OrderService: Error fetching product " + productId + ": " + e.getMessage());
                // Continue with other products even if one fails
            }
        }
        
        return products;
    }
    
    /**
     * 📋 Get all orders
     */
    public List<Order> getAllOrders() {
        System.out.println("📋 OrderService: Fetching all orders, count: " + orders.size());
        return new ArrayList<>(orders);
    }
    
    /**
     * 🔍 Get order by ID
     */
    public Order getOrderById(Long orderId) {
        System.out.println("🔍 OrderService: Fetching order by ID: " + orderId);
        
        return orders.stream()
                .filter(order -> order.getId().equals(orderId))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * 🔄 Update order with latest product information
     */
    public Order updateOrderProducts(Long orderId) {
        System.out.println("🔄 OrderService: Updating product info for order: " + orderId);
        
        Order order = getOrderById(orderId);
        if (order == null) {
            System.out.println("❌ OrderService: Order not found: " + orderId);
            return null;
        }
        
        try {
            // 🌐 FEIGN CLIENT CALL - Refresh product details
            List<Product> updatedProducts = fetchProductDetails(order.getProductIds());
            order.setProducts(updatedProducts);
            
            // Recalculate total
            double totalAmount = updatedProducts.stream()
                    .mapToDouble(Product::getPrice)
                    .sum() * order.getQuantity();
            order.setTotalAmount(totalAmount);
            
            System.out.println("✅ OrderService: Order updated successfully");
            return order;
            
        } catch (Exception e) {
            System.err.println("❌ OrderService: Error updating order: " + e.getMessage());
            return order;
        }
    }
    
    /**
     * 📊 Get product catalog using FeignClient (demonstrates query parameters)
     */
    public List<Product> getProductCatalog(String category, Double minPrice, Double maxPrice) {
        System.out.println("📊 OrderService: Fetching product catalog with filters");
        
        try {
            // 🌐 FEIGN CLIENT CALL - With query parameters
            ResponseEntity<List<Product>> response = productClient.getAllProducts(category, minPrice, maxPrice);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                System.out.println("✅ OrderService: Retrieved " + response.getBody().size() + " products");
                return response.getBody();
            }
            
        } catch (Exception e) {
            System.err.println("❌ OrderService: Error fetching product catalog: " + e.getMessage());
        }
        
        return new ArrayList<>();
    }
    
    /**
     * 🏥 Check product service health using FeignClient
     */
    public String checkProductServiceHealth() {
        System.out.println("🏥 OrderService: Checking ProductService health");
        
        try {
            // 🌐 FEIGN CLIENT CALL - Simple GET request
            String healthResponse = productClient.getProductServiceHealth();
            System.out.println("✅ OrderService: ProductService health: " + healthResponse);
            return healthResponse;
            
        } catch (Exception e) {
            String errorMsg = "ProductService is DOWN: " + e.getMessage();
            System.err.println("❌ OrderService: " + errorMsg);
            return errorMsg;
        }
    }
}