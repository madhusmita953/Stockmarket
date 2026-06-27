package com.broker.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BrokerRegistrationRequest {
    private String replyUrl;
    private String tokenUrl;
    private String brokerId;
}