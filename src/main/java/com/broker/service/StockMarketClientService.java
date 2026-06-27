package com.broker.service;

import com.broker.model.BrokerRegistrationRequest;
import com.broker.model.BrokerRegistrationResponse;
import com.broker.model.PricesResponse;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class StockMarketClientService {

    @Value("${stock-market.app.url}")
    private String stockMarketUrl;

    @Value("${stock-market.app.broker-register-endpoint}")
    private String registerEndpoint;

    @Value("${stock-market.app.prices-endpoint}")
    private String pricesEndpoint;

    private final RestTemplate restTemplate;
    private final XmlMapper xmlMapper;

    public StockMarketClientService(RestTemplate restTemplate, XmlMapper xmlMapper) {
        this.restTemplate = restTemplate;
        this.xmlMapper = xmlMapper;
    }

    public BrokerRegistrationResponse registerBroker(String replyUrl, String tokenUrl) {
        try {
            String registrationUrl = stockMarketUrl + registerEndpoint;
            
            log.info("Attempting to register broker at URL: {}", registrationUrl);
            
            BrokerRegistrationRequest request = BrokerRegistrationRequest.builder()
                    .replyUrl(replyUrl)
                    .tokenUrl(tokenUrl)
                    .brokerId("BROKER-" + System.currentTimeMillis())
                    .build();

            log.debug("Registration request: {}", request);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Accept", MediaType.APPLICATION_JSON_VALUE);

            HttpEntity<BrokerRegistrationRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<BrokerRegistrationResponse> response = restTemplate.postForEntity(
                    registrationUrl,
                    entity,
                    BrokerRegistrationResponse.class
            );

            log.info("Broker registration successful: {}", response.getBody());
            return response.getBody();

        } catch (RestClientException e) {
            log.error("Error registering broker - HTTP Error: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to register broker: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error registering broker", e);
            throw new RuntimeException("Failed to register broker", e);
        }
    }

    public PricesResponse getPrices(String authToken) {
        try {
            String pricesUrl = stockMarketUrl + pricesEndpoint;
            
            log.info("Fetching prices from URL: {}", pricesUrl);
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + authToken);
            headers.setContentType(MediaType.APPLICATION_XML);
            headers.add("Accept", MediaType.APPLICATION_XML_VALUE);

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.getForEntity(
                    pricesUrl,
                    String.class
            );

            // Parse XML response to object
            String xmlContent = response.getBody();
            log.debug("Raw XML response: {}", xmlContent);

            PricesResponse pricesResponse = xmlMapper.readValue(xmlContent, PricesResponse.class);
            log.info("Fetched {} stock prices", 
                    pricesResponse.getStocks() != null ? pricesResponse.getStocks().size() : 0);

            return pricesResponse;

        } catch (RestClientException e) {
            log.error("Error fetching prices - HTTP Error: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch prices: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error fetching prices", e);
            throw new RuntimeException("Failed to fetch prices", e);
        }
    }
}