package com.broker.controller;

import com.broker.model.PricesResponse;
import com.broker.service.BrokerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/broker")
public class BrokerController {

    private final BrokerService brokerService;

    public BrokerController(BrokerService brokerService) {
        this.brokerService = brokerService;
    }

    @PostMapping("/init")
    public ResponseEntity<Map<String, String>> initializeBroker() {
        try {
            log.info("Manual initialization request received");
            brokerService.initializeBroker();
            
            Map<String, String> response = new HashMap<>();
            if (brokerService.isBrokerInitialized()) {
                response.put("status", "success");
                response.put("message", "Broker initialized successfully");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "pending");
                response.put("message", "Broker initialization in progress. Waiting for token from stock market app");
                return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
            }
        } catch (Exception e) {
            log.error("Error initializing broker", e);
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Error initializing broker: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping("/reply")
    public ResponseEntity<Map<String, String>> brokerReplyEndpoint(@RequestBody(required = false) String payload) {
        log.info("Received reply from stock market: {}", payload);
        Map<String, String> response = new HashMap<>();
        response.put("status", "received");
        response.put("message", "Reply received successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/token")
    public ResponseEntity<Map<String, String>> brokerTokenEndpoint(@RequestParam String token) {
        log.info("Received authorization token from stock market app");
        try {
            brokerService.setAuthorizationToken(token);
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Token accepted and stored");
            log.info("✓ Authorization token successfully set");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error setting token: {}", e.getMessage());
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Error setting token: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/prices")
    public ResponseEntity<?> getLastPrices() {
        PricesResponse pricesResponse = brokerService.getLastPrices();
        
        if (pricesResponse != null) {
            log.info("Returning last prices data");
            return ResponseEntity.ok(pricesResponse);
        } else {
            Map<String, String> response = new HashMap<>();
            response.put("status", "no_data");
            response.put("message", "No prices data available yet. Waiting for first fetch from stock market app");
            log.info("No prices data available");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getBrokerStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("broker_initialized", brokerService.isBrokerInitialized());
        status.put("has_prices_data", brokerService.getLastPrices() != null);
        status.put("message", "Broker status");
        return ResponseEntity.ok(status);
    }
}