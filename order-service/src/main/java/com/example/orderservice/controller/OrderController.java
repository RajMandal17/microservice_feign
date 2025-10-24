package com.example.orderservice.controller;

import com.example.orderservice.model.Order;
import com.example.orderservice.model.Product;
import com.example.orderservice.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 🎮 ORDER CONTROLLER - REST endpoints that demonstrate FeignClient usage
 */
@RestController
@RequestMapping("/orders")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    /**
     * ➕ Create new order (will call ProductService via FeignClient)
     */
    @PostMapping
    public ResponseEntity<Order> createOrder(@Valid @RequestBody Order order) {
        System.out.println("🎮 OrderController: Creating order for customer: " + order.getCustomerId());
        
        Order createdOrder = orderService.createOrder(order);
        
        if ("CONFIRMED".equals(createdOrder.getStatus())) {
            return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(createdOrder);
        }
    }
    
    /**
     * 📋 Get all orders
     */
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        System.out.println("🎮 OrderController: Getting all orders");
        
        List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }
    
    /**
     * 🔍 Get order by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        System.out.println("🎮 OrderController: Getting order by ID: " + id);
        
        Order order = orderService.getOrderById(id);
        
        if (order != null) {
            return ResponseEntity.ok(order);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 🔄 Update order products (refresh from ProductService)
     */
    @PutMapping("/{id}/refresh")
    public ResponseEntity<Order> refreshOrderProducts(@PathVariable Long id) {
        System.out.println("🎮 OrderController: Refreshing products for order: " + id);
        
        Order updatedOrder = orderService.updateOrderProducts(id);
        
        if (updatedOrder != null) {
            return ResponseEntity.ok(updatedOrder);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 📊 Get product catalog (demonstrates FeignClient with query parameters)
     */
    @GetMapping("/catalog")
    public ResponseEntity<List<Product>> getProductCatalog(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice) {
        
        System.out.println("🎮 OrderController: Getting product catalog with filters");
        
        List<Product> products = orderService.getProductCatalog(category, minPrice, maxPrice);
        return ResponseEntity.ok(products);
    }
    
    /**
     * 🏥 Health check for ProductService
     */
    @GetMapping("/health/product-service")
    public ResponseEntity<String> checkProductServiceHealth() {
        System.out.println("🎮 OrderController: Checking ProductService health");
        
        String healthStatus = orderService.checkProductServiceHealth();
        return ResponseEntity.ok(healthStatus);
    }
    
    /**
     * 🏥 Health check for OrderService itself
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Order Service is running on port 8082! 🚀");
    }
}