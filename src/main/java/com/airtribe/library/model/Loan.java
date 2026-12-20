package com.airtribe.library.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Loan {
    private final String id;
    private final String bookIsbn;
    private final String patronId;
    private final LocalDateTime checkoutDate;
    private LocalDateTime returnDate;

    public Loan(String bookIsbn, String patronId) {
        this.id = UUID.randomUUID().toString();
        this.bookIsbn = requireText(bookIsbn, "Book ISBN");
        this.patronId = requireText(patronId, "Patron ID");
        this.checkoutDate = LocalDateTime.now();
    }

    public void markReturned() {
        if (isReturned()) throw new IllegalStateException("This loan has already been returned.");
        returnDate = LocalDateTime.now();
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " cannot be blank.");
        return value.trim();
    }

    public boolean isReturned() { return returnDate != null; }
    public String getId() { return id; }
    public String getBookIsbn() { return bookIsbn; }
    public String getPatronId() { return patronId; }
    public LocalDateTime getCheckoutDate() { return checkoutDate; }
    public LocalDateTime getReturnDate() { return returnDate; }

    @Override
    public String toString() {
        return "Loan{id='" + id + "', bookIsbn='" + bookIsbn + "', patronId='" + patronId
                + "', checkoutDate=" + checkoutDate + ", returnDate=" + returnDate + "}";
    }
}
