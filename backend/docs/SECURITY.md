# Security Architecture & Controls

1. **Authentication & Password Storage:**
   - BCrypt (`BCryptPasswordEncoder(12)`) for all passwords and admin-issued recovery codes.
   - Public registration strictly creates `ROLE_USER` accounts; `ROLE_EMPLOYEE` and `ROLE_ADMIN` cannot be self-selected.
2. **Brute-Force & Account Lockout:**
   - `CustomAuthenticationFailureHandler` tracks failed login attempts (`app.security.max-failed-attempts=5`) and locks accounts for 15 minutes.
3. **Authorization & Ownership Enforcement:**
   - Route-level RBAC in `SecurityConfig` (`/admin/**`, `/user/**`, `/employee/**`).
   - Service-layer ownership and assignment verification in `ComplaintServiceImpl.verifyAccess()` for complaint details and attachment downloads.
4. **CSRF & Session Security:**
   - Spring Security CSRF enabled on all state-changing `POST` forms.
   - HTTP-only cookies, 30-minute session timeout, max 2 concurrent sessions.
5. **File Upload Hardening:**
   - Stored outside `src/main/resources/static/` in `APP_UPLOAD_DIR`.
   - Validated by extension (`jpg`, `jpeg`, `png`), content type, 5 MB limit, magic-byte signature, and `ImageIO` dimensions.
6. **CSV Formula Injection Protection:**
   - `CsvExportUtil.escape()` prefixes values starting with `=`, `+`, `-`, `@`, `\t`, or `\r` with `'`.
7. **Audit Logging:**
   - `AuditService` logs logins, registrations, status changes, assignments, rejections, and password resets.
