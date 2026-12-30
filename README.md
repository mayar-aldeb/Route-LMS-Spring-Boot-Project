# Route LMS

Backend for Route Academy's learning platform: admins publish courses and open cohorts, students enroll and complete lessons, instructors grade assignments, and the system issues certificates anyone can verify.

**Stack:** Java 25, Spring Boot 4.1.2, Spring MVC, Spring Data JPA, Spring Security with JWT, Oracle Database 23ai Free, Redis, Maven.

## Contents

1. [Project layout](#1-project-layout)
2. [Setup](#2-setup)
3. [Configuration](#3-configuration)
4. [Security](#4-security)
5. [API endpoints](#5-api-endpoints)
6. [Design patterns](#6-design-patterns)
7. [Caching](#7-caching)
8. [Architecture](#8-architecture)
9. [ERD](#9-erd)
10. [Short answers](#10-short-answers)
11. [Tests](#11-tests)
12. [Not built yet](#12-not-built-yet)

## 1. Project layout

```
src/main/java/org/test1/route_lms
├── controller/     auth, users, admin, courses, cohorts, enrollments, assignments, submissions, certificates
├── service/        interfaces
├── serviceImpl/    the implementations
├── repository/     Spring Data JPA repositories
├── model/          JPA entities, plus cohortState/ (state pattern) and CohortReport (read-only view)
├── strategy/       late-policy strategies and their factory
├── observer/       application events and their listeners
├── dto/            request and response objects
├── mapper/         MapStruct mappers
├── secuirty/       JWT filter, JwtService, AuthService, SecurityConfig
├── aop/            ExecutionLog aspect
├── Exception/      domain exceptions and the global handler
└── config/         SeedData, CohortProperties
src/main/resources
├── application.properties
├── application-dev.properties
├── application-prod.properties
├── application-example.properties
└── schema.sql
```

## 2. Setup

### Prerequisites

| What            | Version used                                       |
|-----------------|----------------------------------------------------|
| JDK             | 25                                                 |
| Maven           | the bundled `mvnw` wrapper is enough               |
| Oracle Database | 23ai Free, on `localhost:1521`, service `FREEPDB1` |
| Redis           | any recent version on `localhost:6379`             |

### Database

The schema is handwritten and is not created by Hibernate: `spring.jpa.hibernate.ddl-auto=validate` and `spring.sql.init.mode=never`. Create the database user and run the script once:

```sql
CREATE USER ROUTE_LMS IDENTIFIED BY <password>;
GRANT CONNECT, RESOURCE TO ROUTE_LMS;
```

```bash
sql ROUTE_LMS/<password>@localhost:1521/FREEPDB1 @src/main/resources/schema.sql
```

`schema.sql` creates eleven tables (`users`, `course`, `tag`, `course_tags`, `lesson`, `cohort`, `enrollment`, `lesson_progress`, `assignment`, `submission`, `certificate`) with their constraints, plus the view `cohort_report_view`.

### Redis

```bash
docker run -d --name redis -p 127.0.0.1:6379:6379 redis:latest
```

### Configuration values

The two secrets are not in the repository. Copy `application-example.properties` into a local `.env` (already listed in `.gitignore`) and fill in:

```
DB_URL=jdbc:oracle:thin:@//localhost:1521/FREEPDB1
DB_USERNAME=ROUTE_LMS
DB_PASSWORD=<your database password>
JWT_SECRET=<a base64 key, 32 bytes>
JWT_EXPIRATION_MS=3600000
```

In IntelliJ the `.env` file is attached to the run configuration through the EnvFile field; outside the IDE export the same names as environment variables.

### Run

```bash
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080/api/v1`, Swagger UI on `http://localhost:8080/swagger-ui.html`.

With the `dev` profile the `SeedData` component loads demo data at startup: an admin, instructors, students, courses with lessons and tags, and an open cohort. Seeding is skipped when the tables already hold data.

## 3. Configuration

| Property                                  | Meaning                                           |
|-------------------------------------------|---------------------------------------------------|
| `spring.datasource.url`                   | Oracle JDBC URL, from `DB_URL`                    |
| `spring.datasource.username` / `password` | Database user, from `DB_USERNAME` / `DB_PASSWORD` |
| `spring.jpa.hibernate.ddl-auto`           | `validate`                                        |
| `spring.cache.type`                       | `redis`                                           |
| `spring.data.redis.host` / `port`         | `localhost` / `6379`                              |
| `spring.cache.redis.time-to-live`         | Course-details cache lifetime, `10m`              |
| `jwt.secret-key`                          | HMAC key used to sign tokens, from `JWT_SECRET`   |
| `jwt.expiration-ms`                       | Access-token lifetime, 60 minutes                 |
| `jwt.issuer`                              | Token issuer claim                                |
| `jwt.failed-attempts`                     | Failed logins before lockout, 5                   |
| `jwt.time-before-relogin`                 | Lockout window in minutes, 15                     |
| `cohort.pass-grade`                       | Minimum final grade to pass, 60                   |

`server.port` is `8080` in `dev` and `7070` in `prod`.

## 4. Security

- Stateless JWT: `POST /api/v1/auth/login` returns a signed token; `JwtAuthenticationFilter` reads `Authorization: Bearer <token>` on every request and builds the security context from the `roles` claim.
- Passwords are stored as Bcrypt hashes.
- Roles: `ADMIN`, `INSTRUCTOR`, `STUDENT`, enforced with `@PreAuthorize` on the controller methods.
- Ownership is checked in the service layer as well: an instructor may only touch their own courses, cohorts and submissions.
- Login lockout: after 5 failures for the same email inside 15 minutes, further attempts return 429 until the window passes.
- CSRF is disabled because the API is stateless and authenticates with a header, not a cookie. See [short answer 1](#1-why-is-it-safe-to-disable-csrf-in-this-api).

## 5. API endpoints

Base path `/api/v1`.

### Authentication and users (task 3)

| Method | Path             | Role              | Description                                                                                      |
|--------|------------------|-------------------|--------------------------------------------------------------------------------------------------|
| POST   | `/auth/register` | public            | Register a student. 409 if the email is already used.                                            |
| POST   | `/auth/login`    | public            | Email and password, returns `{token, tokenType, expiresIn}`. 429 after 5 failures in 15 minutes. |
| GET    | `/users/me`      | any authenticated | The logged-in user's details.                                                                    |
| POST   | `/admin/users`   | ADMIN             | Create an instructor account.                                                                    |

### Course catalog (task 4)

| Method | Path                    | Role              | Description                                                                                                                         |
|--------|-------------------------|-------------------|-------------------------------------------------------------------------------------------------------------------------------------|
| GET    | `/courses`              | public            | Published courses only. Filters `title`, `level`, `tag`; paging `page`, `size` (default 10, max 50); `sort=title` or `sort=newest`. |
| GET    | `/courses/{id}`         | public            | Course details with instructor name, tags and lessons ordered by `orderIndex`. Cached, see [Caching](#7-caching).                   |
| POST   | `/courses`              | ADMIN, INSTRUCTOR | Create a course. An instructor becomes its owner; an admin passes `instructorId`.                                                   |
| PUT    | `/courses/{id}`         | ADMIN, INSTRUCTOR | Update title, description, level and tags. Archived courses return 409.                                                             |
| PATCH  | `/courses/{id}/publish` | ADMIN, INSTRUCTOR | DRAFT to PUBLISHED. 409 if it has no lessons.                                                                                       |
| PATCH  | `/courses/{id}/archive` | ADMIN, INSTRUCTOR | PUBLISHED to ARCHIVED.                                                                                                              |
| POST   | `/courses/{id}/lessons` | ADMIN, INSTRUCTOR | Add a lesson. 409 if `orderIndex` is already used in that course.                                                                   |

### Cohorts and enrollment (task 5)

| Method | Path                              | Role                     | Description                                                                                                                                                                                                                                                                                            |
|--------|-----------------------------------|--------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| POST   | `/admin/cohorts`                  | ADMIN                    | Open a cohort on a published course. Capacity 1 to 200, end date after start date.                                                                                                                                                                                                                     |
| PATCH  | `/admin/cohorts/{id}/status`      | ADMIN                    | `OPEN` to `IN_PROGRESS`, or `OPEN`/`IN_PROGRESS` to `CANCELLED`. Any other transition returns 409.                                                                                                                                                                                                     |
| POST   | `/cohorts/{id}/enrollments`       | STUDENT                  | Enroll. The four rules are checked in order and stop at the first failure: cohort `OPEN` (409 `COHORT_NOT_OPEN`), not already enrolled (409 `ALREADY_ENROLLED`), prerequisite passed (422 `PREREQUISITE_NOT_MET`), free seat (409 `COHORT_FULL`). Publishes an `EnrollmentConfirmed` event on success. |
| DELETE | `/enrollments/{id}`               | STUDENT                  | Withdraw before the cohort is `COMPLETED`. The status becomes `WITHDRAWN` and the seat is freed.                                                                                                                                                                                                       |
| GET    | `/enrollments/me`                 | STUDENT                  | The student's enrollments with course title, cohort name, status and progress percentage.                                                                                                                                                                                                              |
| GET    | `/admin/cohorts/{id}/enrollments` | ADMIN, owning INSTRUCTOR | Paginated roster of enrolled students.                                                                                                                                                                                                                                                                 |

Progress percentage is completed lessons divided by the course's total lessons, times 100, rounded to a whole number.

### Lesson progress (task 6)

| Method | Path                                            | Role    | Description                                                                                                                                                                                                           |
|--------|-------------------------------------------------|---------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| POST   | `/enrollments/{id}/lessons/{lessonId}/complete` | STUDENT | Mark a lesson complete. Only for an `ACTIVE` enrollment in an `IN_PROGRESS` cohort, and only for a lesson of that cohort's course. Idempotent: completing the same lesson twice returns 200 and creates no duplicate. |

### Assignments, submissions and grading (task 7)

| Method | Path                            | Role                              | Description                                                                                                                                       |
|--------|---------------------------------|-----------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------|
| POST   | `/cohorts/{id}/assignments`     | owning INSTRUCTOR                 | Create an assignment with `maxScore`, `dueAt` and a late policy. `FIXED_PENALTY` requires `penaltyPercent`.                                       |
| POST   | `/assignments/{id}/submissions` | STUDENT with an ACTIVE enrollment | Submit once per assignment, otherwise 409. `REJECT_LATE` returns 422 `DEADLINE_PASSED`; `FIXED_PENALTY` accepts the submission and marks it late. |
| PUT    | `/submissions/{id}/grade`       | owning INSTRUCTOR                 | Score between 0 and `maxScore`, plus feedback. A late submission under `FIXED_PENALTY` has its score reduced by `penaltyPercent`.                 |
| GET    | `/submissions/{id}`             | author, owning INSTRUCTOR, ADMIN  | Anyone else gets 404, not 403, so they cannot learn that the submission exists.                                                                   |

### Closing a cohort and certificates (task 8)

| Method | Path                          | Role                                | Description                                                                                                                                                                                                                       |
|--------|-------------------------------|-------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| POST   | `/admin/cohorts/{id}/close`   | ADMIN                               | The cohort must be `IN_PROGRESS`. Each `ACTIVE` enrollment gets a final grade: 60 or more becomes `PASSED` and gets a certificate, below 60 becomes `FAILED`. The cohort becomes `COMPLETED`. Everything runs in one transaction. |
| GET    | `/certificates/verify/{code}` | public                              | Student name, course title, final grade and issue date. An unknown code returns 404.                                                                                                                                              |
| GET    | `/cohorts/{id}/leaderboard`   | enrolled STUDENT, owning INSTRUCTOR | The top 10 by final grade, sorted in Java: grade descending, then name ascending.                                                                                                                                                 |

Final grade = the student's summed final scores divided by the summed max scores of all the cohort's assignments, times 100, with `BigDecimal` at two decimal places and `HALF_UP`. A missing submission counts as zero.

### Reports (task 9)

| Method | Path                                      | Role  | Description                                                                                                      |
|--------|-------------------------------------------|-------|------------------------------------------------------------------------------------------------------------------|
| GET    | `/admin/reports/cohorts?minEnrollments=5` | ADMIN | Cohorts with at least that many enrollments, sorted by average grade, highest first. Reads `cohort_report_view`. |

### Example

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"fullName":"Sara Ali","email":"sara@example.com","password":"secret123","phone":"01000000000"}'

TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"sara@example.com","password":"secret123"}' | jq -r .token)

curl http://localhost:8080/api/v1/users/me -H "Authorization: Bearer $TOKEN"
```

## 6. Design patterns

| Pattern  | Where                                                          | Why                                                                                                                                                                                                     |
|----------|----------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| State    | `model/cohortStatus`                                           | Each cohort status is a class that knows which transitions it allows, so `OPEN` to `IN_PROGRESS` and the two paths to `CANCELLED` are the only moves; the state is rebuilt after load with `@PostLoad`. |
| Strategy | `strategy/RejectLateStrategy`, `strategy/FixedPenaltyStrategy` | Each late policy is its own class behind `LatePolicyStrategy`.                                                                                                                                          |
| Factory  | `strategy/LatePolicyFactory`                                   | Picks the strategy for the assignment's enum value, so the submission service contains no `if` or `switch` on the policy.                                                                               |
| Builder  | `Certificate.builder()`                                        | Certificates are assembled field by field with a random verification code.                                                                                                                              |
| Observer | `observer/enrollment`, `observer/certificate`                  | The enrollment and certificate services publish application events; separate listeners log them and the services never call a listener directly.                                                        |

## 7. Caching

Course details are cached in Redis in a cache named `courses`, keyed by the course id, with a 10-minute lifetime (`@Cacheable` on `CourseServiceImpl.getCourseDetails`). The entry is removed with `@CacheEvict` on all four write paths: updating a course, publishing it, archiving it, and adding a lesson.

The log below is two consecutive requests for the same course. The first misses the cache, runs the query and creates the entry; the second is served from Redis and executes no SQL at all.

```log
2026-12-22T15:15:04.615+02:00 TRACE 3796 --- [Route LMS] [nio-8080-exec-8] o.s.cache.interceptor.CacheInterceptor : Computed cache key '1' for operation Builder[public org.test1.route_lms.dto.Course.CourseDetailsResponse org.test1.route_lms.ServiceImpl.CourseServiceImpl.getCourseDetails(java.lang.Long)] caches=[courses] | key='#courseId' | keyGenerator='' | cacheManager='' | cacheResolver='' | condition='' | unless='' | sync='false'
2026-12-22T15:15:04.615+02:00 TRACE 3796 --- [Route LMS] [nio-8080-exec-8] o.s.cache.interceptor.CacheInterceptor : No cache entry for key '1' in cache(s) [courses]
2026-12-22T15:15:04.650+02:00 DEBUG 3796 --- [Route LMS] [nio-8080-exec-8] org.hibernate.SQL :
    select
        c1_0.id, c1_0.course_level, c1_0.created_at, c1_0.description, c1_0.instructor_id,
        i1_0.id, i1_0.email, i1_0.full_name, i1_0.phone, i1_0.role,
        l1_0.course_id, l1_0.id, l1_0.content, l1_0.duration_minutes, l1_0.order_index, l1_0.title,
        p1_0.id, p1_0.course_level, p1_0.status, p1_0.title,
        t1_0.course_id, t1_1.id, t1_1.name,
        c1_0.status, c1_0.title, c1_0.updated_at
    from
        course c1_0
    join users i1_0 on i1_0.id=c1_0.instructor_id
    left join course p1_0 on p1_0.id=c1_0.prerequisite_id
    left join course_tags t1_0 on c1_0.id=t1_0.course_id
    left join tag t1_1 on t1_1.id=t1_0.tag_id
    left join lesson l1_0 on c1_0.id=l1_0.course_id
    where c1_0.id=?
    order by l1_0.order_index
2026-12-22T15:15:04.650+02:00 TRACE 3796 --- [Route LMS] [nio-8080-exec-8] org.hibernate.orm.jdbc.bind : binding parameter (1:BIGINT) <- [1]
2026-12-22T15:15:04.700+02:00 TRACE 3796 --- [Route LMS] [nio-8080-exec-8] o.s.cache.interceptor.CacheInterceptor : Creating cache entry for key '1' in cache(s) [courses]
2026-12-22T15:15:06.328+02:00 TRACE 3796 --- [Route LMS] [nio-8080-exec-2] o.s.cache.interceptor.CacheInterceptor : Computed cache key '1' for operation Builder[public org.test1.route_lms.dto.Course.CourseDetailsResponse org.test1.route_lms.ServiceImpl.CourseServiceImpl.getCourseDetails(java.lang.Long)] caches=[courses] | key='#courseId' | keyGenerator='' | cacheManager='' | cacheResolver='' | condition='' | unless='' | sync='false'
2026-12-22T15:15:06.329+02:00 TRACE 3796 --- [Route LMS] [nio-8080-exec-2] o.s.cache.interceptor.CacheInterceptor : Cache entry for key '1' found in cache(s) [courses]
```

## 8. Architecture

Today the system is one service, `lms-service`, with Oracle and Redis behind it. `notification-service` is planned and is listed under [Not built yet](#12-not-built-yet).

```
client ──HTTP──> lms-service ──JDBC──> Oracle 23ai Free
                     │
                     └──Redis──> course-details cache
```

## 9. ERD

![ERD](docs/erd.png)

The tables and their relationships are defined in `src/main/resources/schema.sql`; `cohort_report_view` is the read-only view used by the report endpoint.

## 10. Short answers

### 1. Why is it safe to disable CSRF in this API?

CSRF works by making a logged-in browser send a request to a site that trusts its cookies. This API keeps no session and sets no auth cookie: the only credential is the `Authorization: Bearer` header, which a page on another origin cannot attach for the user. A cross-site request therefore arrives with nothing that identifies the user and is rejected as unauthenticated. There is no automatically attached credential to forge, which is why the stateless filter chain disables CSRF.

### 2. What was the N+1 problem in course details, and how did you fix it?

`GET /api/v1/courses/{id}` returns the course together with its instructor, prerequisite, tags and lessons. Loading the course first and then letting Hibernate resolve each lazy association ran a separate query for every association: the course, its lessons, its tags and its instructor came back in four statements, and the number of statements grew with the size of the collections.

The fix was a JPQL query with `JOIN FETCH` on the instructor and `LEFT JOIN FETCH` on the prerequisite, the tags and the lessons (`CourseRepo.findCourseDetailsById`), so the whole graph comes back in a single statement.

**Before, four queries for one request:**

```log
2026-12-20T23:06:21.800+02:00 DEBUG 12400 --- [Route LMS] [nio-8080-exec-1] org.hibernate.SQL :
    select
        c1_0.id, c1_0.course_level, c1_0.created_at, c1_0.description,
        c1_0.instructor_id, c1_0.prerequisite_id, c1_0.status, c1_0.title, c1_0.updated_at
    from course c1_0
    where c1_0.id=?
2026-12-20T23:06:21.876+02:00 TRACE 12400 --- [Route LMS] [nio-8080-exec-1] org.hibernate.orm.jdbc.bind : binding parameter (1:BIGINT) <- [1]
2026-12-20T23:06:21.923+02:00 DEBUG 12400 --- [Route LMS] [nio-8080-exec-1] org.hibernate.SQL :
    select
        l1_0.course_id, l1_0.id, l1_0.content, l1_0.duration_minutes, l1_0.order_index, l1_0.title
    from lesson l1_0
    where l1_0.course_id=?
2026-12-20T23:06:21.923+02:00 TRACE 12400 --- [Route LMS] [nio-8080-exec-1] org.hibernate.orm.jdbc.bind : binding parameter (1:BIGINT) <- [1]
2026-12-20T23:06:21.930+02:00 DEBUG 12400 --- [Route LMS] [nio-8080-exec-1] org.hibernate.SQL :
    select
        t1_0.course_id, t1_1.id, t1_1.name
    from course_tags t1_0
    join tag t1_1 on t1_1.id=t1_0.tag_id
    where t1_0.course_id=?
2026-12-20T23:06:21.930+02:00 TRACE 12400 --- [Route LMS] [nio-8080-exec-1] org.hibernate.orm.jdbc.bind : binding parameter (1:BIGINT) <- [1]
2026-12-20T23:06:21.930+02:00 DEBUG 12400 --- [Route LMS] [nio-8080-exec-1] org.hibernate.SQL :
    select
        u1_0.id, u1_0.created_at, u1_0.email, u1_0.full_name, u1_0.password, u1_0.phone, u1_0.role
    from users u1_0
    where u1_0.id=?
2026-12-20T23:06:21.930+02:00 TRACE 12400 --- [Route LMS] [nio-8080-exec-1] org.hibernate.orm.jdbc.bind : binding parameter (1:BIGINT) <- [2]
```

**After, one query:**

```log
select
    c1_0.id, c1_0.course_level, c1_0.created_at, c1_0.description, c1_0.instructor_id,
    i1_0.id, i1_0.email, i1_0.full_name, i1_0.phone, i1_0.role,
    l1_0.course_id, l1_0.id, l1_0.content, l1_0.duration_minutes, l1_0.order_index, l1_0.title,
    p1_0.id, p1_0.course_level, p1_0.status, p1_0.title,
    t1_0.course_id, t1_1.id, t1_1.name,
    c1_0.status, c1_0.title, c1_0.updated_at
from course c1_0
join users i1_0 on i1_0.id=c1_0.instructor_id
left join course p1_0 on p1_0.id=c1_0.prerequisite_id
left join course_tags t1_0 on c1_0.id=t1_0.course_id
left join tag t1_1 on t1_1.id=t1_0.tag_id
left join lesson l1_0 on c1_0.id=l1_0.course_id
where c1_0.id=?
order by l1_0.order_index
```

### 3. Why did you cache course details and not the course list?

Course details are the expensive-repeated read in the catalog: one course joined to its lessons, tags, prerequisite and instructor, opened by every student who enters a course. Its content changes only when that one course changes, so evicting by course id keeps the cache correct with one key.

The list depends on `title`, `level`, `tag`, `page`, `size` and `sort`, so every combination needs its own key, and each publish, archive or edit would have to clear all of them. Hits would be rare and invalidation imprecise, so the list stays uncached and reads the database.

### 4. What happens to the LMS when notification-service is down?

TODO: `notification-service` is not written yet.

## 11. Tests

```bash
./mvnw test
```

| Test                           | What it covers                                                                                                                                                                                                               |
|--------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `CohortServiceImplTest`        | The grade calculator, built test-first: full marks, no submissions, missing submissions counted as zero, an ungraded submission, a cohort with no assignments, and the `HALF_UP` rounding case (83.33 of 200 becomes 41.67). |
| `CohortTransactionServiceTest` | The enrollment rules: a successful enrollment, a cohort that is not open, an already enrolled student, an unmet prerequisite, a full cohort, and the order the rules are checked in.                                         |
| `RouteLmsApplicationTests`     | The Spring context loads.                                                                                                                                                                                                    |

The grade calculator was written TDD: the failing tests were committed first, then the implementation.

## 12. Not built yet

- `notification-service` and the event that feeds it (task 10)
- `docker-compose.yml` and a `Dockerfile`
- The GitHub Actions workflow
- The Postman collection and its environment
- The cloud deployment and its public Swagger URL
- The bonus tasks beyond last-seat protection