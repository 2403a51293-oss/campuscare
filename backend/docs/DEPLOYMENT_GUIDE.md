# Deployment Guide

## 1. Production Prerequisites
- Java 21 LTS Runtime/JDK
- MySQL 8.x Server (`online_complaint_management` database)
- Dedicated writable upload directory outside the application JAR (e.g., `/var/app/ocms/uploads` or `D:\ocms\uploads`)

## 2. Database Initialization
Run `src/main/resources/db/migration/V1__init_schema.sql` against MySQL 8.x.

## 3. Production Environment Variables
```powershell
$env:SPRING_PROFILES_ACTIVE = "prod"
$env:DB_URL = "jdbc:mysql://<host>:3306/online_complaint_management?useSSL=true&serverTimezone=Asia/Kolkata"
$env:DB_USERNAME = "<db_user>"
$env:DB_PASSWORD = "<db_password>"
$env:APP_UPLOAD_DIR = "<upload_dir>"
$env:ADMIN_NAME = "System Administrator"
$env:ADMIN_EMAIL = "admin@college.edu"
$env:ADMIN_PASSWORD = "<strong-12+-char-password>"
```

## 4. Build & Run
```powershell
mvn clean package -DskipTests
java -jar target/complaint-management-1.0.0.jar
```
