# System Architecture

## 1. Architectural Pattern
The application follows a **Layered MVC Architecture** built on Spring Boot 3.5.x, Spring MVC, Spring Security 6, Spring Data JPA (Hibernate), Thymeleaf, Bootstrap 5, and Vanilla JavaScript.

```text
[Browser: HTML5 + CSS3 + Bootstrap 5 + Vanilla JS + Canvas/SVG]
                          │ HTTP / CSRF / Session
                          ▼
[Security Filter Chain: Spring Security 6 + Role-Based Auth + Lockout]
                          │
                          ▼
[Controller Layer: MVC Controllers + @Valid DTO Binding + PRG]
                          │
                          ▼
[Service Layer: @Transactional Interfaces & Implementations]
                          │
        ┌─────────────────┼─────────────────┐
        ▼                 ▼                 ▼
[Repository Layer]  [File Storage]   [Spring Scheduler]
 (Spring Data JPA)  (External Disk)  (Overdue/Reminders)
        │
        ▼
[MySQL 8.x Database (14 Normalized Tables)]
```

## 2. Package Structure (`com.college.complaintmanagement`)
- `config/`: `SecurityConfig`, `WebConfig`, `FileStorageConfig`, `AdminAccountInitializer`, `SchedulingConfig`
- `controller/`: `HomeController`, `AuthController`, `UserController`, `AdminController`, `EmployeeController`, `ComplaintController`, `DepartmentController`, `NotificationController`, `ReportController`, `ProfileController`, `FeedbackController`
- `entity/`: `User`, `Department`, `AcademicDepartment`, `ComplaintCategory`, `Complaint`, `ComplaintAttachment`, `ComplaintAssignment`, `ComplaintHistory`, `ComplaintComment`, `Notification`, `Feedback`, `AuditLog`, `PasswordResetToken`, `ApplicationSetting`
- `repository/`: Spring Data JPA repositories with `@EntityGraph` and custom `@Query` aggregations to avoid N+1 queries.
- `service/` & `service/impl/`: Interfaces and `@Transactional` implementations.
- `dto/`: Form-binding and response DTOs with Jakarta Bean Validation.
- `security/`: `CustomUserDetailsService`, `CustomUserDetails`, `CustomAuthenticationSuccessHandler`, `CustomAuthenticationFailureHandler`, `LoginAttemptService`
- `enums/`: `Role`, `ComplaintStatus`, `Priority`, `AccountStatus`, `NotificationType`, `AttachmentType`
- `exception/`: `GlobalExceptionHandler`, `ResourceNotFoundException`, `InvalidOperationException`, `FileStorageException`, `UnauthorizedAccessException`
- `util/`: `ComplaintNumberGenerator`, `FileValidationUtil`, `CsvExportUtil`

## 3. Security & Authorization Model
- **Roles:** `ROLE_USER` (Students/Faculty submitters), `ROLE_ADMIN` (System/Complaint Administrators), `ROLE_EMPLOYEE` (Department Maintenance/Support Staff).
- **Route Protection:**
  - Public: `/`, `/login`, `/register`, `/css/**`, `/js/**`, `/images/**`, `/icons/**`, `/error/**`
  - User: `/user/**` (`ROLE_USER`)
  - Admin: `/admin/**` (`ROLE_ADMIN`)
  - Employee: `/employee/**` (`ROLE_EMPLOYEE`)
  - Shared Authenticated: `/profile/**`, `/notifications/**`, `/complaints/attachments/**` (ownership/assignment verified in service layer).
- **Passwords:** BCrypt (`PasswordEncoder`), minimum 8 characters, confirm-password validation, change-password verification, admin-assisted password reset tokens.
- **Failed Login Protection:** Tracks failed attempts and temporarily locks accounts after configurable threshold.
- **CSV Formula Injection Prevention:** Prefixes cells starting with `=`, `+`, `-`, `@`, `\t`, `\r` with `'`.

## 4. Concurrency & Data Integrity
- **Complaint Numbering:** Atomic database sequence / synchronized generator producing `OCMS-YYYY-NNNNNN` (e.g., `OCMS-2026-000001`).
- **Optimistic Locking:** `@Version` column on `Complaint` entity to prevent conflicting concurrent updates by Admin/Employee/User.
- **File Upload Safety:** Stored outside `src/main/resources/static/` in configurable `APP_UPLOAD_DIR`, validated by extension, magic bytes (JPEG `FF D8 FF`, PNG `89 50 4E 47`), and `ImageIO` dimension check; orphaned files cleaned up on transaction rollback.
