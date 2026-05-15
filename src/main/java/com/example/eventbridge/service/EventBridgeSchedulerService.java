package com.example.eventbridge.service;

import com.example.eventbridge.dto.ScheduleDetailsPatch;
import java.net.URI;
import java.util.Arrays;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.services.scheduler.SchedulerClient;
import software.amazon.awssdk.services.scheduler.model.ActionAfterCompletion;
import software.amazon.awssdk.services.scheduler.model.CreateScheduleRequest;
import software.amazon.awssdk.services.scheduler.model.DeleteScheduleRequest;
import software.amazon.awssdk.services.scheduler.model.FlexibleTimeWindow;
import software.amazon.awssdk.services.scheduler.model.GetScheduleRequest;
import software.amazon.awssdk.services.scheduler.model.GetScheduleResponse;
import software.amazon.awssdk.services.scheduler.model.ScheduleState;
import software.amazon.awssdk.services.scheduler.model.Target;
import software.amazon.awssdk.services.scheduler.model.UpdateScheduleRequest;

@Service
public class EventBridgeSchedulerService {

	@Value("${aws.sqs.queue-url}")
	private String queueUrl;

	@Value("${aws.sqs.queue-arn:}")
	private String configuredQueueArn;

	@Value("${aws.scheduler.role-arn}")
	private String roleArn;

	@Value("${aws.region}")
	private String region;

	private final SchedulerClient schedulerClient;

	public EventBridgeSchedulerService(SchedulerClient schedulerClient) {
		this.schedulerClient = schedulerClient;
	}

	public String createSchedule() {
		requireSchedulerRoleArn();

		String scheduleName = "springboot-scheduler-" + System.currentTimeMillis();

		String messageBody =
				"""
				{
				  "orderId":"AUTO-1001",
				  "customerName":"Pulse Customer",
				  "amount":999.0
				}
				""";

		CreateScheduleRequest request =
				CreateScheduleRequest.builder()
						.name(scheduleName)
						.scheduleExpression("rate(1 minute)")
						.flexibleTimeWindow(
								FlexibleTimeWindow.builder()
										.mode("OFF")
										.build())
						.target(
								Target.builder()
										.arn(resolveQueueArn())
										.roleArn(roleArn)
										.input(messageBody)
										.build())
						.build();

		schedulerClient.createSchedule(request);

		return "Scheduler Created Successfully";
	}

	public void updateScheduleDetails(String scheduleName, String scheduleGroupName, ScheduleDetailsPatch patch) {
		String group = normalizeGroup(scheduleGroupName);
		GetScheduleResponse current =
				schedulerClient.getSchedule(
						GetScheduleRequest.builder().name(scheduleName).groupName(group).build());

		if (patch != null
				&& StringUtils.hasText(patch.getNewScheduleName())
				&& !Objects.equals(patch.getNewScheduleName(), scheduleName)) {
			renameSchedule(current, patch);
			return;
		}

		if (patch == null) {
			throw new IllegalArgumentException("Request body is required.");
		}
		boolean hasDefinitionUpdate =
				patch.getDescription() != null
						|| patch.getScheduleExpression() != null
						|| patch.getScheduleExpressionTimezone() != null;
		if (!hasDefinitionUpdate) {
			throw new IllegalArgumentException(
					"Request body must include at least one of: description, scheduleExpression, "
							+ "scheduleExpressionTimezone. To rename, set newScheduleName to a value different from the "
							+ "schedule name in the URL.");
		}

		UpdateScheduleRequest update =
				buildUpdateFromGet(current, b -> {
					if (patch.getDescription() != null) {
						b.description(patch.getDescription());
					}
					if (patch.getScheduleExpression() != null) {
						b.scheduleExpression(patch.getScheduleExpression());
					}
					if (patch.getScheduleExpressionTimezone() != null) {
						b.scheduleExpressionTimezone(patch.getScheduleExpressionTimezone());
					}
				});
		schedulerClient.updateSchedule(update);
	}

	public void updateScheduleStatus(String scheduleName, String scheduleGroupName, boolean enabled) {
		String group = normalizeGroup(scheduleGroupName);
		GetScheduleResponse current =
				schedulerClient.getSchedule(
						GetScheduleRequest.builder().name(scheduleName).groupName(group).build());

		ScheduleState state = enabled ? ScheduleState.ENABLED : ScheduleState.DISABLED;
		UpdateScheduleRequest update =
				buildUpdateFromGet(current, b -> b.state(state));
		schedulerClient.updateSchedule(update);
	}

	public void deleteSchedule(String scheduleName, String scheduleGroupName) {
		String group = normalizeGroup(scheduleGroupName);
		schedulerClient.deleteSchedule(
				DeleteScheduleRequest.builder().name(scheduleName).groupName(group).build());
	}

