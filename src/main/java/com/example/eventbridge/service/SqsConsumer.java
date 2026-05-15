package com.example.eventbridge.service;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

@Service
@ConditionalOnProperty(name = "app.sqs.consumer.enabled", havingValue = "true", matchIfMissing = true)
public class SqsConsumer {

	private static final Logger log = LoggerFactory.getLogger(SqsConsumer.class);

	@Value("${aws.sqs.queue-url}")
	private String queueUrl;

	/** When false (default), received messages are logged at DEBUG only — schedules keep producing traffic on rate/cron. */
	@Value("${app.sqs.consumer.log-each-message:false}")
	private boolean logEachMessage;

	private final SqsClient sqsClient;

	public SqsConsumer(SqsClient sqsClient) {
		this.sqsClient = sqsClient;
	}

	@Scheduled(fixedDelayString = "${app.sqs.consumer.fixed-delay-ms:5000}")
	public void consumeMessages() {
		try {
			ReceiveMessageRequest request =
					ReceiveMessageRequest.builder()
							.queueUrl(queueUrl)
							.maxNumberOfMessages(5)
							.waitTimeSeconds(10)
							.build();

			List<Message> messages = sqsClient.receiveMessage(request).messages();
			if (messages.isEmpty()) {
				return;
			}

			for (Message message : messages) {
				if (logEachMessage) {
					log.info("SQS message received messageId={} body={}", message.messageId(), message.body());
				} else {
					log.debug("SQS message received messageId={} body={}", message.messageId(), message.body());
				}
				sqsClient.deleteMessage(
						DeleteMessageRequest.builder()
								.queueUrl(queueUrl)
								.receiptHandle(message.receiptHandle())
								.build());
				log.debug("SQS message deleted messageId={}", message.messageId());
			}
		} catch (Exception e) {
			log.warn("SQS receive/delete failed: {}", e.getMessage());
			log.debug("SQS consumer error detail", e);
		}
	}
}
