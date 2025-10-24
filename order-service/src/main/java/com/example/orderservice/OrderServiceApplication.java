package com.example.orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 🚀 ORDER SERVICE APPLICATION - Main class with FeignClient enabled
 * 
 * Interview Points:
 * 1. @EnableFeignClients is MANDATORY to activate FeignClient functionality
 * 2. This annotation tells Spring to scan for @FeignClient interfaces
 * 3. Spring creates proxy implementations for all @FeignClient interfaces
 * 4. Without this annotation, you'll get "No qualifying bean" errors
 */
@SpringBootApplication
@EnableFeignClients  // 🎯 THIS IS CRUCIAL - Enables FeignClient scanning and proxy creation
public class OrderServiceApplication {

    public static void main(String[] args) {
        System.out.println("🚀 Starting Order Service with FeignClient on port 8082...");
        SpringApplication.run(OrderServiceApplication.class, args);
        System.out.println("✅ Order Service started successfully!");
        System.out.println("🔗 FeignClient enabled - ProductClient is ready to use!");
    }
}