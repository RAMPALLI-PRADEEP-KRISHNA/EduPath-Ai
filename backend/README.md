# EduPath AI Backend

Spring Boot 3 backend for the EduPath AI education recommendation platform.

## Tech Stack

- Java 17
- Spring Boot 3.2
- Spring Data JPA / Hibernate
- Spring Security (JWT-ready)
- MySQL
- Flyway (schema migrations)
- Lombok
- Jakarta Validation

## Project Structure

```
com.edupath.ai
├── config/          # Security, CORS, JWT properties, exception handling
├── controller/      # REST API layer (skeleton)
├── dto/             # Request/response objects and mappers
├── entity/          # JPA entities
├── repository/      # Spring Data repositories
├── security/        # Security utilities
└── service/         # Service contracts (no implementations yet)
```

## Prerequisites

- JDK 17+
- Maven 3.9+
- MySQL 8+

## Configuration

Set environment variables or update `application-dev.yml`:

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_USERNAME` | `root` | MySQL username |
| `DB_PASSWORD` | `root` | MySQL password |
| `JWT_SECRET` | dev placeholder | JWT signing secret |

## Run

```bash
cd backend
mvn spring-boot:run
```

The API base path is `/api/v1`.

## Entities

| Entity | Table | Description |
|--------|-------|-------------|
| Student | `students` | Registered student account and profile |
| Question | `questions` | RIASEC quiz questions with category (INTEREST, APTITUDE, PERSONALITY) |
| QuizSession | `quiz_sessions` | A student's quiz attempt |
| Answer | `answers` | Selected option per question |
| Recommendation | `recommendations` | Rule-based stream/career recommendations |

## Next Steps

1. Implement service layer business logic
2. Wire JWT authentication filter
3. Add REST endpoints in controllers
4. Seed RIASEC questions via Flyway migrations (`V2__seed_questions.sql`)

Schema is managed by Flyway (`src/main/resources/db/migration/`). Hibernate `ddl-auto` is set to `validate` in all profiles.
