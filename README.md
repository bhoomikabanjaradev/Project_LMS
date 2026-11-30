# Libra — Library Management System

A Java 21 Library Management System with a **JavaFX desktop frontend**, **Spring Boot REST backend**, and **MySQL database**.

## Project structure

```text
library-management-system/
├── src/main/java/com/college/       # Spring Boot backend
│   ├── controller/                  # REST API endpoints
│   ├── model/                       # Book and user domain classes
│   ├── repository/                  # Spring Data JPA repositories
│   ├── service/                     # Library business logic
│   ├── exceptions/                  # Custom exceptions
│   ├── collections/                 # Core Java collections work
│   ├── storage/                     # File handling work
│   └── Application.java             # Spring Boot entry point
├── src/main/resources/
│   └── application.properties       # MySQL and server configuration
├── frontend/                        # Separate JavaFX Maven application
│   └── src/main/java/com/college/ui/
│       ├── MainApp.java
│       ├── ApiClient.java
│       └── BookDto.java
└── migration-backup/vaadin-source/ # Original Vaadin views, kept unchanged
```

## Run the application

### 1. Start the Spring Boot backend

Open a terminal in the project root:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs at `http://localhost:8080`.

### 2. Start the JavaFX desktop frontend

Keep the backend running. Open a second terminal:

```powershell
cd frontend
.\mvnw.cmd clean javafx:run
```

The desktop application connects to the backend at `http://localhost:8080/api`.

## Current functionality

- Dashboard with book title, total copy, available copy and issued copy counts.
- Book collection table and title search.
- Add, update and delete books.
- Issue and return book copies.
- Students, Teachers and Reports navigation placeholders for the next implementation steps.

## Database

The existing MySQL configuration is retained in `src/main/resources/application.properties`. Make sure MySQL is running and the local credentials and `library_management` database are correct.

## Migration notes

The original Vaadin views and stylesheet are copied unchanged into `migration-backup/vaadin-source/`. They are outside the active Java source tree and are not compiled. Existing model, repository, service, exception, collection, file-handling and data files have been preserved.

See [JAVAFX-MIGRATION-GUIDE.md](JAVAFX-MIGRATION-GUIDE.md) for the detailed run instructions and API endpoints.


## Phase 5 backend API

Phase 5 adds persistent student, teacher and borrowing records while retaining the existing book API.

### Students
- `GET /api/students`
- `GET /api/students/{id}`
- `POST /api/students`
- `PUT /api/students/{id}`
- `DELETE /api/students/{id}` (blocked while the student has an active loan)

Example:
```json
{"studentId":"STU001","name":"Asha Sharma","email":"asha@example.com","registrationNumber":"REG2026001","semester":3}
```

### Teachers
- `GET /api/teachers`
- `GET /api/teachers/{id}`
- `POST /api/teachers`
- `PUT /api/teachers/{id}`
- `DELETE /api/teachers/{id}` (blocked while the teacher has an active loan)

Example:
```json
{"teacherId":"TCH001","name":"Ravi Verma","email":"ravi@example.com","department":"Computer Science","subject":"Java"}
```

### Issue, return and borrowing history
- `POST /api/borrowings/issue`
- `GET /api/borrowings`
- `GET /api/borrowings/active`
- `POST /api/borrowings/{recordId}/return`

Issue example:
```json
{"bookId":"BK101","borrowerType":"STUDENT","borrowerId":"STU001","issueDate":"2026-11-27","dueDate":"2026-12-11"}
```
Borrower type must be `STUDENT` or `TEACHER`. Dates use `YYYY-MM-DD`. If dates are omitted, issue date defaults to today and due date defaults to 14 days later. Return can use `{}` or `{"returnDate":"2026-12-12"}`.

### Dashboard and notifications
- `GET /api/dashboard`
- `GET /api/notifications/due-soon` (due within three days)
- `GET /api/notifications/overdue`

### Fine policy
The default fine is 5.00 currency units per overdue calendar day. Change `library.fine-per-day` in `application.properties` to match your college's policy. Fine is calculated and stored when a loan is returned.

### Database and frontend notes
Hibernate's existing `ddl-auto=update` setting is retained; after backup, restarting the backend should create the new `students`, `teachers` and `borrowing_records` tables without dropping the books table. The current JavaFX Students and Teachers pages are still placeholders, and the current book issue/return buttons still call the old stock-only endpoints. The REST endpoints added above must be connected to JavaFX screens before the complete Phase 5 workflow is available from the desktop UI.
