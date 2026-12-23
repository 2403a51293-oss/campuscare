# Testing & QA Guide — CampusCare

## 1. Automated Test Suite (JUnit 5 + Spring Boot Test + MockMvc)

Tests run against an isolated MySQL test database (`online_complaint_management_test` configured in `src/test/resources/application-test.properties`).

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean verify
```

| Test Class | Scope | Tests | Status |
|---|---|---|---|
| `ComplaintLifecycleIntegrationTest` | Full E2E lifecycle, duplicate prevention, rejection, reassignment, reopening, feedback, dashboard stats | 2 | Passed |
| `ComplaintStatusTransitionTest` | 8-state lifecycle & invalid status transition rejection | 3 | Passed |
| `FileAndCsvSecurityTest` | Image magic-byte validation, path traversal prevention, CSV formula-injection escaping | 3 | Passed |
| `SecurityAndWorkflowMockMvcTest` | RBAC route isolation, CSRF enforcement, public/protected endpoints | 5 | Passed |
| `ExpandedWorkflowAndSecurityTest` | Reopen/reassign history, rejection validation, overdue detection, password recovery tokens, employee SLA metrics, disabled user rejection, 5-attempt lockout, role-aware `SavedRequest` redirects | 8 | Passed |
| **Total** | **All automated tests** | **21** | **21 Passed, 0 Failed, 0 Skipped** |

## 2. Live Browser & Responsive Verification (Playwright)

- **E2E Browser Suite (`28 / 28` passed):** Verified student registration, duplicate email rejection, password mismatch, invalid login, multi-image upload/preview/removal, profile & avatar update, password change, admin review/internal-note isolation/assignment/rejection/CSV export/recovery token, employee start/progress/resolve with proof, student feedback/closure, and notifications mark-all-read.
- **Interactive Audit:** `497` links (`0` empty `href`s), `257` buttons, `156` forms verified with `0` console errors and `0` HTTP `5xx` responses.
- **Responsive Viewports:** Verified `0` horizontal overflow across `1920px`, `1440px`, `1366px`, `1024px`, `768px`, `390px`, and `360px`.
- **Detailed Matrix:** See [COMPLETE_TEST_MATRIX.csv](COMPLETE_TEST_MATRIX.csv).
