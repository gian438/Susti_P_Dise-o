package com.techsolution.gestion_app.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador para la página principal
 */
@RestController
public class HomeController {

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", "¡Bienvenido a TechSolution API! 🚀");
        response.put("descripcion", "Sistema de gestión para ventas, inventario y reportes");
        response.put("version", "0.0.1-SNAPSHOT");
        response.put("java", "Java 21 LTS");
        response.put("framework", "Spring Boot 3.5.9");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("API Documentation", "/swagger-ui.html");
        endpoints.put("H2 Console", "/h2-console");
        endpoints.put("API JSON", "/v3/api-docs");
        endpoints.put("Productos", "/api/products");
        endpoints.put("Clientes", "/customers");
        endpoints.put("Pedidos", "/orders");
        endpoints.put("Pagos", "/payments");
        endpoints.put("Reportes", "/reports");
        endpoints.put("Admin", "/admin/payment-config");
        
        response.put("endpoints", endpoints);
        response.put("estado", "Funcionando correctamente ✅");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("service", "gestion-app");
        status.put("timestamp", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(status);
    }
}