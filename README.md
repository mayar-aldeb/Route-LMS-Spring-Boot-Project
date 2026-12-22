# Route LMS

Backend for Route Academy's learning platform: admins publish courses and open cohorts, students enroll and complete lessons, instructors grade assignments, and the system issues certificates anyone can verify.

**Stack:** Java 25, Spring Boot 4.1.2, Spring MVC, Spring Data JPA, Spring Security with JWT, Oracle Database 23ai Free, Redis, Maven.

> **Status:** this README only documents what is implemented and working. Anything not built yet is marked `TODO` and listed in [Not built yet](#11-not-built-yet), so nothing here claims work that does not exist.

## Contents

1. [Project layout](#1-project-layout)
2. [Setup](#2-setup)
3. [Configuration](#3-configuration)
4. [Security](#4-security)
5. [API endpoints](#5-api-endpoints)
6. [Caching](#6-caching)
7. [Architecture](#7-architecture)
8. [ERD](#8-erd)
9. [Short answers](#9-short-answers)
10. [Tests](#10-tests)
11. [Not built yet](#11-not-built-yet)

## 1. Project layout

Single Spring Boot application today; `notification-service` is not written yet.

```
src/main/java/org/test1/route_lms
├── controller/     AuthenticationController, UserController, AdminController, CourseController
├── service/        interfaces
├── ServiceImpl/    CourseServiceImpl, LessonServiceImpl, UserServiceImpl, AdminServiceImpl
├── repository/     Spring Data JPA repositories
├── model/          JPA entities
├── dto/            request and response records
├── mapper/         MapStruct mappers
├── secuirty/       JWT filter, JwtService, AuthService, SecurityConfig
├── aop/            ExecutionLog aspect
├── Exception/      domain exceptions and the global handler
└── config/         SeedData
src/main/resources
├── application.properties
├── application-dev.properties
├── application-prod.properties
└── schema.sql
```

## 2. Setup

### Prerequisites

| What | Version used |
| --- | --- |
| JDK | 25 |
| Maven | the bundled `mvnw` wrapper is enough |
| Oracle Database | 23ai Free, listening on `localhost:1521`, service `FREEPDB1` |
| Redis | any recent version on `localhost:6379` |

### Database

The schema is hand-written and is not created by Hibernate: `spring.jpa.hibernate.ddl-auto=validate` and `spring.sql.init.mode=never`. Create the database user and run the script once:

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

### Run

```bash
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080/api/v1`, Swagger UI on `http://localhost:8080/swagger-ui.html`.

With the `dev` profile the `SeedData` component loads demo data at startup: one admin, instructors, students, courses with lessons and tags, and an open cohort. Seeding is skipped when the tables already hold data.

TODO: `docker-compose.yml` that starts Oracle, Redis and the service together, so the whole system comes up with `docker compose up`.

## 3. Configuration

Everything lives in `application.properties`, with `dev` and `prod` overlays.

| Property | Meaning | Current value |
| --- | --- | --- |
| `spring.datasource.url` | Oracle JDBC URL | `jdbc:oracle:thin:@//localhost:1521/FREEPDB1` |
| `spring.datasource.username` / `password` | Database user | `ROUTE_LMS` / dev password |
| `spring.jpa.hibernate.ddl-auto` | Schema strategy | `validate` |
| `spring.cache.type` | Cache provider | `redis` |
| `spring.data.redis.host` / `port` | Redis | `localhost` / `6379` |
| `spring.cache.redis.time-to-live` | Course-details cache lifetime | `10m` |
| `jwt.secret-key` | HMAC key used to sign tokens | dev key |
| `jwt.expiration-ms` | Access-token lifetime | `3600000` (60 min) |
| `jwt.issuer` | Token issuer claim | `Route_LMS-app` |
| `jwt.failed-attempts` | Failed logins before lockout | `5` |
| `jwt.time-before-relogin` | Lockout window in minutes | `15` |

`server.port` is `8080` in `dev` and `7070` in `prod`.

TODO: move the database password and the JWT secret out of the repository into environment variables, and document the `.env` file.

## 4. Security

- Stateless JWT: `POST /api/v1/auth/login` returns a signed token; `JwtAuthenticationFilter` reads `Authorization: Bearer <token>` on every request and builds the security context from the `roles` claim.
- Passwords are stored as BCrypt hashes.
- Roles: `ADMIN`, `INSTRUCTOR`, `STUDENT`, enforced with `@PreAuthorize` on the controller methods.
- An instructor may only modify the courses they own; ownership is checked in the service layer and returns 403.
- Login lockout: after `jwt.failed-attempts` (5) failures for the same email inside `jwt.time-before-relogin` (15) minutes, further attempts return 429 until the window passes. State is held in memory in `JwtService`.
- CSRF is disabled because the API is stateless and authenticates with a header, not a cookie. See [short answer 1](#1-why-is-it-safe-to-disable-csrf-in-this-api).

TODO: replace `anyRequest().permitAll()` in `SecurityConfig` with explicit public matchers (`/api/v1/auth/**`, the public course reads) and `anyRequest().authenticated()`, and remove `httpBasic`.

## 5. API endpoints

Base path `/api/v1`.

### Authentication (task 3)

| Method | Path | Role | Description |
| --- | --- | --- | --- |
| POST | `/auth/register` | public | Register a student. 409 if the email is already used. |
| POST | `/auth/login` | public | Email and password, returns `{token, tokenType, expiresIn}`. 429 after 5 failures in 15 minutes. |

### Users

| Method | Path | Role | Description |
| --- | --- | --- | --- |
| GET | `/users/me` | any authenticated | The logged-in user's details. |

### Admin

| Method | Path | Role | Description |
| --- | --- | --- | --- |
| POST | `/admin/users` | ADMIN | Create an instructor account. |

### Course catalog (task 4)

| Method | Path | Role | Description |
| --- | --- | --- | --- |
| GET | `/courses` | public | Published courses only. Filters `title`, `level`, `tag`; paging `page`, `size` (default 10, max 50); `sort=title` or `sort=newest`. |
| GET | `/courses/{id}` | public | Course details with instructor name, tags and lessons ordered by `orderIndex`. Cached, see [Caching](#6-caching). |
| POST | `/courses` | ADMIN, INSTRUCTOR | Create a course. An instructor becomes its owner; an admin passes `instructorId`. |
| PUT | `/courses/{id}` | ADMIN, INSTRUCTOR | Update title, description, level and tags. Archived courses return 409. |
| PATCH | `/courses/{id}/publish` | ADMIN, INSTRUCTOR | DRAFT to PUBLISHED. 409 if it has no lessons. |
| PATCH | `/courses/{id}/archive` | ADMIN, INSTRUCTOR | PUBLISHED to ARCHIVED. |
| POST | `/courses/{id}/lessons` | ADMIN, INSTRUCTOR | Add a lesson. 409 if `orderIndex` is already used in that course. |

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

TODO: cohorts and enrollment (task 5), lesson progress (task 6), assignments and grading (task 7), certificates (task 8), reports (task 9), and the notification endpoints (task 10).

## 6. Caching

Course details are cached in Redis in a cache named `courses`, keyed by the course id, with a 10-minute lifetime (`@Cacheable` on `CourseServiceImpl.getCourseDetails`). The entry is removed with `@CacheEvict` on all four write paths: updating a course, publishing it, archiving it, and adding a lesson.

The log below is two consecutive requests for the same course. The first misses the cache, runs the query and creates the entry; the second is served from Redis and executes no SQL at all.

```log
2026-12-22T15:15:04.615+02:00 TRACE 3796 --- [Route LMS] [nio-8080-exec-8] o.s.cache.interceptor.CacheInterceptor : Computed cache key '1' for operation Builder[public org.test1.route_lms.dto.Course.CourseDetailsResponse org.test1.route_lms.ServiceImpl.CourseServiceImpl.getCourseDetails(java.lang.Long)] caches=[courses] | key='#courseId' | keyGenerator='' | cacheManager='' | cacheResolver='' | condition='' | unless='' | sync='false'
2026-12-22T15:15:04.615+02:00 TRACE 3796 --- [Route LMS] [nio-8080-exec-8] o.s.cache.interceptor.CacheInterceptor : No cache entry for key '1' in cache(s) [courses]
2026-12-22T15:15:04.650+02:00 DEBUG 3796 --- [Route LMS] [nio-8080-exec-8] org.hibernate.SQL :
    select
        c1_0.id,
        c1_0.course_level,
        c1_0.created_at,
        c1_0.description,
        c1_0.instructor_id,
        i1_0.id,
        i1_0.email,
        i1_0.full_name,
        i1_0.phone,
        i1_0.role,
        l1_0.course_id,
        l1_0.id,
        l1_0.content,
        l1_0.duration_minutes,
        l1_0.order_index,
        l1_0.title,
        p1_0.id,
        p1_0.course_level,
        p1_0.status,
        p1_0.title,
        c1_0.status,
        t1_0.course_id,
        t1_1.id,
        t1_1.name,
        c1_0.title,
        c1_0.updated_at
    from
        course c1_0
    join
        users i1_0
            on i1_0.id=c1_0.instructor_id
    left join
        course p1_0
            on p1_0.id=c1_0.prerequisite_id
    left join
        course_tags t1_0
            on c1_0.id=t1_0.course_id
    left join
        tag t1_1
            on t1_1.id=t1_0.tag_id
    left join
        lesson l1_0
            on c1_0.id=l1_0.course_id
    where
        c1_0.id=?
    order by
        l1_0.order_index
2026-12-22T15:15:04.650+02:00 TRACE 3796 --- [Route LMS] [nio-8080-exec-8] org.hibernate.orm.jdbc.bind : binding parameter (1:BIGINT) <- [1]
2026-12-22T15:15:04.700+02:00 TRACE 3796 --- [Route LMS] [nio-8080-exec-8] o.s.cache.interceptor.CacheInterceptor : Creating cache entry for key '1' in cache(s) [courses]
2026-12-22T15:15:06.328+02:00 TRACE 3796 --- [Route LMS] [nio-8080-exec-2] o.s.cache.interceptor.CacheInterceptor : Computed cache key '1' for operation Builder[public org.test1.route_lms.dto.Course.CourseDetailsResponse org.test1.route_lms.ServiceImpl.CourseServiceImpl.getCourseDetails(java.lang.Long)] caches=[courses] | key='#courseId' | keyGenerator='' | cacheManager='' | cacheResolver='' | condition='' | unless='' | sync='false'
2026-12-22T15:15:06.329+02:00 TRACE 3796 --- [Route LMS] [nio-8080-exec-2] o.s.cache.interceptor.CacheInterceptor : Cache entry for key '1' found in cache(s) [courses]
```

## 7. Architecture

TODO: the architecture diagram. Today the system is one service, `lms-service`, with Oracle and Redis; `notification-service` is planned but not written.

## 8. ERD

TODO: `docs/erd.png`. The tables and their relationships are already defined in `src/main/resources/schema.sql`.

## 9. Short answers

### 1. Why is it safe to disable CSRF in this API?

CSRF works by making a logged-in browser send a request to a site that trusts its cookies. This API keeps no session and sets no auth cookie: the only credential is the `Authorization: Bearer` header, which a page on another origin cannot attach for the user. A cross-site request therefore arrives with nothing that identifies the user and is rejected as unauthenticated. There is no automatically attached credential to forge, which is why the stateless filter chain disables CSRF.

### 2. What was the N+1 problem in course details, and how did you fix it?

`GET /api/v1/courses/{id}` returns the course together with its instructor, prerequisite, tags and lessons. Loading the course first and then letting Hibernate resolve each lazy association ran a separate query for every association: the course, its lessons, its tags and its instructor came back in four statements, and the number of statements grew with the size of the collections.

The fix was a JPQL query with `JOIN FETCH` on the instructor and `LEFT JOIN FETCH` on the prerequisite, the tags and the lessons (`CourseRepo.findCourseDetailsById`), so the whole graph comes back in a single statement.

**Before — four queries for one request:**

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

**After — one query:**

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

Course details are the expensive repeated read in the catalog: one course joined to its lessons, tags, prerequisite and instructor, opened by every student who enters a course. Its content changes only when that one course changes, so evicting by course id keeps the cache correct with one key.

The list depends on `title`, `level`, `tag`, `page`, `size` and `sort`, so every combination needs its own key, and each publish, archive or edit would have to clear all of them. Hits would be rare and invalidation imprecise, so the list stays uncached and reads the database.

### 4. What happens to the LMS when notification-service is down?

TODO: `notification-service` is not written yet.

## 10. Tests

Today the only test is `RouteLmsApplicationTests`, which loads the Spring context:

```bash
./mvnw test
```

TODO: unit tests for the enrollment rules and the grade calculator (JUnit 5 + Mockito), `@WebMvcTest` for the controllers (400 on invalid input, 401 without a token, 403 with the wrong role), and a `@SpringBootTest` journey through enrollment, submission, grading and certificate issuance.

## 11. Not built yet

- Cohorts and enrollment (task 5)
- Lesson progress (task 6)
- Assignments, submissions and grading (task 7)
- Closing a cohort and issuing certificates (task 8)
- Reports (task 9)
- `notification-service` and the event that feeds it (task 10)
- `docker-compose.yml` and a `Dockerfile`
- GitHub Actions workflow
- `docs/erd.png`
- The Postman collection and its environment
- The cloud deployment and its public Swagger URL
- Bonus tasks
