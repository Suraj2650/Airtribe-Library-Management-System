package com.airtribe.library.service;

import com.airtribe.library.model.Book;
import com.airtribe.library.model.Loan;
import com.airtribe.library.model.Patron;
import com.airtribe.library.observer.LibraryEvent;
import com.airtribe.library.observer.LibraryEventListener;
import com.airtribe.library.search.BookSearchStrategy;
import com.airtribe.library.search.BookSearchStrategyFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class LibraryService {
    private static final Logger logger = LoggerFactory.getLogger(LibraryService.class);
    private final Map<String, Book> booksByIsbn = new HashMap<>();
    private final Map<String, Patron> patronsById = new HashMap<>();
    private final Map<String, Loan> loansById = new HashMap<>();
    private final List<LibraryEventListener> listeners = new ArrayList<>();

    public void addListener(LibraryEventListener listener) {
        if (listener == null) throw new IllegalArgumentException("Listener cannot be null.");
        if (!listeners.contains(listener)) listeners.add(listener);
    }

    public void removeListener(LibraryEventListener listener) { listeners.remove(listener); }

    public void addBook(Book book) {
        if (book == null) throw new IllegalArgumentException("Book cannot be null.");
        if (booksByIsbn.containsKey(book.getIsbn())) throw new IllegalArgumentException("A book with this ISBN already exists.");
        booksByIsbn.put(book.getIsbn(), book);
        logger.info("Added book with ISBN {}", book.getIsbn());
        publish("BOOK_ADDED", "Book added: " + book.getTitle());
    }

    public void updateBook(String isbn, String title, String author, int publicationYear, int totalCopies) {
        isbn = requireText(isbn, "ISBN");
        Book book = requireBook(isbn);
        int borrowedCopies = book.getBorrowedCopies();
        if (totalCopies < 1 || totalCopies < borrowedCopies) {
            throw new IllegalArgumentException("Total copies cannot be less than borrowed copies or one.");
        }
        book.updateDetails(title, author, publicationYear);
        book.updateTotalCopies(totalCopies);
        logger.info("Updated book with ISBN {}", isbn);
        publish("BOOK_UPDATED", "Book updated: " + isbn);
    }

    public void removeBook(String isbn) {
        isbn = requireText(isbn, "ISBN");
        Book book = requireBook(isbn);
        if (book.getBorrowedCopies() > 0) throw new IllegalStateException("A book with borrowed copies cannot be removed.");
        booksByIsbn.remove(isbn);
        logger.info("Removed book with ISBN {}", isbn);
        publish("BOOK_REMOVED", "Book removed: " + isbn);
    }

    public List<Book> searchBooks(BookSearchStrategyFactory.SearchField field, String query) {
        if (query == null || query.isBlank()) throw new IllegalArgumentException("Search query cannot be blank.");
        BookSearchStrategy strategy = BookSearchStrategyFactory.create(field);
        return strategy.search(new ArrayList<>(booksByIsbn.values()), query.trim());
    }

    public void addPatron(Patron patron) {
        if (patron == null) throw new IllegalArgumentException("Patron cannot be null.");
        if (patronsById.containsKey(patron.getId())) throw new IllegalArgumentException("A patron with this ID already exists.");
        patronsById.put(patron.getId(), patron);
        logger.info("Added patron {}", patron.getId());
        publish("PATRON_ADDED", "Patron added: " + patron.getId());
    }

    public void updatePatron(String patronId, String name, String email) {
        patronId = requireText(patronId, "Patron ID");
        Patron patron = requirePatron(patronId);
        patron.updateInformation(name, email);
        logger.info("Updated patron {}", patronId);
        publish("PATRON_UPDATED", "Patron updated: " + patronId);
    }

    public Loan checkoutBook(String isbn, String patronId) {
        isbn = requireText(isbn, "ISBN");
        patronId = requireText(patronId, "Patron ID");
        Book book = requireBook(isbn);
        Patron patron = requirePatron(patronId);
        // Construct and validate the loan before changing inventory.
        Loan loan = new Loan(isbn, patronId);
        book.checkoutCopy();
        loansById.put(loan.getId(), loan);
        patron.addLoanToHistory(loan);
        logger.info("Book {} checked out by patron {}", isbn, patronId);
        publish("BOOK_CHECKED_OUT", "Book " + isbn + " checked out by patron " + patronId);
        return loan;
    }

    public void returnBook(String loanId) {
        loanId = requireText(loanId, "Loan ID");
        Loan loan = loansById.get(loanId);
        if (loan == null) throw new IllegalArgumentException("Loan not found: " + loanId);
        if (loan.isReturned()) throw new IllegalStateException("This loan has already been returned.");
        Book book = requireBook(loan.getBookIsbn());
        book.returnCopy();
        loan.markReturned();
        logger.info("Loan {} returned", loanId);
        publish("BOOK_RETURNED", "Book " + loan.getBookIsbn() + " returned by patron " + loan.getPatronId());
    }

    public List<Loan> getBorrowingHistory(String patronId) {
        return requirePatron(patronId).getBorrowingHistory();
    }

    public List<Book> getAvailableBooks() {
        return booksByIsbn.values().stream().filter(book -> book.getAvailableCopies() > 0).toList();
    }

    public List<Book> getBorrowedBooks() {
        return booksByIsbn.values().stream().filter(book -> book.getBorrowedCopies() > 0).toList();
    }

    public Optional<Book> findBookByIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) return Optional.empty();
        return Optional.ofNullable(booksByIsbn.get(isbn.trim()));
    }

    public Optional<Patron> findPatronById(String patronId) {
        if (patronId == null || patronId.isBlank()) return Optional.empty();
        return Optional.ofNullable(patronsById.get(patronId.trim()));
    }

    public List<Loan> getAllLoans() {
        return List.copyOf(loansById.values());
    }

    public List<Book> getAllBooks() { return Collections.unmodifiableList(new ArrayList<>(booksByIsbn.values())); }
    public List<Patron> getAllPatrons() { return Collections.unmodifiableList(new ArrayList<>(patronsById.values())); }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " cannot be blank.");
        return value.trim();
    }

    private Book requireBook(String isbn) {
        Book book = booksByIsbn.get(isbn);
        if (book == null) throw new IllegalArgumentException("Book not found for ISBN: " + isbn);
        return book;
    }

    private Patron requirePatron(String patronId) {
        Patron patron = patronsById.get(patronId);
        if (patron == null) throw new IllegalArgumentException("Patron not found: " + patronId);
        return patron;
    }

    private void publish(String type, String description) {
        LibraryEvent event = new LibraryEvent(type, description, LocalDateTime.now());
        for (LibraryEventListener listener : List.copyOf(listeners)) {
            try {
                listener.onLibraryEvent(event);
            } catch (RuntimeException exception) {
                logger.error("Library event listener failed for event {}", type, exception);
            }
        }
    }
}
