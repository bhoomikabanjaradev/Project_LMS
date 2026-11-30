package com.college.ui;

public class BookDto {

    public String bookId;
    public String title;
    public String author;
    public String category;
    public int totalCopies;
    public int availableCopies;

    public BookDto() {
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
}
