package com.airtribe.library;

import com.airtribe.library.model.Book;
import com.airtribe.library.model.Loan;
import com.airtribe.library.model.Patron;
import com.airtribe.library.search.BookSearchStrategyFactory.SearchField;
import com.airtribe.library.service.LibraryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LibraryServiceTest {
    private LibraryService library;

    @BeforeEach
    void setUp() {
        library = new LibraryService();
        library.addBook(new Book("Clean Code", "Robert C. Martin", "9780132350884", 2008, 2));
        library.addBook(new Book("Effective Java", "Joshua Bloch", "9780134685991", 2018, 1));
        library.addPatron(new Patron("P001", "Aarav Sharma", "aarav@example.com"));
    }

    @Test
    void searchesBooksByTitleAuthorAndIsbn() {
        assertEquals(1, library.searchBooks(SearchField.TITLE, "clean").size());
        assertEquals(1, library.searchBooks(SearchField.AUTHOR, "bloch").size());
        assertEquals("Clean Code", library.searchBooks(SearchField.ISBN, "9780132350884").getFirst().getTitle());
    }

    @Test
    void checkoutAndReturnUpdateInventoryAndHistory() {
        Loan loan = library.checkoutBook("9780132350884", "P001");
        assertEquals(1, library.findBookByIsbn("9780132350884").orElseThrow().getAvailableCopies());
        assertEquals(1, library.getBorrowingHistory("P001").size());
        library.returnBook(loan.getId());
        assertTrue(loan.isReturned());
        assertEquals(2, library.findBookByIsbn("9780132350884").orElseThrow().getAvailableCopies());
        assertThrows(IllegalStateException.class, () -> library.returnBook(loan.getId()));
    }

    @Test
    void preventsCheckoutWhenNoCopiesRemain() {
        library.checkoutBook("9780134685991", "P001");
        assertThrows(IllegalStateException.class, () -> library.checkoutBook("9780134685991", "P001"));
    }

    @Test
    void preventsRemovingBookWithOutstandingLoan() {
        library.checkoutBook("9780132350884", "P001");
        assertThrows(IllegalStateException.class, () -> library.removeBook("9780132350884"));
    }

    @Test
    void rejectsDuplicateBooksAndPatrons() {
        assertThrows(IllegalArgumentException.class,
                () -> library.addBook(new Book("Other", "Someone", "9780132350884", 2020, 1)));
        assertThrows(IllegalArgumentException.class,
                () -> library.addPatron(new Patron("P001", "Another", "another@example.com")));
    }

    @Test
    void doesNotAllowExternalMutationOfBorrowingHistory() {
        library.checkoutBook("9780132350884", "P001");
        assertThrows(UnsupportedOperationException.class,
                () -> library.getBorrowingHistory("P001").clear());
    }
}
