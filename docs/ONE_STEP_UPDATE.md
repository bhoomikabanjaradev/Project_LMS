# Combined Phase 5 + Login Update

This archive is a single integrated update based on the uploaded `library-management-system-javafx(3).zip`.

## Included in this update

- JavaFX login dialog for existing account credentials.
- Server-side account authentication with BCrypt password hashes.
- Opaque bearer sessions with a 12-hour expiry and logout invalidation.
- Backend role checks: Admin and Librarian have staff access; Student and Teacher are restricted to read-only book catalogue access.
- Admin-only account creation API for Student, Teacher, and Librarian accounts with temporary passwords.
- Password-change API; new accounts are flagged to require a password change.
- Bootstrap of the first Admin from environment variables; no default admin password is hard-coded.
- JavaFX navigation hides staff-only screens from Student and Teacher accounts.
- Corrected `TeacherDto.java` source folder so it matches its declared package.
- Database credentials are now read from environment variables rather than stored in the project properties file.

## First-time setup

Set these environment variables before starting the backend:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
$env:LIBRARY_ADMIN_USERNAME="admin"
$env:LIBRARY_ADMIN_PASSWORD="Choose-A-Long-Unique-Password"
$env:LIBRARY_ADMIN_NAME="Library Administrator"
$env:LIBRARY_ADMIN_EMAIL="admin@localhost"
```

Create the database `library_management` in MySQL if it does not already exist. Start the backend, then start the JavaFX frontend. On first startup, the backend creates the Admin account only if the configured username does not already exist. The bootstrap password must be at least 12 characters. Change the password after first login.

## Admin account creation API

After logging in, send a POST request to `http://localhost:8080/api/auth/accounts` with the returned bearer token:

```json
{
  "username": "student001",
  "displayName": "Student Name",
  "email": "student@example.com",
  "role": "STUDENT",
  "temporaryPassword": "Temporary-Pass-2026"
}
```

Allowed roles are `STUDENT`, `TEACHER`, and `LIBRARIAN`. The same endpoint is used to create any of these account types. Temporary passwords must be at least 10 characters. Password change endpoint: `POST /api/auth/change-password` with `currentPassword` and `newPassword` in the JSON body and the bearer token in the Authorization header.

## Files added

- `src/main/java/com/college/auth/LibraryAccount.java`
- `src/main/java/com/college/auth/LibrarySession.java`
- `src/main/java/com/college/auth/LibraryAccountRepository.java`
- `src/main/java/com/college/auth/LibrarySessionRepository.java`
- `src/main/java/com/college/auth/PasswordConfig.java`
- `src/main/java/com/college/auth/AuthController.java`
- `src/main/java/com/college/auth/ApiAuthorization.java`
- `src/main/java/com/college/auth/AuthWebConfig.java`
- `src/main/java/com/college/auth/AdminBootstrap.java`
- `docs/ONE_STEP_UPDATE.md`

## Files replaced or moved

- `pom.xml` — adds BCrypt password hashing dependency.
- `src/main/resources/application.properties` — uses environment-based database and bootstrap-admin settings.
- `frontend/src/main/java/com/college/ui/ApiClient.java` — login, bearer token, account creation, password change, and logout support.
- `frontend/src/main/java/com/college/ui/MainApp.java` — login dialog, role-aware navigation, and logout action.
- `frontend/src/main/java/com/college/ui/TeacherDto.java` — relocated from the incorrect `frontend/src/main/java/com/college/TeacherDto.java` path to match package `com.college.ui`.

## Important verification status / remaining work

The source archive was updated, but a full Maven build could not be run in this environment because the Maven wrapper could not download Maven from Maven Central. Therefore this archive is **not represented as build-verified**. Run the build commands below on a machine with network access and Java 21:

```powershell
.\mvnw.cmd clean package
cd frontend
.\mvnw.cmd clean package
```

This update establishes login and backend role enforcement. The existing Phase 5 circulation, fine, dashboard, overdue-alert, and borrowing-history workflows still require end-to-end verification. Student/Teacher personal borrowing-history screens, a graphical Admin account-management form, and a forced first-login password-change screen are not included in this update yet; account creation and password change are exposed through the authenticated API. Do not deploy this as a production system until the build, authorization tests, database migration, and workflows have been tested.
