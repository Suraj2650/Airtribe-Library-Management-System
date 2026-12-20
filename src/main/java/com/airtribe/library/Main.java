package com.airtribe.library;

import com.airtribe.library.model.Book;
import com.airtribe.library.model.Loan;
import com.airtribe.library.model.Patron;
import com.airtribe.library.observer.LoggingLibraryEventListener;
import com.airtribe.library.search.BookSearchStrategyFactory;
import com.airtribe.library.service.LibraryService;

public class Main {
    public static void main(String[] args) {
        LibraryService library = new LibraryService();
        library.addListener(new LoggingLibraryEventListener());

        library.addBook(new Book("Clean Code", "Robert C. Martin", "9780132350884", 2008, 3));
        library.addBook(new Book("Effective Java", "Joshua Bloch", "9780134685991", 2018, 2));
        library.addPatron(new Patron("P001", "Aarav Sharma", "aarav@example.com"));

        System.out.println("Search by title: " + library.searchBooks(
                BookSearchStrategyFactory.SearchField.TITLE, "clean"));

        Loan loan = library.checkoutBook("9780132350884", "P001");
        System.out.println("Borrowing history: " + library.getBorrowingHistory("P001"));
        library.returnBook(loan.getId());
        System.out.println("Available books: " + library.getAvailableBooks());
    }
}
