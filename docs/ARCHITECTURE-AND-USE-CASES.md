# Application Architecture and Use Cases

## Architecture

```mermaid
flowchart TD
    UI[JavaFX Desktop Frontend]
    API[Spring Boot REST Controllers]
    SERVICE[LibraryService]
    REPO[BookRepository / Spring Data JPA]
    DB[(MySQL: library_management)]

    UI <-->|HTTP + JSON| API
    API --> SERVICE
    SERVICE --> REPO
    REPO <--> DB
```

The JavaFX client does not connect directly to MySQL. It sends HTTP requests to Spring Boot. Spring Boot applies business rules through the service layer and accesses MySQL through Spring Data JPA.

## Current book-management use cases

```mermaid
flowchart LR
    Librarian([Librarian])
    subgraph LMS[Library Management System]
        View((View books))
        Search((Search books))
        Add((Add book))
        Update((Update book))
        Delete((Delete book))
        Issue((Issue book copy))
        Return((Return book copy))
        Dashboard((View dashboard))
    end
    Librarian --> View
    Librarian --> Search
    Librarian --> Add
    Librarian --> Update
    Librarian --> Delete
    Librarian --> Issue
    Librarian --> Return
    Librarian --> Dashboard
```

Student and teacher management, borrower-linked issue records, due dates, return dates, fines, authentication and role-based access are future Phase 5 work. The current issue/return API only adjusts a book's available-copy count; it does not yet store who borrowed a copy.
