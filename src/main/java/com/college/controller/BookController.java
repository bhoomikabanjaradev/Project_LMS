package com.college.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.college.model.Book;
import com.college.service.LibraryService;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final LibraryService libraryService;

    public BookController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping
    public List<Book> getBooks(
            @RequestParam(required = false) String title) {
        if (title != null && !title.isBlank()) {
            return libraryService.searchByTitle(title.trim());
        }
        return libraryService.getAllBooks();
    }

    @GetMapping("/{bookId}")
    public Book getBook(@PathVariable String bookId) {
        return libraryService.searchBook(bookId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book addBook(@RequestBody BookRequest request) {
        validate(request);
        return libraryService.addBook(toBook(request));
    }

    @PutMapping("/{bookId}")
    public Book updateBook(
            @PathVariable String bookId,
            @RequestBody BookRequest request) {
        validate(request);
        return libraryService.updateBook(bookId, toBook(request));
    }

    @DeleteMapping("/{bookId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable String bookId) {
        libraryService.deleteBook(bookId);
    }

    @PostMapping("/{bookId}/issue")
    public Book issueBook(@PathVariable String bookId) {
        return libraryService.issueBook(bookId);
    }

    @PostMapping("/{bookId}/return")
    public Book returnBook(@PathVariable String bookId) {
        return libraryService.returnBook(bookId);
    }

    private Book toBook(BookRequest request) {
        return new Book(
                request.bookId(),
                request.title(),
                request.author(),
                request.category(),
                request.totalCopies()
        );
    }

    private void validate(BookRequest request) {
        if (request == null
                || isBlank(request.bookId())
                || isBlank(request.title())
                || isBlank(request.author())
                || isBlank(request.category())
                || request.totalCopies() < 1) {
            throw new IllegalArgumentException(
                    "Enter a book ID, title, author, category and at least one copy."
            );
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
