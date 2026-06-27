package com.broker.listener;

import com.broker.service.BrokerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ApplicationEventListener {

    private final BrokerService brokerService;

    public ApplicationEventListener(BrokerService brokerService) {
        this.brokerService = brokerService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("==========================================");
        log.info("Application started successfully!");
        log.info("Broker app is running on port 8082");
        log.info("==========================================");
        
        try {
            log.info("Initializing broker registration with stock market app...");
            brokerService.initializeBroker();
            
            if (brokerService.isBrokerInitialized()) {
                log.info("✓ Broker initialization SUCCESSFUL");
                log.info("✓ Stock prices will be fetched every 30 seconds");
            } else {
                log.warn("⚠ Broker initialization pending - token not received yet");
                log.warn("Ensure stock market app is running on port 8081");
            }
        } catch (Exception e) {
            log.error("✗ Error during broker initialization: {}", e.getMessage());
            log.info("You can manually initialize the broker by calling: POST http://localhost:8082/api/v1/broker/init");
        }
        
        log.info("==========================================");
        log.info("Available endpoints:");
        log.info("  GET  http://localhost:8082/api/v1/broker/prices");
        log.info("  POST http://localhost:8082/api/v1/broker/init");
        log.info("  POST http://localhost:8082/api/v1/broker/token");
        log.info("==========================================");
    }
}