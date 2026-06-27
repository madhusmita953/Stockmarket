package com.broker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class StockMarketBrokerApplication {

    public static void main(String[] args) {
        SpringApplication.run(StockMarketBrokerApplication.class, args);
    }
}