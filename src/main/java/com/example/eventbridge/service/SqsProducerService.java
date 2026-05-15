//package com.example.eventbridge.service;
//
//import com.example.eventbridge.dto.OrderEvent;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import software.amazon.awssdk.services.sqs.SqsClient;
//import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
//
//@Service
//public class SqsProducerService {
//
//    @Value("${aws.sqs.queue-url}")
//    private String queueUrl;
//
//    private final SqsClient sqsClient;
//
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    public SqsProducerService(SqsClient sqsClient) {
//        this.sqsClient = sqsClient;
//    }
//
//    public void sendMessage(OrderEvent event) {
//
//        try {
//
//            String messageBody = objectMapper.writeValueAsString(event);
//
//            SendMessageRequest request =
//                    SendMessageRequest.builder()
//                            .queueUrl(queueUrl)
//                            .messageBody(messageBody)
//                            .build();
//
//            sqsClient.sendMessage(request);
//
////            System.out.println("Message Sent Successfully");
//            System.out.println(messageBody);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//}
