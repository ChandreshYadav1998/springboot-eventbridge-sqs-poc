package com.example.eventbridge;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.eventbridge.service.EventBridgeSchedulerService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(
		properties = {
			"app.sqs.consumer.enabled=false",
			"aws.scheduler.role-arn=arn:aws:iam::000000000000:role/test-scheduler-role",
			"aws.sqs.queue-url=https://sqs.us-west-2.amazonaws.com/000000000000/test-queue"
		})
class EventbridgeSqsPocApplicationTests {

	@Test
	void contextLoads() {}

	@Test
	void queueUrlToArn_parsesStandardHttpsUrl() {
		String arn =
				EventBridgeSchedulerService.queueUrlToArn(
						"https://sqs.us-west-2.amazonaws.com/381492105557/aura-my-event-queue", "us-west-2");
		assertThat(arn).isEqualTo("arn:aws:sqs:us-west-2:381492105557:aura-my-event-queue");
	}
}
