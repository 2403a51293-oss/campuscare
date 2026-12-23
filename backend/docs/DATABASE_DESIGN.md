# Database Design (`online_complaint_management`)

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    academic_departments ||--o{ users : "belongs to"
    departments ||--o{ users : "staffed by"
    departments ||--o{ complaints : "handles"
    complaint_categories ||--o{ complaints : "categorizes"
    users ||--o{ complaints : "submits (user_id)"
    users ||--o{ complaints : "assigned to (assigned_employee_id)"
    complaints ||--o{ complaint_attachments : "has"
    complaints ||--o{ complaint_assignments : "tracks"
    complaints ||--o{ complaint_history : "logs"
    complaints ||--o{ complaint_comments : "contains"
    complaints ||--o| feedback : "receives"
    users ||--o{ notifications : "receives"
    users ||--o{ audit_logs : "performs"
    users ||--o{ password_reset_tokens : "has"
```

## 2. Tables Overview (14 Normalized Tables)
1. `academic_departments`: `id`, `code`, `name`, `active`, `created_at`
2. `departments`: `id`, `code`, `name`, `description`, `default_sla_hours`, `active`, `created_at`, `updated_at`
3. `complaint_categories`: `id`, `name`, `description`, `default_department_id` (FK), `active`, `created_at`
4. `users`: `id`, `full_name`, `college_id` (UK), `employee_id` (UK), `email` (UK), `mobile_number`, `password_hash`, `role`, `account_status`, `academic_department_id` (FK), `department_id` (FK), `designation`, `profile_image`, `failed_login_attempts`, `locked_until`, `created_at`, `updated_at`
5. `complaints`: `id`, `complaint_number` (UK), `title`, `category_id` (FK), `department_id` (FK), `user_id` (FK), `assigned_employee_id` (FK), `priority`, `status`, `building`, `room_number`, `exact_location`, `description`, `expected_resolution_date`, `resolved_at`, `closed_at`, `overdue`, `escalated`, `reopen_count`, `resolution_remarks`, `version`, `created_at`, `updated_at`
6. `complaint_attachments`: `id`, `complaint_id` (FK), `uploaded_by_id` (FK), `attachment_type` (SUBMISSION / RESOLUTION_PROOF), `original_filename`, `stored_filename`, `content_type`, `file_size`, `created_at`
7. `complaint_assignments`: `id`, `complaint_id` (FK), `department_id` (FK), `employee_id` (FK), `assigned_by_id` (FK), `remarks`, `active`, `assigned_at`
8. `complaint_history`: `id`, `complaint_id` (FK), `previous_status`, `new_status`, `performed_by_id` (FK), `remarks`, `created_at`
9. `complaint_comments`: `id`, `complaint_id` (FK), `author_id` (FK), `comment_text`, `internal_note`, `created_at`
10. `notifications`: `id`, `recipient_id` (FK), `complaint_id` (FK), `type`, `title`, `message`, `target_url`, `is_read`, `created_at`
11. `feedback`: `id`, `complaint_id` (FK, UK), `user_id` (FK), `rating`, `comments`, `satisfied`, `created_at`
12. `audit_logs`: `id`, `actor_id` (FK), `actor_email`, `action`, `entity_type`, `entity_id`, `details`, `ip_address`, `created_at`
13. `password_reset_tokens`: `id`, `user_id` (FK), `token_hash`, `issued_by_admin_id` (FK), `expires_at`, `used`, `created_at`
14. `application_settings`: `id`, `setting_key` (UK), `setting_value`, `description`, `updated_at`

## 3. Environment Variables
- `DB_URL`: `jdbc:mysql://localhost:3306/online_complaint_management?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata`
- `DB_USERNAME`: MySQL username
- `DB_PASSWORD`: MySQL password
- `APP_UPLOAD_DIR`: External directory for complaint & profile images (default `./uploads`)
- `ADMIN_EMAIL` / `ADMIN_PASSWORD` / `ADMIN_NAME`: Initial administrator bootstrap
