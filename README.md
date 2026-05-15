# Spring Boot EventBridge SQS POC

A proof-of-concept Spring Boot application demonstrating integration with AWS EventBridge and SQS (Simple Queue Service).

## Overview

This project showcases how to build a Spring Boot application that:
- Publishes events to AWS EventBridge
- Consumes messages from AWS SQS queues
- Demonstrates event-driven architecture patterns

## Prerequisites

- Java 11 or higher
- Spring Boot 2.x or higher
- AWS Account with EventBridge and SQS access
- Maven or Gradle
- AWS CLI configured with appropriate credentials

## Configuration

### AWS Credentials

Ensure your AWS credentials are configured. You can set them via:
- Environment variables (`AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`)
- AWS credentials file (`~/.aws/credentials`)
- IAM role (if running on EC2 or ECS)

### Application Properties

Configure the following in `application.properties` or `application.yml`:

```properties
# AWS Configuration
aws.region=us-east-1
aws.eventbridge.event-bus=default

# SQS Configuration
aws.sqs.queue-url=https://sqs.us-east-1.amazonaws.com/ACCOUNT_ID/QUEUE_NAME
```

## Building and Running

### Build
```bash
mvn clean package
```

### Run
```bash
java -jar target/springboot-eventbridge-sqs-poc.jar
```

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/example/
│   │       ├── config/          # AWS configuration classes
│   │       ├── service/         # Business logic and event services
│   │       ├── listener/        # SQS message listeners
│   │       ├── model/           # Event and message models
│   │       └── controller/      # REST controllers
│   └── resources/
│       └── application.yml      # Application configuration
└── test/                        # Unit and integration tests
```

## Key Components

- **EventBridge Service**: Publishes events to AWS EventBridge
- **SQS Listener**: Listens for and processes messages from SQS queues
- **Event Models**: Data structures for events and messages
- **Configuration**: Spring Boot configuration for AWS services

## API Endpoints

The application exposes REST endpoints for publishing events and monitoring the system.

Refer to the code or API documentation for detailed endpoint information.

## Testing

Run the test suite with:

```bash
mvn test
```

## Deployment

### Docker

Build a Docker image:
```bash
docker build -t springboot-eventbridge-sqs-poc .
docker run -e AWS_REGION=us-east-1 -e AWS_ACCESS_KEY_ID=*** -e AWS_SECRET_ACCESS_KEY=*** springboot-eventbridge-sqs-poc
```

### AWS Deployment

This application can be deployed to:
- AWS EC2
- AWS ECS (Elastic Container Service)
- AWS Lambda (with modifications)
- AWS App Runner

## Troubleshooting

### Common Issues

1. **AWS Credentials Error**: Ensure your AWS credentials are properly configured.
2. **Queue Not Found**: Verify the SQS queue URL and that the queue exists.
3. **EventBridge Permission Error**: Ensure your IAM user/role has appropriate permissions for EventBridge and SQS.

## Contributing

Feel free to fork this repository and submit pull requests with improvements or bug fixes.

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For issues or questions, please open an issue on GitHub.

---

**Last Updated**: 2026-05-15
