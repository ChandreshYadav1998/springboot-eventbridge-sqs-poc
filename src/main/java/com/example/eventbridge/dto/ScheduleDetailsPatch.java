package com.example.eventbridge.dto;

import lombok.Data;

/**
 * Partial update for an EventBridge Scheduler schedule. Null fields are left unchanged.
 * {@code newScheduleName} renames by creating a new schedule with the same target and timing, then deleting the old one.
 */
@Data
public class ScheduleDetailsPatch {

	private String description;
	private String scheduleExpression;
	private String scheduleExpressionTimezone;
	private String newScheduleName;
}
