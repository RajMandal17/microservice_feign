package com.example.productservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ProductServiceApplication {

    public static void main(String[] args) {
        System.out.println("🚀 Starting Product Service on port 8081...");
        SpringApplication.run(ProductServiceApplication.class, args);
        System.out.println("✅ Product Service started successfully!");
    }
}