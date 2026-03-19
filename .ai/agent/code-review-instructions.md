# Code Review Instructions

Repository-specific review guidance for quarkus-aws-lambda-cookies bug reproduction.

## Repository Context

- **Tech stack**: Java 21, Quarkus, Gradle, AWS Lambda HTTP, RESTEasy, Jackson
- **Purpose**: Bug reproduction project for Quarkus AWS Lambda cookie handling issue
- **Testing**: JUnit 5 via Quarkus test framework

## Review Priorities

1. **Correctness**: Cookie handling, HTTP header management, response construction
2. **Security**: No hardcoded secrets, proper input validation
3. **Java patterns**: Proper null handling, resource management, type safety
