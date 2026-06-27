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
        log.info("Application started. Initializing broker...");
        brokerService.initializeBroker();
        log.info("First price fetch will happen in 30 seconds");
    }
}