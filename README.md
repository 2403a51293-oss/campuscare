# Online Complaint Management System (CampusCare)

An enterprise-grade College / University Online Complaint Management System built with **Java 21**, **Spring Boot 3.5.9**, **Spring Security 6**, **Spring Data JPA (Hibernate)**, **Thymeleaf**, **Bootstrap 5**, **Vanilla JavaScript**, and **MySQL 8.x**.

---

## 1. Academic Project Documentation

### Abstract
Educational institutions handle hundreds of infrastructure, IT, hostel, academic, and administrative grievances every semester. Manual paper registers and fragmented emails lead to lost complaints, lack of accountability, and delayed resolutions. **CampusCare** provides a centralized, role-based web portal enabling students and college members to submit complaints with photographic evidence, track live status transitions, and rate resolution quality, while empowering administrators and department staff with SLA deadlines, automated overdue escalation, and real-time analytics.

### Problem Statement
Traditional campus grievance handling lacks:
- Unique tracking reference numbers and transparent status visibility.
- Structured routing to maintenance/service departments with SLA accountability.
- Photographic proof of issues and completed repairs.
- Aggregated reporting for institutional decision-making.

### Objectives
1. Provide a secure, 3-role portal (`ROLE_USER`, `ROLE_ADMIN`, `ROLE_EMPLOYEE`).
2. Enforce strict server-side authorization, CSRF protection, BCrypt hashing, and input validation.
3. Implement an 8-state complaint lifecycle (`SUBMITTED` → `UNDER_REVIEW` → `ASSIGNED` → `IN_PROGRESS` → `RESOLVED` → `CLOSED`, plus `REJECTED` and `REOPENED`).
4. Support secure multi-image uploads (up to 5 JPEG/PNG images, 5 MB each) stored outside the public static directory.
5. Deliver real-time MySQL-backed dashboards, native HTML5 Canvas analytics, CSV exports, and automated overdue detection.

### Existing System vs. Proposed System
| Aspect | Existing Manual / Legacy System | Proposed CampusCare System |
|--------|--------------------------------|----------------------------|
| Submission | Paper forms / ad-hoc emails | Structured web form with location, priority & image proof |
| Tracking | Verbal follow-ups | Unique `OCMS-YYYY-NNNNNN` ID & vertical timeline |
| Assignment | Manual phone calls | Department-validated assignment with live staff workload |
| Accountability | No SLA tracking | Automated overdue detection & admin escalation |
| Analytics | None | Real-time MySQL aggregations & native Canvas charts |

### Module Descriptions
1. **Authentication & Security Module:** Public `ROLE_USER` registration, BCrypt(12) hashing, failed-login lockout, session management, and admin-assisted password recovery.
2. **User Portal:** Dashboard, complaint submission, multi-image upload, complaint tracking, resolution confirmation, reopening, and 1–5 star feedback.
3. **Administrator Control Panel:** 14-metric dashboard, 4 live charts, advanced filtering, pagination, department/employee assignment, user/employee/department/category management, audit logs, and CSV export.
4. **Employee Workspace:** Assigned complaint queue, accept/start work, progress updates, resolution proof upload, and performance metrics.
5. **Notification & Scheduling Engine:** Database-backed in-app notifications with Fetch API polling, plus scheduled overdue detection and deadline reminders.

---

## 2. Technology Stack
- **Backend:** Java 21, Spring Boot 3.5.9, Spring MVC, Spring Security 6, Spring Data JPA, Hibernate, Maven
- **Frontend:** HTML5, CSS3, Bootstrap 5, Thymeleaf, Vanilla JavaScript, HTML5 Canvas
- **Database:** MySQL 8.x (`online_complaint_management`)

## 3. Prerequisites
- **Java JDK 21+** (`java -version`)
- **Apache Maven 3.9+** (`mvn -version`)
- **MySQL Server 8.x** running on port `3306`

## 4. Database Setup
```sql
CREATE DATABASE online_complaint_management
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```
Optionally run `src/main/resources/db/migration/V1__init_schema.sql` and `src/main/resources/db/seed/dev_sample_data.sql` (in `dev` profile, `DevDataSeeder` also seeds reference departments, categories, and sample accounts automatically).

## 5. Environment Variables
```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/online_complaint_management?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
$env:APP_UPLOAD_DIR = "./uploads"
$env:ADMIN_NAME = "System Administrator"
$env:ADMIN_EMAIL = "admin@college.edu"
$env:ADMIN_PASSWORD = "ChangeThisStrongPassword123!"
```

