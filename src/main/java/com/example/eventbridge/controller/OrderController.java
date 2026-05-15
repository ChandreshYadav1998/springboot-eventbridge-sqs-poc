package com.example.eventbridge.controller;

import com.example.eventbridge.service.EventBridgeSchedulerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final EventBridgeSchedulerService schedulerService;

    public OrderController(EventBridgeSchedulerService schedulerService) {
        this.schedulerService = schedulerService;
    }

    @GetMapping("/create-schedule")
    public String createSchedule() {
        return schedulerService.createSchedule();
    }
}
