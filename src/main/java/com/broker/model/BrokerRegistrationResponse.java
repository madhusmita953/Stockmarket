package com.broker.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BrokerRegistrationResponse {
    private String brokerId;
    private String status;
    private String message;
    private String authorizationToken;
}