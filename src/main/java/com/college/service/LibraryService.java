
package com.college.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.college.model.Book;
import com.college.repository.BookRepository;
import com.college.exceptions.BookNotFoundException;
import com.college.exceptions.InvalidBookDataException;

@Service
public class LibraryService {

    private final BookRepository bookRepository;

    public LibraryService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // Add a new book
    public Book addBook(Book book) {

        if (book == null) {
            throw new InvalidBookDataException("Book cannot be null.");
        }

        if (bookRepository.existsById(book.getBookId())) {
            throw new InvalidBookDataException(
                "A book with this ID already exists."
            );
        }

        return bookRepository.save(book);
    }

    // Get all books
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    // Search book by ID
    public Book searchBook(String bookId) {

        return bookRepository.findById(bookId)
            .orElseThrow(() -> new BookNotFoundException(
                "Book not found with ID: " + bookId
            ));
    }

    // Search books by title
    public List<Book> searchByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    // Update book details
    @Transactional
    public Book updateBook(String bookId, Book updatedBook) {

        if (updatedBook == null) {
            throw new InvalidBookDataException(
                "Updated book cannot be null."
            );
        }

        Book existingBook = searchBook(bookId);

        int issuedCopies =
            existingBook.getTotalCopies()
            - existingBook.getAvailableCopies();

        if (updatedBook.getTotalCopies() < issuedCopies) {
            throw new InvalidBookDataException(
                "Total copies cannot be less than currently issued copies."
            );
        }

        existingBook.setTitle(updatedBook.getTitle());
        existingBook.setAuthor(updatedBook.getAuthor());
        existingBook.setCategory(updatedBook.getCategory());
        existingBook.setTotalCopies(updatedBook.getTotalCopies());

        existingBook.setAvailableCopies(
            updatedBook.getTotalCopies() - issuedCopies
        );

        return bookRepository.save(existingBook);
    }

    // Delete book
    public void deleteBook(String bookId) {

        Book book = searchBook(bookId);

        if (book.getAvailableCopies() != book.getTotalCopies()) {
            throw new InvalidBookDataException(
                "Cannot delete a book while copies are issued."
            );
        }

        bookRepository.delete(book);
    }

    // Issue a book
    @Transactional
    public Book issueBook(String bookId) {

        Book book = searchBook(bookId);

        book.issueBook();

        return bookRepository.save(book);
    }

    // Return a book
    @Transactional
    public Book returnBook(String bookId) {

        Book book = searchBook(bookId);

        book.returnBook();

        return bookRepository.save(book);
    }
}
