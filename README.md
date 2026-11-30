<div align="center">

# 📚 Library Management System

**A Java 21 Library Management System with a **JavaFX desktop frontend**, **Spring Boot REST backend**, and **MySQL database**.**

*<i> Project PPT :  [PPT](https://docs.google.com/presentation/d/1tFu5Z0mA4Njdp16v15W0KSeNod2ctn5K/edit?usp=sharing&ouid=110601545158287499720&rtpof=true&sd=true) <i>*
</div>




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
```

## Run the application

### 1. Start the Spring Boot backend

Open a terminal in the project root:

```powershell
.\mvnw.cmd clean           
.\mvnw.cmd spring-boot:run
```

The backend runs at `http://localhost:8080`.

### 2. Start the JavaFX desktop frontend

Keep the backend running. Open a second terminal:

```powershell
cd frontend
.\mvnw.cmd clean javafx:run

or

cd frontend            
..\mvnw.cmd -DskipTests compile
..\mvnw.cmd javafx:run             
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
