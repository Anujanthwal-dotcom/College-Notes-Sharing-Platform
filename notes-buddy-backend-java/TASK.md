# Porting Plan: NotesBuddy NestJS → Spring Boot

## Step 0 — Fix package structure and config
- Rename package from `com.app.notes_buddy_backend_java` to something cleaner like `com.notesbuddy`
- Set up `application.yml` with DB connection, JPA ddl-auto, multipart config, mail, and Caffeine cache
- Add `@EnableCaching` to the main class

## Step 1 — JPA Entities (5 files)
Map the 5 NestJS entities to JPA:

| Entity | Table | Key JPA annotations |
|--------|-------|---------------------|
| `College` | `colleges` | `@Entity`, `@Id`, `@GeneratedValue(IDENTITY)` |
| `Course` | `course` | Same pattern |
| `User` | `users` | `@ManyToOne`→College, Course; `@OneToMany`→Note, SearchLog; `@Column(unique=true)` on email |
| `Note` | `notes` | `@ManyToOne`→User, College, Course; `@Exclude` equivalent = `@JsonIgnore` on fileKey |
| `SearchLog` | `searches` | `@ManyToOne`→User |

## Step 2 — Repositories (5 files)
Simple `JpaRepository<Entity, Long>` interfaces. Add:
- `UserRepository.findByEmail(String)` (for JWT auth)
- `NoteRepository` with `@Query` for ILIKE search + pagination
- `SearchLogRepository` with `findByUserIdOrderByTimestampDesc` for recent searches

## Step 3 — DTOs (request + response classes)
One class per API contract:
- `AuthRequest`, `SignupRequest`, `OtpRequest`, `VerifyOtpRequest`
- `UserUpdateRequest`, `NoteUpdateRequest`
- `SearchNotesRequest` (with `@RequestParam` defaults for page/limit)
- `AuthResponse`, `RegistrationTokenResponse`, `AnalyticsResponse`
- `SearchResponse` (generic wrapper for paginated results)

## Step 4 — Service layer (11 services)
- **CollegeService** — findOrCreate by name, list all
- **CourseService** — findOrCreate by name, list all
- **StorageService** — MinIO/S3 upload, getFileStream, emptyBucket (same S3 API)
- **ScannerService** — ClamAV TCP socket via `java.net.Socket` using `INSTREAM` command
- **EmailService** — `JavaMailSender` to send OTP
- **OtpCacheService** — Caffeine `Cache<String, String>` with 10-min expiry
- **CryptoService** — `BCryptPasswordEncoder` (from Spring Security)
- **UserService** — register, findOne (with college/course joined), delete, update
- **NoteService** — upload (scan → store → save), search (Specification or @Query with ILIKE), download (stream from MinIO), update, delete (ownership check)
- **SearchService** — logSearch (upsert by query+user), getRecentSearches (last 5)
- **AnalyticsService** — count users + notes
- **AdminService** — analytics + reset (TRUNCATE + empty bucket)

## Step 5 — Security (3 classes)
- **JwtTokenProvider** — generate, verify, extract claims using JJWT
- **JwtAuthenticationFilter** — `OncePerRequestFilter`, reads `Authorization` header, validates JWT, loads User from DB, sets `SecurityContextHolder`
- **SecurityConfig** — `SecurityFilterChain` + `BCryptPasswordEncoder` bean, permit `/auth/**`, `/college/**`, `/course/**`, `/analytics/**`; require auth for everything else

## Step 6 — Controllers (8 files)
Map each NestJS controller 1:1:

| Controller | Endpoints |
|-----------|-----------|
| `AuthController` | `POST /auth/login`, `/signup`, `/get-otp`, `/verify-otp` |
| `UserController` | `GET /user/data`, `PATCH /user/update`, `DELETE /user/delete` |
| `NoteController` | `POST /note/upload`, `GET /note/my-notes`, `/note/college-notes`, `/note/download/{id}`, `PATCH /note/{id}`, `DELETE /note/{id}` |
| `SearchController` | `GET /search`, `/search/history` |
| `CollegeController` | `GET /college/list` |
| `CourseController` | `GET /course/all` |
| `AnalyticsController` | `GET /analytics/get-analytics` |
| `AdminController` | `GET /admin/analytics`, `DELETE /admin/reset-application` |

## Step 7 — Global exception handler
- `@RestControllerAdvice` with `@ExceptionHandler` for `BadRequestException`, `UnauthorizedException`, `NotFoundException`, generic `Exception`
- Returns consistent JSON: `{ statusCode, message, timestamp }`

## Step 8 — Application config
- Finalize `application.yml` with all env vars (DB, MinIO, SMTP, ClamAV, JWT secret, admin creds)
- Set server port to 8080

---

## Order of implementation (what to build first)

**Phase A (foundation, no dependencies):**
1. Package rename + `application.yml`
2. JPA Entities + Repositories
3. DTOs
4. `CollegeService` + `CourseService`

**Phase B (infrastructure services):**
5. `StorageService` (MinIO)
6. `ScannerService` (ClamAV)
7. `EmailService` + `OtpCacheService`

**Phase C (security):**
8. `JwtTokenProvider` + `JwtAuthenticationFilter` + `SecurityConfig`

**Phase D (business logic):**
9. `UserService` + `UserController`
10. `AuthService` + `AuthController`
11. `NoteService` + `NoteController`
12. `SearchService` + `SearchController`
13. `AnalyticsService` + `AnalyticsController` + `AdminService` + `AdminController`

**Phase E (polish):**
14. `GlobalExceptionHandler`
15. Verify all endpoints match expected contracts

---

## Key mapping: NestJS → Spring Boot patterns

| NestJS | Spring Boot |
|--------|------------|
| `@Req() req: Request` → `req.user` | Inject `@AuthenticationPrincipal` or get from `SecurityContextHolder` |
| `ParseIntPipe` | `@PathVariable int id` or `@RequestParam @Min(1) int page` |
| `FileInterceptor('file')` | `@RequestParam("file") MultipartFile file` |
| `AuthGuard('jwt')` | `JwtAuthenticationFilter` in filter chain |
| `@Exclude()` on password/fileKey | `@JsonIgnore` or DTOs without sensitive fields |
| `catch(() => {})` fire-and-forget | `@Async` + `@EnableAsync` or `CompletableFuture.runAsync` |
| `typeorm` ILIKE | JPA `@Query("SELECT n FROM Note n WHERE LOWER(n.subject) LIKE LOWER(:term)")` |
| `class-validator` decorators | `jakarta.validation` annotations (`@NotBlank`, `@Email`, etc.) |
