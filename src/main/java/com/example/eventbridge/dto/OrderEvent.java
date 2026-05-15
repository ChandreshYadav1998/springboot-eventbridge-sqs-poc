package com.example.eventbridge.dto;

import lombok.Data;

@Data
public class OrderEvent {

    private String orderId;
    private String customerName;
    private Double amount;
}