	private void renameSchedule(GetScheduleResponse current, ScheduleDetailsPatch patch) {
		String newName = patch.getNewScheduleName();
		String group = normalizeGroup(current.groupName());

		CreateScheduleRequest.Builder create =
				CreateScheduleRequest.builder()
						.name(newName)
						.groupName(group)
						.flexibleTimeWindow(current.flexibleTimeWindow())
						.target(current.target())
						.scheduleExpression(
								patch.getScheduleExpression() != null
										? patch.getScheduleExpression()
										: current.scheduleExpression())
						.state(current.state());

		ActionAfterCompletion aac = current.actionAfterCompletion();
		if (aac != null) {
			create.actionAfterCompletion(aac);
		} else {
			create.actionAfterCompletion(ActionAfterCompletion.NONE);
		}

		if (patch.getDescription() != null) {
			create.description(patch.getDescription());
		} else if (current.description() != null) {
			create.description(current.description());
		}

		if (patch.getScheduleExpressionTimezone() != null) {
			create.scheduleExpressionTimezone(patch.getScheduleExpressionTimezone());
		} else if (StringUtils.hasText(current.scheduleExpressionTimezone())) {
			create.scheduleExpressionTimezone(current.scheduleExpressionTimezone());
		}

		if (current.startDate() != null) {
			create.startDate(current.startDate());
		}
		if (current.endDate() != null) {
			create.endDate(current.endDate());
		}
		if (StringUtils.hasText(current.kmsKeyArn())) {
			create.kmsKeyArn(current.kmsKeyArn());
		}

		schedulerClient.createSchedule(create.build());

		schedulerClient.deleteSchedule(
				DeleteScheduleRequest.builder().name(current.name()).groupName(group).build());
	}

	private UpdateScheduleRequest buildUpdateFromGet(
			GetScheduleResponse s, java.util.function.Consumer<UpdateScheduleRequest.Builder> customizer) {
		UpdateScheduleRequest.Builder b =
				UpdateScheduleRequest.builder()
						.name(s.name())
						.groupName(normalizeGroup(s.groupName()))
						.scheduleExpression(s.scheduleExpression())
						.flexibleTimeWindow(s.flexibleTimeWindow())
						.target(s.target())
						.state(s.state());

		if (s.description() != null) {
			b.description(s.description());
		}
		if (StringUtils.hasText(s.scheduleExpressionTimezone())) {
			b.scheduleExpressionTimezone(s.scheduleExpressionTimezone());
		}
		if (s.actionAfterCompletion() != null) {
			b.actionAfterCompletion(s.actionAfterCompletion());
		} else {
			b.actionAfterCompletion(ActionAfterCompletion.NONE);
		}
		if (s.startDate() != null) {
			b.startDate(s.startDate());
		}
		if (s.endDate() != null) {
			b.endDate(s.endDate());
		}
		if (StringUtils.hasText(s.kmsKeyArn())) {
			b.kmsKeyArn(s.kmsKeyArn());
		}

		customizer.accept(b);
		return b.build();
	}

	private String normalizeGroup(String group) {
		return StringUtils.hasText(group) ? group : "default";
	}

	private void requireSchedulerRoleArn() {
		if (!StringUtils.hasText(roleArn) || !roleArn.contains(":iam::")) {
			throw new IllegalStateException(
					"aws.scheduler.role-arn must be set to the IAM role ARN that EventBridge Scheduler assumes "
							+ "(for example arn:aws:iam::123456789012:role/MySchedulerRole), not the SQS queue ARN.");
		}
	}

	private String resolveQueueArn() {
		if (StringUtils.hasText(configuredQueueArn)) {
			return configuredQueueArn.trim();
		}
		return queueUrlToArn(queueUrl.trim(), region);
	}

	/**
	 * Converts {@code https://sqs.&lt;region&gt;.amazonaws.com/&lt;account&gt;/&lt;queue&gt;} to an SQS ARN.
	 */
	public static String queueUrlToArn(String queueUrl, String region) {
		try {
			URI uri = URI.create(queueUrl);
			String path = uri.getPath();
			if (path == null || path.isBlank()) {
				throw new IllegalArgumentException("queue URL has no path");
			}
			String trimmed = path.startsWith("/") ? path.substring(1) : path;
			String[] segments = trimmed.split("/");
			if (segments.length < 2) {
				throw new IllegalArgumentException("queue URL path must be /accountId/queueName");
			}
			String account = segments[0];
			String queueName = String.join("/", Arrays.copyOfRange(segments, 1, segments.length));
			return "arn:aws:sqs:" + region + ":" + account + ":" + queueName;
		} catch (IllegalArgumentException ex) {
			throw ex;
		} catch (Exception ex) {
			throw new IllegalArgumentException("Invalid SQS queue URL: " + queueUrl, ex);
		}
	}
}
