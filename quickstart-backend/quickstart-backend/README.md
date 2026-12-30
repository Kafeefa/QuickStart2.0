# Quickstart — Tutor Marketplace Backend

A Spring Boot REST API MVP for a tutor-discovery marketplace.

## Included modules

- Authentication: registration, login, BCrypt password hashing, JWT bearer tokens.
- Tutor profiles: create/update own tutor profile and add/remove subjects.
- Discovery: public tutor search with city, name and maximum hourly-rate filters, pagination.
- Subjects: list available subjects.
- Enquiries: students contact tutors; tutors can view enquiries and update status.
- Reviews: students can review a tutor once.
- Validation, centralized API errors, MySQL persistence and Swagger UI.

## Stack

Java 21+, Spring Boot 3.5.7, Spring MVC, Spring Security, Spring Data JPA, Hibernate, MySQL, JJWT, Bean Validation, springdoc-openapi.

## Run locally

1. Install JDK 21 or later, Maven 3.9+, and MySQL 8.
2. Create a database (or let the configured MySQL URL create it):
   ```sql
   CREATE DATABASE quickstart_db;
   ```
3. Set environment variables:
   - `DB_URL=jdbc:mysql://localhost:3306/quickstart_db`
   - `DB_USERNAME=root`
   - `DB_PASSWORD=your-local-password`
   - `JWT_SECRET=a-long-random-secret-at-least-32-characters`
4. Run:
   ```bash
   mvn clean spring-boot:run
   ```
5. Open Swagger UI: `http://localhost:8080/swagger-ui.html`

The default JWT secret is for local development only. Never use it in a deployed environment.

## API overview

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/tutors` | Public |
| GET | `/api/tutors/{id}` | Public |
| PUT | `/api/tutors/me` | Tutor JWT |
| POST | `/api/tutors/me/subjects/{subjectId}` | Authenticated tutor |
| DELETE | `/api/tutors/me/subjects/{subjectId}` | Authenticated tutor |
| GET | `/api/subjects` | Public |
| POST | `/api/inquiries/tutors/{tutorId}` | Student JWT |
| GET | `/api/inquiries/me` | Authenticated |
| PATCH | `/api/inquiries/{id}/status` | Owning tutor JWT |
| POST | `/api/reviews/tutors/{tutorId}` | Student JWT |
| GET | `/api/reviews/tutor/{tutorId}` | Public |

## Example requests

### Register a tutor

`POST /api/auth/register`
```json
{
  "fullName": "Asha Sharma",
  "email": "asha@example.com",
  "password": "StrongPass123",
  "role": "TUTOR"
}
```

### Register a student

`POST /api/auth/register`
```json
{
  "fullName": "Ravi Kumar",
  "email": "ravi@example.com",
  "password": "StrongPass123",
  "role": "STUDENT"
}
```

### Login

`POST /api/auth/login`
```json
{
  "email": "asha@example.com",
  "password": "StrongPass123"
}
```

Copy the returned token. For protected endpoints, set:
`Authorization: Bearer <token>`

### Create/update tutor profile

`PUT /api/tutors/me`
```json
{
  "headline": "Experienced Mathematics Tutor",
  "bio": "I teach secondary and senior-secondary mathematics.",
  "city": "Varanasi",
  "country": "India",
  "experienceYears": 5,
  "hourlyRate": 500.00,
  "teachingMode": "BOTH"
}
```

### Search tutors

`GET /api/tutors?city=Varanasi&maxRate=700&page=0&size=10`

### List subjects

`GET /api/subjects`

Subject rows need to exist before tutors can add them. For a demo, insert seed rows:
```sql
INSERT INTO subjects(name, description) VALUES
('Mathematics', 'School and college mathematics'),
('Physics', 'Physics tutoring'),
('Chemistry', 'Chemistry tutoring'),
('Computer Science', 'Programming and computer science'),
('English', 'English language and literature');
```

### Send an enquiry

`POST /api/inquiries/tutors/1`
```json
{
  "message": "Hello, I am looking for help with calculus. Are you available on weekends?"
}
```

### Tutor responds to an enquiry

`PATCH /api/inquiries/1/status`
```json
{
  "status": "ACCEPTED"
}
```

### Review a tutor

`POST /api/reviews/tutors/1`
```json
{
  "rating": 5,
  "comment": "Clear explanations and well structured lessons."
}
```

## Architecture decisions to explain in an interview

1. **Layered architecture:** controllers handle HTTP, services enforce business rules, repositories handle persistence.
2. **DTOs:** API contracts are separated from JPA entities; this avoids exposing persistence models directly.
3. **Constructor injection:** dependencies are explicit, immutable and straightforward to test.
4. **JPA relationships:** users have tutor profiles; tutor-subject mapping is an explicit join entity; enquiries and reviews reference both parties.
5. **JWT + stateless security:** each request carries a signed bearer token; the server does not keep an HTTP session.
6. **BCrypt:** passwords are one-way hashed, never stored as plain text.
7. **Pagination:** tutor search returns a Page, avoiding unbounded result sets.
8. **Transactions:** service methods define business-operation transaction boundaries.
9. **Validation and exception advice:** invalid input and domain errors become consistent HTTP responses.

## Important MVP limitations / before production

This is a submission-ready *starter MVP*, not a fully audited production marketplace. Before real public launch:
- Add automated integration tests for every endpoint and authorization boundary.
- Add Flyway migrations; do not rely on `ddl-auto=update` in production.
- Add email verification, password reset, rate limiting and account lockout.
- Add tutor ownership and student-only review tests; enforce verified lesson/enquiry eligibility for reviews.
- Restrict public registration roles to an explicit allow-list (this MVP blocks ADMIN).
- Add file storage for profile photos/certificates using object storage, not local disk.
- Add moderation/reporting, privacy controls, audit logs and safe messaging.
- Add database indexes and query tuning; avoid N+1 queries in tutor/review/inquiry views.
- Configure CORS for the exact frontend origin when integrating React.
- Use HTTPS and a secrets manager for production secrets.
- Add a proper subject-management admin workflow and seed migration.

## Suggested interview explanation

"I built Quickstart as a Spring Boot modular monolith for a tutor marketplace. I separated the API, business logic and persistence layers. Users authenticate through JWT, passwords are hashed with BCrypt, and role checks protect tutor and student operations. Tutor discovery uses pageable database queries with optional filters. I used DTOs to keep the API contract independent from JPA entities, Bean Validation for input constraints, and service-level transactions for consistent updates."

Be ready to explain the trade-offs and the limitations listed above; do not claim features that are not implemented.
