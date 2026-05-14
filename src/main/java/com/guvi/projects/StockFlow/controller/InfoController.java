package com.guvi.projects.StockFlow.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller to provide project info and API endpoints at the root path.
 */
@RestController
@RequestMapping("/")
public class InfoController {

    /**
     * Returns a JSON object with project details and a list of all API endpoints.
     *
     * @return a map containing project information and API endpoints
     */
    @GetMapping
    public Map<String, Object> getInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("project", "StockFlow - Inventory & Order Management System");
        info.put("description", "A RESTful API for managing inventory, products, and orders. "
                + "The system provides secure endpoints for user authentication, product management, "
                + "and order processing. Built with Spring Boot, PostgreSQL, and JWT security.");
        info.put("version", "1.0");
        info.put("baseUrl", "https://stockflow-v1.onrender.com");

        // List of available API endpoints (as examples)
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("POST /api/auth/register", "Register a new user");
        endpoints.put("POST /api/auth/login", "Authenticate user and get JWT token");
        endpoints.put("POST /api/admin/categories", "Create a new category (Admin only)");
        endpoints.put("GET /api/admin/categories", "Get all categories (Admin only)");
        endpoints.put("GET /api/admin/products", "Get products with filters (Admin only)");
        endpoints.put("POST /api/admin/products", "Create a new product (Admin only)");
        endpoints.put("PUT /api/admin/products/{id}", "Update product details (Admin only)");
        endpoints.put("DELETE /api/admin/products/{id}", "Delete a product (Admin only)");
        endpoints.put("POST /api/user/orders", "Place a new order (User only)");
        endpoints.put("POST /api/user/orders/{id}/cancel", "Cancel an existing order (User only)");
        endpoints.put("GET /api/user/orders", "Get paginated orders for the user (User only)");

        info.put("endpoints", endpoints);
        return info;
    }
}