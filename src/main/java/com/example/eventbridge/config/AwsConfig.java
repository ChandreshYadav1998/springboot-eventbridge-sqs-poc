package com.example.eventbridge.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.scheduler.SchedulerClient;
import software.amazon.awssdk.services.sqs.SqsClient;

@Configuration
public class AwsConfig {

	@Value("${aws.accessKey:}")
	private String accessKey;

	@Value("${aws.secretKey:}")
	private String secretKey;

	@Value("${aws.sessionToken:}")
	private String sessionToken;

	@Value("${aws.region}")
	private String region;

	@Bean
	public SqsClient sqsClient() {
		return SqsClient.builder()
				.region(Region.of(region))
				.credentialsProvider(credentialsProvider())
				.build();
	}

	@Bean
	public SchedulerClient schedulerClient() {
		return SchedulerClient.builder()
				.region(Region.of(region))
				.credentialsProvider(credentialsProvider())
				.build();
	}

	private AwsCredentialsProvider credentialsProvider() {
		if (!StringUtils.hasText(accessKey) || !StringUtils.hasText(secretKey)) {
			return DefaultCredentialsProvider.create();
		}
		if (StringUtils.hasText(sessionToken)) {
			AwsSessionCredentials credentials =
					AwsSessionCredentials.create(accessKey, secretKey, sessionToken);
			return StaticCredentialsProvider.create(credentials);
		}
		AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);
		return StaticCredentialsProvider.create(credentials);
	}
}
