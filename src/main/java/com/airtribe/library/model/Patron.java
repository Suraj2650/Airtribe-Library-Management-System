package com.airtribe.library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Patron extends LibraryMember {
    private String email;
    private final List<Loan> borrowingHistory = new ArrayList<>();

    public Patron(String id, String name, String email) {
        super(id, name);
        this.email = validateEmail(email);
    }

    public void updateInformation(String name, String email) {
        String validEmail = validateEmail(email);
        updateName(name);
        this.email = validEmail;
    }

    public void addLoanToHistory(Loan loan) {
        if (loan == null) throw new IllegalArgumentException("Loan cannot be null.");
        borrowingHistory.add(loan);
    }

    public List<Loan> getBorrowingHistory() { return Collections.unmodifiableList(borrowingHistory); }
    public String getEmail() { return email; }

    @Override
    public String getMemberType() { return "PATRON"; }

    private static String validateEmail(String email) {
        String value = requireText(email, "Patron email");
        int at = value.indexOf('@');
        if (at <= 0 || at != value.lastIndexOf('@') || at == value.length() - 1 || value.substring(at + 1).indexOf('.') < 1) {
            throw new IllegalArgumentException("A valid patron email is required.");
        }
        return value;
    }

    @Override
    public String toString() {
        return "Patron{id='" + getId() + "', name='" + getName() + "', email='" + email + "'}";
    }
}
