package com.example.eventbridge.controller;

import com.example.eventbridge.dto.ScheduleDetailsPatch;
import com.example.eventbridge.dto.ScheduleStatusPatch;
import com.example.eventbridge.service.EventBridgeSchedulerService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/schedules")
public class SchedulerController {

	private final EventBridgeSchedulerService schedulerService;

	public SchedulerController(EventBridgeSchedulerService schedulerService) {
		this.schedulerService = schedulerService;
	}

	/**
	 * Updates description, rate/cron expression, timezone, or renames the schedule.
	 */
	@PatchMapping("/{scheduleName}/details")
	public ResponseEntity<Map<String, String>> updateDetails(
			@PathVariable String scheduleName,
			@RequestParam(name = "group", required = false, defaultValue = "default") String scheduleGroupName,
			@RequestBody(required = true) ScheduleDetailsPatch body) {
		schedulerService.updateScheduleDetails(scheduleName, scheduleGroupName, body);
		return ResponseEntity.ok(Map.of("status", "updated"));
	}

	/**
	 * Enables or disables the schedule without changing its definition.
	 */
	@PatchMapping("/{scheduleName}/status")
	public ResponseEntity<Map<String, String>> updateStatus(
			@PathVariable String scheduleName,
			@RequestParam(name = "group", required = false, defaultValue = "default") String scheduleGroupName,
			@Valid @RequestBody ScheduleStatusPatch body) {
		schedulerService.updateScheduleStatus(scheduleName, scheduleGroupName, body.getEnabled());
		return ResponseEntity.ok(Map.of("status", "updated"));
	}

	/**
	 * Deletes the schedule from EventBridge Scheduler (default group unless {@code group} is set).
	 */
	@DeleteMapping("/{scheduleName}")
	public ResponseEntity<Map<String, String>> deleteSchedule(
			@PathVariable String scheduleName,
			@RequestParam(name = "group", required = false, defaultValue = "default") String scheduleGroupName) {
		schedulerService.deleteSchedule(scheduleName, scheduleGroupName);
		return ResponseEntity.ok(Map.of("status", "deleted"));
	}
}
