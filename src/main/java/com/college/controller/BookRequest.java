package com.college.controller;

public record BookRequest(
        String bookId,
        String title,
        String author,
        String category,
        int totalCopies) {
}
