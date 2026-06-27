package com.broker.service;

import com.broker.model.BrokerRegistrationResponse;
import com.broker.model.PricesResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BrokerService {

    @Value("${stock-market.app.reply-url}")
    private String replyUrl;

    @Value("${stock-market.app.token-url}")
    private String tokenUrl;

    private final StockMarketClientService stockMarketClientService;
    private final ObjectMapper objectMapper;
    
    private String authorizationToken;
    private PricesResponse lastPricesData;
    private boolean brokerInitialized = false;

    public BrokerService(StockMarketClientService stockMarketClientService, ObjectMapper objectMapper) {
        this.stockMarketClientService = stockMarketClientService;
        this.objectMapper = objectMapper;
    }

    public void initializeBroker() {
        if (brokerInitialized) {
            log.info("Broker already initialized");
            return;
        }
        
        try {
            log.info("Initializing broker registration...");
            log.info("Reply URL: {}", replyUrl);
            log.info("Token URL: {}", tokenUrl);
            
            BrokerRegistrationResponse response = stockMarketClientService.registerBroker(replyUrl, tokenUrl);
            
            if (response != null && response.getAuthorizationToken() != null) {
                this.authorizationToken = response.getAuthorizationToken();
                this.brokerInitialized = true;
                log.info("Broker initialized successfully with token: {}", this.authorizationToken);
            } else {
                log.error("Failed to get authorization token from registration response: {}", response);
            }
        } catch (Exception e) {
            log.error("Error initializing broker: {}", e.getMessage(), e);
            // Continue without throwing exception to allow app to start
        }
    }

    @Scheduled(fixedRateString = "${broker.schedule.interval-seconds:30}000")
    public void fetchAndLogPrices() {
        try {
            if (authorizationToken == null) {
                log.warn("Authorization token not available. Initializing broker...");
                initializeBroker();
                return;
            }

            log.info("Fetching stock prices from market app...");
            PricesResponse pricesResponse = stockMarketClientService.getPrices(authorizationToken);

            if (pricesResponse != null && pricesResponse.getStocks() != null) {
                // Store the last prices data
                this.lastPricesData = pricesResponse;

                // Convert to JSON and log
                String jsonResponse = objectMapper.writerWithDefaultPrettyPrinter()
                        .writeValueAsString(pricesResponse);

                log.info("Stock Prices (JSON format):\n{}", jsonResponse);
                
            } else {
                log.warn("No prices data received from market app");
            }
        } catch (Exception e) {
            log.error("Error fetching and logging prices: {}", e.getMessage(), e);
        }
    }

    public PricesResponse getLastPrices() {
        return this.lastPricesData;
    }

    public void setAuthorizationToken(String token) {
        this.authorizationToken = token;
        this.brokerInitialized = true;
        log.info("Authorization token updated: {}", token);
    }

    public boolean isBrokerInitialized() {
        return brokerInitialized;
    }
}