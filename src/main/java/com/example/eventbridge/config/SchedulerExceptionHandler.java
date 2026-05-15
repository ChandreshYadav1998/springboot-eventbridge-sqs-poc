package com.example.eventbridge.config;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.services.scheduler.model.ConflictException;
import software.amazon.awssdk.services.scheduler.model.ResourceNotFoundException;
import software.amazon.awssdk.services.scheduler.model.ValidationException;

@RestControllerAdvice
public class SchedulerExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<Map<String, String>> notFound(ResourceNotFoundException ex) {
		String msg = ex.awsErrorDetails() != null && ex.awsErrorDetails().errorMessage() != null
				? ex.awsErrorDetails().errorMessage()
				: ex.getMessage();
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", msg));
	}

	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<Map<String, String>> conflict(ConflictException ex) {
		String msg = ex.awsErrorDetails() != null && ex.awsErrorDetails().errorMessage() != null
				? ex.awsErrorDetails().errorMessage()
				: ex.getMessage();
		return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", msg));
	}

	@ExceptionHandler(ValidationException.class)
	public ResponseEntity<Map<String, String>> validation(ValidationException ex) {
		String msg = ex.awsErrorDetails() != null && ex.awsErrorDetails().errorMessage() != null
				? ex.awsErrorDetails().errorMessage()
				: ex.getMessage();
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", msg));
	}

	@ExceptionHandler(AwsServiceException.class)
	public ResponseEntity<Map<String, String>> awsService(AwsServiceException ex) {
		String msg = ex.awsErrorDetails() != null && ex.awsErrorDetails().errorMessage() != null
				? ex.awsErrorDetails().errorMessage()
				: ex.getMessage();
		HttpStatus status =
				ex.statusCode() >= 400 && ex.statusCode() < 600
						? HttpStatus.valueOf(ex.statusCode())
						: HttpStatus.BAD_GATEWAY;
		return ResponseEntity.status(status).body(Map.of("error", msg));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
	}

	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<Map<String, String>> misconfigured(IllegalStateException ex) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", ex.getMessage()));
	}
}
