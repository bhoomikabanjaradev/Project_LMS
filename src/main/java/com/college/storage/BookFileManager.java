
package com.college.storage;

import com.college.model.Book;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BookFileManager {

    private final File dataDirectory = new File("data");
    private final File booksFile = new File(dataDirectory, "books.txt");
    private final File reportFile = new File(dataDirectory, "books-report.txt");

    // Create the data directory if it does not exist.
    public BookFileManager() throws IOException {

        if (!dataDirectory.exists()) {
            boolean created = dataDirectory.mkdirs();

            if (!created) {
                throw new IOException("Could not create data directory.");
            }
        }
    }

    // Save books into the text file.
    public void saveBooks(List<Book> books) throws IOException {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(booksFile))) {

            for (Book book : books) {

                String line = book.getBookId() + "|"
                        + book.getTitle() + "|"
                        + book.getAuthor() + "|"
                        + book.getCategory() + "|"
                        + book.getTotalCopies() + "|"
                        + book.getAvailableCopies();

                writer.write(line);
                writer.newLine();
            }
        }
    }

    // Read books from the text file.
    public List<Book> loadBooks() throws IOException {

        List<Book> books = new ArrayList<>();

        if (!booksFile.exists()) {
            return books;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(booksFile))) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                try {
                    String[] fields = line.split("\\|", -1);

                    if (fields.length != 6) {
                        throw new IllegalArgumentException(
                                "Expected 6 fields."
                        );
                    }

                    String bookId = fields[0];
                    String title = fields[1];
                    String author = fields[2];
                    String category = fields[3];

                    int totalCopies = Integer.parseInt(fields[4]);
                    int availableCopies = Integer.parseInt(fields[5]);

                    if (availableCopies < 0 ||
                            availableCopies > totalCopies) {
                        throw new IllegalArgumentException(
                                "Invalid available copies."
                        );
                    }

                    Book book = new Book(
                            bookId,
                            title,
                            author,
                            category,
                            totalCopies
                    );

                    // Restore the issued-copy count.
                    int issuedCopies = totalCopies - availableCopies;

                    for (int i = 0; i < issuedCopies; i++) {
                        book.issueBook();
                    }

                    books.add(book);

                } catch (RuntimeException e) {
                    throw new IOException(
                            "Invalid book record at line " + lineNumber
                                    + ": " + e.getMessage(),
                            e
                    );
                }
            }
        }

        return books;
    }

    // Generate a readable report.
    public void generateReport(List<Book> books) throws IOException {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(reportFile))) {

            writer.write("LIBRARY BOOK REPORT");
            writer.newLine();
            writer.write("===================");
            writer.newLine();
            writer.newLine();

            for (Book book : books) {

                writer.write("Book ID: " + book.getBookId());
                writer.newLine();

                writer.write("Title: " + book.getTitle());
                writer.newLine();

                writer.write("Author: " + book.getAuthor());
                writer.newLine();

                writer.write("Category: " + book.getCategory());
                writer.newLine();

                writer.write("Total Copies: " + book.getTotalCopies());
                writer.newLine();

                writer.write("Available Copies: "
                        + book.getAvailableCopies());
                writer.newLine();

                writer.write("-----------------------------");
                writer.newLine();
            }
        }
    }

    // Check whether the books file exists.
    public boolean booksFileExists() {
        return booksFile.exists();
    }
}
