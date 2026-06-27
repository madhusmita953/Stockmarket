package com.broker.controller;

import com.broker.model.PricesResponse;
import com.broker.service.BrokerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/broker")
public class BrokerController {

    private final BrokerService brokerService;

    public BrokerController(BrokerService brokerService) {
        this.brokerService = brokerService;
    }

    @PostMapping("/init")
    public ResponseEntity<String> initializeBroker() {
        try {
            brokerService.initializeBroker();
            return ResponseEntity.ok("Broker initialized successfully");
        } catch (Exception e) {
            log.error("Error initializing broker", e);
            return ResponseEntity.status(500).body("Error initializing broker: " + e.getMessage());
        }
    }

    @PostMapping("/reply")
    public ResponseEntity<String> brokerReplyEndpoint(@RequestBody String payload) {
        log.info("Received reply from stock market: {}", payload);
        return ResponseEntity.ok("Reply received");
    }

    @PostMapping("/token")
    public ResponseEntity<String> brokerTokenEndpoint(@RequestParam String token) {
        log.info("Received authorization token: {}", token);
        brokerService.setAuthorizationToken(token);
        return ResponseEntity.ok("Token accepted");
    }

    @GetMapping("/prices")
    public ResponseEntity<PricesResponse> getLastPrices() {
        PricesResponse pricesResponse = brokerService.getLastPrices();
        
        if (pricesResponse != null) {
            return ResponseEntity.ok(pricesResponse);
        } else {
            return ResponseEntity.status(404).body(null);
        }
    }
}