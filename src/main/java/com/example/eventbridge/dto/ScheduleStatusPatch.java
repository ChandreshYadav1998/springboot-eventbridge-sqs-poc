package com.example.eventbridge.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ScheduleStatusPatch {

	@NotNull
	private Boolean enabled;
}
