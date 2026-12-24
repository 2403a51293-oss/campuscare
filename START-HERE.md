# CampusCare — Start Here (Windows + VS Code)

## Fastest way to start
1. Extract the complete ZIP to a normal folder (do not run it from inside the ZIP preview).
2. Install **JDK 21** and **MySQL Server 8**. Start the MySQL service.
3. Open the extracted `college-complaint-management` folder in VS Code.
4. In the project root, copy `.env.example` to `.env` only if `.env` does not already exist. Set `DB_USERNAME`, `DB_PASSWORD`, `ADMIN_EMAIL`, and `ADMIN_PASSWORD` in `.env`. Use a strong admin password of at least 12 characters.
5. Create the database in MySQL Workbench:

   ```sql
   CREATE DATABASE online_complaint_management
     CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

6. From the project root, double-click **`run-project.bat`**. Or in the VS Code terminal run:

   ```powershell
   .\run-project.bat
   ```

   The launcher changes into the correct `backend` folder automatically. You do not need to type `cd backend`.
7. Keep the terminal window open. Wait for `Tomcat started on port 8080` and `Started ComplaintManagementApplication`.
8. Open **http://localhost:8080** in your browser.
9. Use **Student Sign In** for student accounts or **Admin Sign In** for the administrator portal (`http://localhost:8080/admin-login`). The admin account is bootstrapped from `ADMIN_EMAIL` and `ADMIN_PASSWORD` in `.env`; public registration cannot create an administrator.

## VS Code terminal commands (manual)
Run these from the project root:

```powershell
cd .\backend
.\mvnw.cmd spring-boot:run
```

To run the automated tests separately:

```powershell
.\run-tests.bat
```

## If localhost:8080 says connection refused
- Return to the terminal. If you see a PowerShell prompt (`PS ...>`), the app is not running.
- Run `run-project.bat` again and keep the terminal open.
- If startup fails, look for the first `ERROR` or `Caused by:` line. Common causes are MySQL not started, incorrect `.env` credentials, Java version below 21, or port 8080 already being used.
- Check Java with `java -version` (must show 21 or newer).
- Check MySQL is running and that the database credentials in `.env` are correct.

## Features included
- Separate student and administrator sign-in pages with server-side role enforcement.
- Admin can view/filter all complaints, assign staff, mark complaints under review, resolve or reject cases, and close resolved cases. Students receive a notification when an administrator resolves a complaint.
- Role-based student/member, employee, and administrator portals.
- Complaint submission with priority, category, department, location, and image evidence.
- Complaint reference IDs, status timeline, progress comments, resolution proof, confirmation/reopen flow, and feedback.
- Staff assignment, department/category management, SLA/overdue tracking, notifications, reports, CSV export, and audit logs.
- Responsive navigation, accessible focus styles, image previews, password visibility/strength helpers, and one-click complaint-reference copying.

## Important
Do not share your `.env` file publicly; it contains local database and administrator credentials. The project requires internet access on the first Maven Wrapper run to download Maven/dependencies if they are not cached.
