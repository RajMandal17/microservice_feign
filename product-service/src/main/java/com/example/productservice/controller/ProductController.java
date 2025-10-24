package com.example.productservice.controller;

import com.example.productservice.model.Product;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/products")
public class ProductController {
    
    // In-memory storage for demo purposes
    private List<Product> products = new ArrayList<>();
    
    public ProductController() {
        // Initialize some sample data
        products.add(new Product(1L, "Laptop", 999.99, "High-performance laptop", "Electronics", 10));
        products.add(new Product(2L, "Phone", 699.99, "Latest smartphone", "Electronics", 25));
        products.add(new Product(3L, "Book", 29.99, "Programming book", "Books", 50));
        products.add(new Product(4L, "Coffee Mug", 15.99, "Ceramic coffee mug", "Kitchen", 100));
    }
    
    /**
     * GET /products/{id} - Get product by ID
     * This endpoint will be called by OrderService via FeignClient
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        System.out.println("🔍 ProductService: Received request for product ID: " + id);
        
        // Simulate some processing delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        Optional<Product> product = products.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst();
        
        if (product.isPresent()) {
            System.out.println("✅ ProductService: Found product: " + product.get().getName());
            return ResponseEntity.ok(product.get());
        } else {
            System.out.println("❌ ProductService: Product not found for ID: " + id);
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * GET /products - Get all products with optional filtering
     */
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice) {
        
        System.out.println("📋 ProductService: Getting all products with filters - category: " + category + 
                          ", minPrice: " + minPrice + ", maxPrice: " + maxPrice);
        
        List<Product> filteredProducts = products.stream()
                .filter(p -> category == null || p.getCategory().equalsIgnoreCase(category))
                .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .toList();
        
        return ResponseEntity.ok(filteredProducts);
    }
    
    /**
     * PUT /products/update/{id} - Update product
     * Demonstrates PUT method with request body and query parameters
     */
    @PutMapping("/update/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean sendMail,
            @RequestHeader(value = "X-User-ID", required = false) String userId,
            @Valid @RequestBody Product updatedProduct) {
        
        System.out.println("🔄 ProductService: Updating product ID: " + id + 
                          ", sendMail: " + sendMail + ", userId: " + userId);
        
        // Simulate validation error for demo
        if (updatedProduct.getId() == null) {
            System.out.println("❌ ProductService: Validation error - Product ID is required in body");
            return ResponseEntity.badRequest().build();
        }
        
        Optional<Product> existingProduct = products.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst();
        
        if (existingProduct.isPresent()) {
            Product product = existingProduct.get();
            product.setName(updatedProduct.getName());
            product.setPrice(updatedProduct.getPrice());
            product.setDescription(updatedProduct.getDescription());
            product.setCategory(updatedProduct.getCategory());
            product.setStock(updatedProduct.getStock());
            
            if (sendMail) {
                System.out.println("📧 ProductService: Sending notification email for product update");
            }
            
            System.out.println("✅ ProductService: Product updated successfully");
            return ResponseEntity.ok(product);
        } else {
            System.out.println("❌ ProductService: Product not found for update");
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * POST /products - Create new product
     */
    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        System.out.println("➕ ProductService: Creating new product: " + product.getName());
        
        // Generate new ID
        Long newId = products.stream()
                .mapToLong(Product::getId)
                .max()
                .orElse(0L) + 1;
        
        product.setId(newId);
        products.add(product);
        
        System.out.println("✅ ProductService: Product created with ID: " + newId);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }
    
    /**
     * DELETE /products/{id} - Delete product
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        System.out.println("🗑️ ProductService: Deleting product ID: " + id);
        
        boolean removed = products.removeIf(p -> p.getId().equals(id));
        
        if (removed) {
            System.out.println("✅ ProductService: Product deleted successfully");
            return ResponseEntity.noContent().build();
        } else {
            System.out.println("❌ ProductService: Product not found for deletion");
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * GET /products/health - Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Product Service is running on port 8081! 🚀");
    }
}