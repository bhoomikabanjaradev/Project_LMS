
package com.college.collections;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import com.college.model.Book;
import com.college.exceptions.InvalidBookDataException;

public class BookCollection { //NOte: Collections Framework we used

    // 1. ArrayList: Stores all books 
    private final ArrayList<Book> books = new ArrayList<>();

    // 2. HashMap: Stores books using their unique IDs
    private final HashMap<String, Book> booksById = new HashMap<>();
    
    // 3. HashSet: Stores unique book categories so,No duplicate categories
    private final HashSet<String> categories = new HashSet<>();

    // 4. Queue: Stores reservation requests //follows FIFO
    private final Queue<String> reservationQueue = new LinkedList<>();

    // Add book
    public boolean addBook(Book book) {

        if (book == null) {
            throw new InvalidBookDataException(
                "Book object cannot be null."
            );
        }

        if (booksById.containsKey(book.getBookId())) {
            throw new InvalidBookDataException(
                "Book ID already exists: " + book.getBookId()
            );
        }

        books.add(book);
        booksById.put(book.getBookId(), book);
        categories.add(book.getCategory());

        return true;
    }

    // Get all books
    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    // Find book by ID
    public Book findBookById(String bookId) {
        return booksById.get(bookId);
    }

    // Search by title
    public List<Book> searchByTitle(String keyword) {

        List<Book> result = new ArrayList<>();

        if (keyword == null || keyword.isBlank()) {
            return result;
        }

        for (Book book : books) {

            if (book.getTitle()
                    .toLowerCase()
                    .contains(keyword.toLowerCase())) {

                result.add(book);
            }
        }

        return result;
    }

    // Get categories
    public Set<String> getCategories() {
        return new HashSet<>(categories);
    }

    // Add reservation
    public void addReservation(String bookId, String studentId) {

        reservationQueue.offer(bookId + ":" + studentId);
    }

    // Process reservation
    public String processNextReservation() {
        return reservationQueue.poll();
    }

    // Reservation count
    public int getReservationCount() {
        return reservationQueue.size();
    }
}