## 6. Build & Run Commands

**Windows / VS Code quick start:** Extract the ZIP, open the project root (`college-complaint-management`) in VS Code, configure `.env`, then run `run-project.bat` from the root folder. The launcher automatically enters `backend`, so you do not need to guess the folder path. Keep the terminal open and visit `http://localhost:8080` only after Spring Boot reports that Tomcat has started. See [START-HERE.md](START-HERE.md) for troubleshooting.

Using the included Maven Wrapper (recommended):
```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```
Or launch directly using the helper script:
```powershell
.\run-project.bat
```
Open: **http://localhost:8080**

## 7. Account Setup
- **Administrator:** Provisioned on first startup using `ADMIN_NAME`, `ADMIN_EMAIL`, and `ADMIN_PASSWORD` environment variables (minimum 12-character password).
- **Students & College Members:** Self-register at `/register` using a valid College ID, academic department, and institutional email.
- **Department Employees:** Created by an authenticated Administrator under **Employees** (`/admin/employees`).

## 8. Role-Based Guides

### User Guide (Students & College Members)
1. **Register & Sign In:** Click **Register** on the homepage, fill in your College ID, academic department, email, mobile number, and password, then sign in at `/login`.
2. **Submit a Complaint:** Open **Submit Complaint**, choose category, department, priority, building/room/location, description (min 20 chars), optionally attach up to 5 JPEG/PNG images (5 MB each), check the confirmation box, and submit.
3. **Track Progress:** Use **My Complaints** or **Track Complaint** with your `OCMS-YYYY-NNNNNN` reference number to view the vertical status timeline and staff updates.
4. **Verify Resolution & Feedback:** Once marked **Resolved**, inspect resolution remarks/proof images, click **Confirm Resolution & Close**, and submit a 1–5 star rating. If unresolved, click **Reopen Complaint** and provide a reason.
5. **Profile & Password:** Use **My Profile** to update your name, mobile number, profile photo, or change your password.

### Administrator Guide
1. **Dashboard:** Monitor 14 live KPIs (users, employees, departments, today's complaints, overdue count, resolution %, average resolution hours, average rating) and Canvas charts.
2. **Complaint Management:** Filter complaints by keyword, department, category, status, or overdue flag. Open any complaint to mark **Under Review**, **Assign/Reassign** to an active employee in the selected department, **Reject** with a mandatory reason, **Close**, add internal notes, or export filtered data to CSV.
3. **Employee & User Management:** Create employee accounts under **Employees**, monitor active workloads, activate/deactivate accounts, or issue 8-digit temporary password recovery codes.
4. **Departments & Categories:** Add or toggle complaint-handling departments (with SLA hours), academic departments, and complaint categories.
5. **Reports & Audit Logs:** View 12-month trends, print/save PDF reports, and review security audit logs.

### Employee Guide (Department Staff)
1. **Dashboard & Performance:** View assigned, in-progress, resolved, and overdue counts, plus your SLA scorecard, monthly resolved cases chart, and priority SLA adherence under **My Performance**.
2. **Handle Assigned Complaints:** Open any assigned complaint to view location details and user-uploaded images.
3. **Start Work & Update Progress:** Click **Start Work** to transition the ticket to `IN_PROGRESS`, and post **Progress Updates** visible to the complainant.
4. **Resolve with Proof:** Enter resolution remarks (min 10 chars), optionally upload resolution proof images, and click **Mark as Resolved**.
5. **Request Reassignment:** If a ticket belongs to another specialist or department, submit a **Request Reassignment** note to administrators.

## 9. Documentation
- [Architecture Overview](backend/docs/ARCHITECTURE.md)
- [Database Design](backend/docs/DATABASE_DESIGN.md)
- [Requirements Specification](backend/docs/REQUIREMENTS.md)
- [Security Architecture](backend/docs/SECURITY.md)
- [Deployment Guide](backend/docs/DEPLOYMENT_GUIDE.md)
- [Testing & QA Guide](backend/docs/TESTING.md)

## 10. Troubleshooting
- **`mvnw.cmd` / Java issues:** Ensure JDK 21+ is installed and `JAVA_HOME` points to your JDK directory.
- **MySQL connection refused:** Start the MySQL 8.x service on port `3306` and verify `DB_USERNAME` / `DB_PASSWORD`.
