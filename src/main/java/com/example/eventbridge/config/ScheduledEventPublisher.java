//package com.example.eventbridge.config;
//
//import com.example.eventbridge.dto.OrderEvent;
//import com.example.eventbridge.service.SqsProducerService;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//@Component
//public class ScheduledEventPublisher {
//
//    private final SqsProducerService producerService;
//
//    public ScheduledEventPublisher(
//            SqsProducerService producerService) {
//
//        this.producerService = producerService;
//    }
//
//    @Scheduled(fixedRate = 60000)
//    public void publishScheduledEvent() {
//
//        OrderEvent event = new OrderEvent();
//
//        event.setOrderId("AUTO-" + System.currentTimeMillis());
//        event.setCustomerName("Trigent Customer");
//        event.setAmount(999.0);
//
//        producerService.sendMessage(event);
//
//        System.out.println("Scheduled Event Published... !");
//    }
//}
