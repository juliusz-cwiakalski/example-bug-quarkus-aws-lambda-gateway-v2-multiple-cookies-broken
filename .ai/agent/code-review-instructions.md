# Code Review Instructions

## Project Stack

- **Framework**: Quarkus 3.x
- **Language**: Java 21
- **Build**: Maven
- **Database**: PostgreSQL via Hibernate ORM with Panache
- **Testing**: JUnit 5 + REST Assured

## Review Rules

### Java
- No raw types — always use proper generics (e.g., `List<String>` not `List`)
- Prefer `final` for variables that should not be reassigned
- Use try-with-resources for all `AutoCloseable` resources (Connection, Statement, InputStream, etc.)
- No empty catch blocks — log or re-throw exceptions
- Prefer `Optional` over null returns for query methods
- Use records for DTOs where applicable

### Security
- **CRITICAL**: No hardcoded secrets, passwords, API keys, or connection strings in source code
- Use `@ConfigProperty` or environment variables for all configuration
- No string concatenation for SQL — use parameterized queries or Panache query methods
- No sensitive data in log output (passwords, tokens, PII)
- Validate and sanitize all external input

### Error Handling
- All checked exceptions must be handled or declared
- Resource cleanup must use try-with-resources
- Database operations must handle `SQLException` properly
- REST endpoints must return appropriate HTTP status codes on error

### Quarkus-Specific
- Use CDI injection (`@Inject`) instead of manual instantiation
- Prefer Panache active record or repository pattern over raw JDBC
- Use `@Transactional` for write operations
- Health checks should be implemented for critical dependencies

### General
- No `System.out.println` — use proper logging (`@Log` or `Logger`)
- No commented-out code in PRs
- Methods should have clear, descriptive names
- Keep methods short — single responsibility principle
