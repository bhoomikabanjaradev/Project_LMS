
package com.college.model;

import com.college.exceptions.BookNotIssuedException;
import com.college.exceptions.BookUnavailableException;

import jakarta.persistence.*;

@Entity 
//@Entity tells JPA to manage this class.
// @Table(name = "books") maps it to the MySQL books table.
@Table(name = "books")
public class Book {

    @Id
    @Column(name = "book_id", nullable = false, unique = true)
    private String bookId; // Book properties //Encapslation - All properties are private. We access them by getters and modify permitted fields using setters

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false)
    private String category;

    @Column(name = "total_copies", nullable = false)
    private int totalCopies;

    @Column(name = "available_copies", nullable = false)
    private int availableCopies;

    // Required by JPA
    public Book() {
    }

    public Book(String bookId, String title, String author,
                String category, int totalCopies) {

        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    public String getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getCategory() {
        return category;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    // Issue a book
    public void issueBook() {

        if (availableCopies <= 0) {
            throw new BookUnavailableException(
                "Sorry! This book is currently unavailable."
            );
        }

        availableCopies--;
    }

    // Return a book
    public void returnBook() {

        if (availableCopies >= totalCopies) {
            throw new BookNotIssuedException(
                "No outstanding issued copy exists for this book."
            );
        }

        availableCopies++;
    }
}
